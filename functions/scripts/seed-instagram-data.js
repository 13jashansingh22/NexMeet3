/* eslint-disable no-console */

let admin = null;

const ACCOUNT_COUNT = 50;
const POST_COUNT = 60;
const REEL_COUNT = 60;

const firstNames = [
  'Aarav', 'Kabir', 'Ayaan', 'Reyansh', 'Vihaan', 'Arjun', 'Ishaan', 'Rudra', 'Dev', 'Krish',
  'Mira', 'Sana', 'Aanya', 'Diya', 'Kiara', 'Anika', 'Tara', 'Riya', 'Simran', 'Noor'
];

const lastNames = [
  'Sharma', 'Singh', 'Kaur', 'Patel', 'Yadav', 'Verma', 'Bhatia', 'Mehta', 'Kapoor', 'Gill'
];

const postPrompts = [
  'morning productivity routine',
  'fitness with consistency',
  'college life and goals',
  'startup grind in public',
  'daily motivation mindset',
  'travel memories this week',
  'healthy food and focus',
  'creator life updates',
  'career growth habits',
  'weekend challenge ideas'
];

const postTemplates = [
  'Small steps today, big results tomorrow.',
  'Discipline is louder than motivation.',
  'Just posted my progress update for the week.',
  'Creating one useful thing every day.',
  'Trust the process and keep showing up.',
  'Another day, another lesson unlocked.',
  'Growth feels slow until it is obvious.',
  'Consistency check: still on track.',
  'Turning ideas into action, one post at a time.',
  'Focused, grateful, and building forward.'
];

const reelTemplates = [
  'POV: you finally start and stop overthinking.',
  'Behind the scenes of my creator workflow.',
  'Quick reel: 3 habits that changed my routine.',
  'Aesthetic day recap in 15 seconds.',
  'One tip I wish I knew earlier.',
  'Before vs after consistency challenge.',
  'Mini vlog: work, gym, repeat.',
  'Trending audio + real life update.',
  'How I plan my week in 30 seconds.',
  'Late night build session highlights.'
];

function randomFrom(arr) {
  return arr[Math.floor(Math.random() * arr.length)];
}

function parseFlags(argv) {
  return {
    dryRun: argv.includes('--dry-run'),
    verifyOnly: argv.includes('--verify-only')
  };
}

function buildSeedData() {
  const accounts = [];
  const statuses = [];
  const now = Date.now();

  for (let i = 1; i <= ACCOUNT_COUNT; i += 1) {
    const firstName = randomFrom(firstNames);
    const lastName = randomFrom(lastNames);
    const handle = `${firstName.toLowerCase()}_${lastName.toLowerCase()}_${String(i).padStart(2, '0')}`;
    const email = `ai.${handle}@nexmeet.app`;
    const name = `${firstName} ${lastName}`;

    accounts.push({ index: i, email, name, handle });
  }

  for (let i = 0; i < POST_COUNT + REEL_COUNT; i += 1) {
    const owner = accounts[i % accounts.length];
    const isReel = i < REEL_COUNT;
    const createdAt = now - (i * 1000 * 60 * 45);
    const likes = 15 + Math.floor(Math.random() * 500);
    const views = 80 + Math.floor(Math.random() * 3000);

    statuses.push({
      ownerEmail: owner.email,
      ownerHandle: owner.handle,
      text: isReel ? randomFrom(reelTemplates) : randomFrom(postTemplates),
      prompt: randomFrom(postPrompts),
      createdAt,
      likes,
      views,
      contentType: isReel ? 'reel' : 'post',
      mediaUrl: `https://picsum.photos/seed/${owner.handle}-${i}/720/1280`
    });
  }

  return { accounts, statuses };
}

