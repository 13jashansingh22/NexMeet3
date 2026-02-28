import 'package:cloud_firestore/cloud_firestore.dart';

class UserProfile {
  const UserProfile({
    required this.uid,
    required this.email,
    required this.username,
    required this.displayName,
    required this.bio,
    required this.website,
    required this.category,
    required this.photoUrl,
    required this.isVerified,
    required this.isProfessional,
    required this.followersCount,
    required this.followingCount,
    required this.createdAt,
    required this.updatedAt,
  });

  final String uid;
  final String email;
  final String username;
  final String displayName;
  final String bio;
  final String website;
  final String category;
  final String photoUrl;
  final bool isVerified;
  final bool isProfessional;
  final int followersCount;
  final int followingCount;
  final DateTime createdAt;
  final DateTime updatedAt;

  UserProfile copyWith({
    String? username,
    String? displayName,
    String? bio,
    String? website,
    String? category,
    String? photoUrl,
    bool? isProfessional,
  }) {
    return UserProfile(
      uid: uid,
      email: email,
      username: username ?? this.username,
      displayName: displayName ?? this.displayName,
      bio: bio ?? this.bio,
      website: website ?? this.website,
      category: category ?? this.category,
      photoUrl: photoUrl ?? this.photoUrl,
      isVerified: isVerified,
      isProfessional: isProfessional ?? this.isProfessional,
      followersCount: followersCount,
      followingCount: followingCount,
      createdAt: createdAt,
      updatedAt: DateTime.now(),
    );
  }

  Map<String, dynamic> toMap() {
    return {
      'uid': uid,
      'email': email,
      'username': username,
      'displayName': displayName,
      'bio': bio,
      'website': website,
      'category': category,
      'photoUrl': photoUrl,
      'isVerified': isVerified,
      'isProfessional': isProfessional,
      'followersCount': followersCount,
      'followingCount': followingCount,
      'createdAt': Timestamp.fromDate(createdAt),
      'updatedAt': Timestamp.fromDate(updatedAt),
    };
  }

  factory UserProfile.fromMap(Map<String, dynamic> map) {
    final createdAtRaw = map['createdAt'];
    final updatedAtRaw = map['updatedAt'];

    return UserProfile(
      uid: (map['uid'] ?? '') as String,
      email: (map['email'] ?? '') as String,
      username: (map['username'] ?? '') as String,
      displayName: (map['displayName'] ?? '') as String,
      bio: (map['bio'] ?? '') as String,
      website: (map['website'] ?? '') as String,
      category: (map['category'] ?? 'creator') as String,
      photoUrl: (map['photoUrl'] ?? '') as String,
      isVerified: (map['isVerified'] ?? false) as bool,
      isProfessional: (map['isProfessional'] ?? false) as bool,
      followersCount: (map['followersCount'] ?? 0) as int,
      followingCount: (map['followingCount'] ?? 0) as int,
      createdAt: createdAtRaw is Timestamp ? createdAtRaw.toDate() : DateTime.now(),
      updatedAt: updatedAtRaw is Timestamp ? updatedAtRaw.toDate() : DateTime.now(),
    );
  }
}

