const { describe, it, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const path = require("node:path");
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-olivevin-c2476c85-4dc7-48a1-9f3f-1ac0114bb798";

describe("Olive & Vine Firestore Security Rules", () => {
  let testEnv;

  before(async () => {
    const rules = fs.readFileSync(path.join(__dirname, "firestore.rules"), "utf8");
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        host: "127.0.0.1",
        port: 8085,
        rules,
      },
    });
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
  });

  after(async () => {
    if (testEnv) {
      await testEnv.cleanup();
    }
  });

  function pastDate(secondsAgo = 5) {
    return new Date(Date.now() - secondsAgo * 1000);
  }

  function futureDate(secondsAhead = 300) {
    return new Date(Date.now() + secondsAhead * 1000);
  }

  it("denies unauthenticated reads and writes to user profiles", async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore();
    const docRef = anonDb.collection("users").doc("user_alice");
    await assertFails(docRef.get());
    await assertFails(
      docRef.set({
        userId: "user_alice",
        displayName: "Alice",
        email: "alice@example.com",
        createdAt: pastDate(),
        updatedAt: pastDate(),
      })
    );
  });

  it("allows an authenticated owner to create, read, partially update, and delete their profile", async () => {
    const aliceDb = testEnv.authenticatedContext("user_alice").firestore();
    const docRef = aliceDb.collection("users").doc("user_alice");
    const created = pastDate(10);

    await assertSucceeds(
      docRef.set({
        userId: "user_alice",
        displayName: "Alice Tan",
        email: "alice@example.com",
        createdAt: created,
        updatedAt: pastDate(5),
      })
    );

    await assertSucceeds(docRef.get());

    await assertSucceeds(
      docRef.update({
        displayName: "Alice M. Tan",
        updatedAt: pastDate(1),
      })
    );

    await assertSucceeds(docRef.delete());
  });

  it("allows creating a profile when optional email is omitted", async () => {
    const bobDb = testEnv.authenticatedContext("user_bob").firestore();
    const docRef = bobDb.collection("users").doc("user_bob");

    await assertSucceeds(
      docRef.set({
        userId: "user_bob",
        displayName: "Bob Lim",
        createdAt: pastDate(10),
        updatedAt: pastDate(5),
      })
    );
  });

  it("denies cross-user profile reads, updates, deletes, and collection listing", async () => {
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx
        .firestore()
        .collection("users")
        .doc("user_alice")
        .set({
          userId: "user_alice",
          displayName: "Alice",
          email: "alice@example.com",
          createdAt: pastDate(10),
          updatedAt: pastDate(5),
        });
    });

    const bobDb = testEnv.authenticatedContext("user_bob").firestore();
    const aliceDoc = bobDb.collection("users").doc("user_alice");

    await assertFails(aliceDoc.get());
    await assertFails(bobDb.collection("users").get());
    await assertFails(
      aliceDoc.update({
        displayName: "Hacked",
        updatedAt: pastDate(1),
      })
    );
    await assertFails(aliceDoc.delete());
  });

  it("rejects immutable field tampering on update (userId and createdAt)", async () => {
    const aliceDb = testEnv.authenticatedContext("user_alice").firestore();
    const docRef = aliceDb.collection("users").doc("user_alice");

    await assertSucceeds(
      docRef.set({
        userId: "user_alice",
        displayName: "Alice",
        createdAt: pastDate(60),
        updatedAt: pastDate(30),
      })
    );

    await assertFails(
      docRef.update({
        createdAt: pastDate(5),
        updatedAt: pastDate(1),
      })
    );

    await assertFails(
      docRef.update({
        userId: "user_bob",
        updatedAt: pastDate(1),
      })
    );
  });

  it("rejects extra/ghost fields, oversized displayName, and future timestamps", async () => {
    const aliceDb = testEnv.authenticatedContext("user_alice").firestore();
    const docRef = aliceDb.collection("users").doc("user_alice");

    await assertFails(
      docRef.set({
        userId: "user_alice",
        displayName: "Alice",
        isAdmin: true,
        createdAt: pastDate(10),
        updatedAt: pastDate(5),
      })
    );

    await assertFails(
      docRef.set({
        userId: "user_alice",
        displayName: "A".repeat(81),
        createdAt: pastDate(10),
        updatedAt: pastDate(5),
      })
    );

    await assertFails(
      docRef.set({
        userId: "user_alice",
        displayName: "Alice",
        createdAt: futureDate(),
        updatedAt: pastDate(5),
      })
    );
  });

  it("denies access to undeclared collections via default-deny catch-all", async () => {
    const aliceDb = testEnv.authenticatedContext("user_alice").firestore();
    await assertFails(aliceDb.collection("secrets").doc("doc1").set({ a: 1 }));
    await assertFails(aliceDb.collection("secrets").doc("doc1").get());
  });
});
