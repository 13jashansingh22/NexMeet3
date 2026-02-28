import 'package:cloud_firestore/cloud_firestore.dart';
import 'package:firebase_auth/firebase_auth.dart';

import '../models/user_profile.dart';

class ProfileService {
  ProfileService(this._firestore);

  final FirebaseFirestore _firestore;

  CollectionReference<Map<String, dynamic>> get _users => _firestore.collection('users');

  Stream<UserProfile> watchProfile(String uid) {
    return _users.doc(uid).snapshots().map((snapshot) {
      final data = snapshot.data();
      if (data == null) {
        throw StateError('Profile data not found for uid: $uid');
      }
      return UserProfile.fromMap(data);
    });
  }

  Future<UserProfile?> getProfile(String uid) async {
    final doc = await _users.doc(uid).get();
    final data = doc.data();
    if (data == null) return null;
    return UserProfile.fromMap(data);
  }

  Future<void> createProfileIfMissing(User user) async {
    final docRef = _users.doc(user.uid);
    final existing = await docRef.get();
    if (existing.exists) return;

    final email = user.email ?? '';
    final usernameBase = email.isEmpty
        ? 'nexmeet_${user.uid.substring(0, 6)}'
        : email.split('@').first.toLowerCase();

    final profile = UserProfile(
      uid: user.uid,
      email: email,
      username: usernameBase,
      displayName: user.displayName ?? usernameBase,
      bio: '',
      website: '',
      category: 'creator',
      photoUrl: user.photoURL ?? '',
      isVerified: false,
      isProfessional: false,
      followersCount: 0,
      followingCount: 0,
      createdAt: DateTime.now(),
      updatedAt: DateTime.now(),
    );

    await docRef.set(profile.toMap());
  }

  Future<void> updateProfile(UserProfile profile) async {
    await _users.doc(profile.uid).update(profile.toMap());
  }
}