async function initAdmin() {
  if (!admin) {
    // Lazy import allows dry-run execution without firebase-admin installation.
    admin = require('firebase-admin');
  }
  if (admin.apps.length > 0) return;

  const projectId = process.env.FIREBASE_PROJECT_ID || process.env.GCLOUD_PROJECT || 'nexmeet-b53bd';
  const emulatorHost = process.env.FIREBASE_DATABASE_EMULATOR_HOST;
  const databaseURL = process.env.FIREBASE_DATABASE_URL || (
    emulatorHost
      ? `http://${emulatorHost}?ns=${projectId}`
      : `https://${projectId}-default-rtdb.firebaseio.com`
  );

  admin.initializeApp({
    projectId,
    databaseURL
  });
}

async function ensureAuthUser(email, displayName) {
  try {
    const found = await admin.auth().getUserByEmail(email);
    return found.uid;
  } catch (error) {
    if (error.code !== 'auth/user-not-found') {
      throw error;
    }

    const created = await admin.auth().createUser({
      email,
      password: 'NexMeet@123',
      displayName,
      emailVerified: true
    });

    return created.uid;
  }
}

async function runVerification() {
  const db = admin.database();
  const usersSnap = await db.ref('/users').once('value');
  const statusesSnap = await db.ref('/aiStatuses').once('value');

  let statusCount = 0;
  let reelCount = 0;
  let postCount = 0;

  statusesSnap.forEach((userNode) => {
    userNode.forEach((statusNode) => {
      statusCount += 1;
      const val = statusNode.val() || {};
      if (val.contentType === 'reel') reelCount += 1;
      if (val.contentType === 'post') postCount += 1;
    });
  });

  const userCount = usersSnap.numChildren();

  console.log('Verification summary:');
  console.log(`- Users: ${userCount}`);
  console.log(`- Total statuses: ${statusCount}`);
  console.log(`- Posts: ${postCount}`);
  console.log(`- Reels: ${reelCount}`);

  if (userCount < ACCOUNT_COUNT || postCount < 50 || reelCount < 50) {
    throw new Error('Seed verification failed: minimum thresholds were not met.');
  }

  console.log('Seed verification passed.');
}

async function seed() {
  const { dryRun, verifyOnly } = parseFlags(process.argv.slice(2));
  const { accounts, statuses } = buildSeedData();

  if (dryRun) {
    console.log('Dry run enabled. No Firebase writes will be performed.');
    console.log(`Would create/ensure ${accounts.length} AI accounts.`);
    console.log(`Would upload ${statuses.length} statuses (${POST_COUNT} posts + ${REEL_COUNT} reels).`);
    return;
  }

  await initAdmin();

  if (verifyOnly) {
    await runVerification();
    return;
  }

  const db = admin.database();
  const runId = `seed_${Date.now()}`;

  console.log(`Starting seed run: ${runId}`);

  const emailToUid = new Map();

  for (const account of accounts) {
    const uid = await ensureAuthUser(account.email, account.name);
    emailToUid.set(account.email, uid);

    await db.ref(`/users/${uid}`).update({
      email: account.email,
      name: account.name,
      handle: account.handle,
      isAiAccount: true,
      createdAt: Date.now(),
      seedRunId: runId
    });
  }

  for (let i = 0; i < statuses.length; i += 1) {
    const status = statuses[i];
    const uid = emailToUid.get(status.ownerEmail);
    const statusId = `seed_status_${String(i + 1).padStart(3, '0')}`;

    await db.ref(`/aiStatuses/${uid}/${statusId}`).set({
      text: status.text,
      prompt: status.prompt,
      createdAt: status.createdAt,
      likes: status.likes,
      views: status.views,
      contentType: status.contentType,
      mediaUrl: status.mediaUrl,
      seedRunId: runId
    });
  }

  await db.ref(`/seedRuns/${runId}`).set({
    createdAt: Date.now(),
    accountCount: accounts.length,
    statusCount: statuses.length,
    postCount: POST_COUNT,
    reelCount: REEL_COUNT
  });

  console.log(`Seed complete: ${accounts.length} accounts and ${statuses.length} statuses uploaded.`);
  await runVerification();
}

seed().catch((error) => {
  console.error('Seed failed:', error.message);
  process.exitCode = 1;
});


