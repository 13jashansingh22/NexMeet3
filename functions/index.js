// Firebase Cloud Functions for NexMeet Backend
// Deploy with: firebase deploy --only functions

const functions = require('firebase-functions');
const admin = require('firebase-admin');

admin.initializeApp();
const db = admin.database();

// ============================================
// 1. AUTO CALCULATE EARNINGS WHEN TIP RECEIVED
// ============================================
exports.processTipEarnings = functions.database
  .ref('/tips/{tipId}')
  .onCreate(async (snapshot, context) => {
    const tip = snapshot.val();
    const creatorUid = tip.creator;
    const amount = parseFloat(tip.amount);

    try {
      // Get creator's current earnings
      const earningsRef = db.ref(`/earnings/${creatorUid}`);
      const earningsSnap = await earningsRef.once('value');
      const currentEarnings = earningsSnap.val() || {
        totalEarnings: 0,
        pendingEarnings: 0,
        withdrawnEarnings: 0,
        lastUpdated: Date.now()
      };

      // Update earnings
      const updatedEarnings = {
        totalEarnings: currentEarnings.totalEarnings + amount,
        pendingEarnings: currentEarnings.pendingEarnings + amount,
        withdrawnEarnings: currentEarnings.withdrawnEarnings || 0,
        lastUpdated: Date.now()
      };

      await earningsRef.set(updatedEarnings);

      // Update earnings breakdown
      const breakdownRef = db.ref(`/earning_breakdown/${creatorUid}`);
      const breakdownSnap = await breakdownRef.once('value');
      const currentBreakdown = breakdownSnap.val() || {
        fromLikes: 0,
        fromViews: 0,
        fromTips: 0,
        updatedAt: Date.now()
      };

      const updatedBreakdown = {
        fromLikes: currentBreakdown.fromLikes,
        fromViews: currentBreakdown.fromViews,
        fromTips: currentBreakdown.fromTips + amount,
        updatedAt: Date.now()
      };

      await breakdownRef.set(updatedBreakdown);

      console.log(`✅ Processed tip: ₹${amount} to ${creatorUid}`);
    } catch (error) {
      console.error('❌ Error processing tip:', error);
      throw error;
    }
  });

// ============================================
// 2. CALCULATE LIKE BASED EARNINGS DAILY
// ============================================
exports.calculateLikeEarnings = functions.pubsub
  .schedule('every 24 hours')
  .onRun(async (context) => {
    const LIKE_VALUE = 0.05; // ₹0.05 per like

    try {
      const statusesRef = db.ref('/aiStatuses');
      const statusesSnap = await statusesRef.once('value');
      const allStatuses = statusesSnap.val() || {};

      for (const uid in allStatuses) {
        const userStatuses = allStatuses[uid];
        let totalLikes = 0;

        for (const statusId in userStatuses) {
          const likes = userStatuses[statusId].likes || 0;
          totalLikes += likes;
        }

        const earningsFromLikes = totalLikes * LIKE_VALUE;

        // Update earnings
        const earningsRef = db.ref(`/earnings/${uid}`);
        const earningsSnap = await earningsRef.once('value');
        const currentEarnings = earningsSnap.val() || {
          totalEarnings: 0,
          pendingEarnings: 0,
          withdrawnEarnings: 0
        };

        const updatedEarnings = {
          totalEarnings: currentEarnings.totalEarnings + earningsFromLikes,
          pendingEarnings: currentEarnings.pendingEarnings + earningsFromLikes,
          withdrawnEarnings: currentEarnings.withdrawnEarnings || 0,
          lastUpdated: Date.now()
        };

        await earningsRef.set(updatedEarnings);

        // Update breakdown
        const breakdownRef = db.ref(`/earning_breakdown/${uid}`);
        const breakdownSnap = await breakdownRef.once('value');
        const currentBreakdown = breakdownSnap.val() || {
          fromLikes: 0,
          fromViews: 0,
          fromTips: 0
        };

        const updatedBreakdown = {
          fromLikes: currentBreakdown.fromLikes + earningsFromLikes,
          fromViews: currentBreakdown.fromViews,
          fromTips: currentBreakdown.fromTips,
          updatedAt: Date.now()
        };

        await breakdownRef.set(updatedBreakdown);
      }

      console.log('✅ Like earnings calculated for all users');
    } catch (error) {
      console.error('❌ Error calculating like earnings:', error);
      throw error;
    }
  });

