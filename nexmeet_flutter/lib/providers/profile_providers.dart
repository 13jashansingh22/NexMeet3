import 'package:cloud_firestore/cloud_firestore.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../models/user_profile.dart';
import '../services/profile_service.dart';
import 'auth_providers.dart';

final firestoreProvider = Provider<FirebaseFirestore>((ref) {
  return FirebaseFirestore.instance;
});

final profileServiceProvider = Provider<ProfileService>((ref) {
  return ProfileService(ref.watch(firestoreProvider));
});

final currentUserProfileProvider = StreamProvider<UserProfile>((ref) {
  final authState = ref.watch(authStateProvider);
  final user = authState.valueOrNull;
  if (user == null) {
    return const Stream<UserProfile>.empty();
  }
  return ref.watch(profileServiceProvider).watchProfile(user.uid);
});