// ============================================
// 3. CALCULATE VIEW BASED EARNINGS DAILY
// ============================================
exports.calculateViewEarnings = functions.pubsub
  .schedule('every 24 hours')
  .onRun(async (context) => {
    const VIEW_VALUE = 0.01; // ₹0.01 per 10 views
    const VIEWS_PER_EARNING = 10;

    try {
      const statusesRef = db.ref('/aiStatuses');
      const statusesSnap = await statusesRef.once('value');
      const allStatuses = statusesSnap.val() || {};

      for (const uid in allStatuses) {
        const userStatuses = allStatuses[uid];
        let totalViews = 0;

        for (const statusId in userStatuses) {
          const views = userStatuses[statusId].views || 0;
          totalViews += views;
        }

        const earningsFromViews = (totalViews / VIEWS_PER_EARNING) * VIEW_VALUE;

        // Update earnings
        const earningsRef = db.ref(`/earnings/${uid}`);
        const earningsSnap = await earningsRef.once('value');
        const currentEarnings = earningsSnap.val() || {
          totalEarnings: 0,
          pendingEarnings: 0,
          withdrawnEarnings: 0
        };

        const updatedEarnings = {
          totalEarnings: currentEarnings.totalEarnings + earningsFromViews,
          pendingEarnings: currentEarnings.pendingEarnings + earningsFromViews,
          withdrawnEarnings: currentEarnings.withdrawnEarnings || 0,
          lastUpdated: Date.now()
        };

        await earningsRef.set(updatedEarnings);

        // Update breakdown
        const breakdownRef = db.ref(`/earning_breakdown/${uid}`);
        const breakdownSnap = await breakdownRef.once('value');
        const currentBreakdown = breakdownSnap.val() || {
          fromLikes: 0,
          fromViews: 0,
          fromTips: 0
        };

        const updatedBreakdown = {
          fromLikes: currentBreakdown.fromLikes,
          fromViews: currentBreakdown.fromViews + earningsFromViews,
          fromTips: currentBreakdown.fromTips,
          updatedAt: Date.now()
        };

        await breakdownRef.set(updatedBreakdown);
      }

      console.log('✅ View earnings calculated for all users');
    } catch (error) {
      console.error('❌ Error calculating view earnings:', error);
      throw error;
    }
  });

// ============================================
// 4. VALIDATE NEW USER CREATION
// ============================================
exports.createUserProfile = functions.auth.user().onCreate((user) => {
  const userData = {
    email: user.email,
    name: user.email.split('@')[0],
    createdAt: Date.now(),
    lastLogin: Date.now()
  };

  // Create user profile
  return db.ref(`/users/${user.uid}`).set(userData);
});

// ============================================
// 5. INITIALIZE EARNINGS RECORD ON USER CREATION
// ============================================
exports.initializeEarnings = functions.auth.user().onCreate((user) => {
  const earningsData = {
    totalEarnings: 0,
    pendingEarnings: 0,
    withdrawnEarnings: 0,
    lastUpdated: Date.now()
  };

  return db.ref(`/earnings/${user.uid}`).set(earningsData);
});

// ============================================
// 6. CLEANUP DELETED USER DATA
// ============================================
exports.deleteUserData = functions.auth.user().onDelete(async (user) => {
  try {
    await db.ref(`/users/${user.uid}`).remove();
    await db.ref(`/aiStatuses/${user.uid}`).remove();
    await db.ref(`/earnings/${user.uid}`).remove();
    await db.ref(`/earning_breakdown/${user.uid}`).remove();

    console.log(`✅ Deleted all data for user: ${user.uid}`);
  } catch (error) {
    console.error('❌ Error deleting user data:', error);
    throw error;
  }
});

// ============================================
// 7. API: GET USER EARNINGS (for app queries)
// ============================================
exports.getUserEarnings = functions.https.onCall(async (data, context) => {
  if (!context.auth) {
    throw new functions.https.HttpsError('unauthenticated', 'User must be authenticated');
  }

  const uid = context.auth.uid;

  try {
    const snapshot = await db.ref(`/earnings/${uid}`).once('value');
    const earnings = snapshot.val();

    if (!earnings) {
      return { error: 'No earnings found' };
    }

    return {
      totalEarnings: earnings.totalEarnings,
      pendingEarnings: earnings.pendingEarnings,
      withdrawnEarnings: earnings.withdrawnEarnings,
      lastUpdated: earnings.lastUpdated
    };
  } catch (error) {
    throw new functions.https.HttpsError('internal', 'Error fetching earnings');
  }
});

// ============================================
// 8. API: GET TRENDING TOPICS
// ============================================
exports.getTrendingTopics = functions.https.onCall(async (data, context) => {
  try {
    const statusesRef = db.ref('/aiStatuses');
    const statusesSnap = await statusesRef.once('value');
    const allStatuses = statusesSnap.val() || {};

    const topicCounts = {};

    for (const uid in allStatuses) {
      for (const statusId in allStatuses[uid]) {
        const prompt = allStatuses[uid][statusId].prompt || '';
        const words = prompt.split(' ');

        words.forEach((word) => {
          if (word.length > 3) {
            topicCounts[word] = (topicCounts[word] || 0) + 1;
          }
        });
      }
    }

    const trending = Object.entries(topicCounts)
      .map(([topic, count]) => ({
        topic,
        count,
        trend: count > 3 ? '📈' : count === 3 ? '➡️' : '📉'
      }))
      .sort((a, b) => b.count - a.count)
      .slice(0, 10);

    return trending;
  } catch (error) {
    throw new functions.https.HttpsError('internal', 'Error fetching trending topics');
  }
});

console.log('✅ All Cloud Functions loaded and ready');

