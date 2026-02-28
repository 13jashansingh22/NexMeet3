import 'package:cloud_firestore/cloud_firestore.dart';

enum FeedMode { algorithm, chronological }

class FeedPost {
  const FeedPost({
    required this.id,
    required this.ownerUid,
    required this.ownerUsername,
    required this.ownerPhotoUrl,
    required this.mediaUrl,
    required this.mediaType,
    required this.caption,
    required this.hashtags,
    required this.createdAt,
    required this.likesCount,
    required this.commentsCount,
    required this.sharesCount,
    required this.savesCount,
    required this.engagementScore,
  });

  final String id;
  final String ownerUid;
  final String ownerUsername;
  final String ownerPhotoUrl;
  final String mediaUrl;
  final String mediaType;
  final String caption;
  final List<String> hashtags;
  final DateTime createdAt;
  final int likesCount;
  final int commentsCount;
  final int sharesCount;
  final int savesCount;
  final double engagementScore;

  bool get isVideo => mediaType == 'video';

  FeedPost copyWith({
    int? likesCount,
    int? commentsCount,
    int? sharesCount,
    int? savesCount,
  }) {
    return FeedPost(
      id: id,
      ownerUid: ownerUid,
      ownerUsername: ownerUsername,
      ownerPhotoUrl: ownerPhotoUrl,
      mediaUrl: mediaUrl,
      mediaType: mediaType,
      caption: caption,
      hashtags: hashtags,
      createdAt: createdAt,
      likesCount: likesCount ?? this.likesCount,
      commentsCount: commentsCount ?? this.commentsCount,
      sharesCount: sharesCount ?? this.sharesCount,
      savesCount: savesCount ?? this.savesCount,
      engagementScore: engagementScore,
    );
  }

  factory FeedPost.fromFirestore(DocumentSnapshot<Map<String, dynamic>> doc) {
    final map = doc.data() ?? <String, dynamic>{};
    final createdAtRaw = map['createdAt'];

    return FeedPost(
      id: doc.id,
      ownerUid: (map['ownerUid'] ?? '') as String,
      ownerUsername: (map['ownerUsername'] ?? 'nexmeet_user') as String,
      ownerPhotoUrl: (map['ownerPhotoUrl'] ?? '') as String,
      mediaUrl: (map['mediaUrl'] ?? '') as String,
      mediaType: (map['mediaType'] ?? 'image') as String,
      caption: (map['caption'] ?? '') as String,
      hashtags: ((map['hashtags'] ?? const <dynamic>[]) as List<dynamic>)
          .map((e) => e.toString())
          .toList(),
      createdAt: createdAtRaw is Timestamp ? createdAtRaw.toDate() : DateTime.now(),
      likesCount: (map['likesCount'] ?? 0) as int,
      commentsCount: (map['commentsCount'] ?? 0) as int,
      sharesCount: (map['sharesCount'] ?? 0) as int,
      savesCount: (map['savesCount'] ?? 0) as int,
      engagementScore: ((map['engagementScore'] ?? 0) as num).toDouble(),
    );
  }

  factory FeedPost.fromCacheJson(Map<String, dynamic> map) {
    return FeedPost(
      id: (map['id'] ?? '') as String,
      ownerUid: (map['ownerUid'] ?? '') as String,
      ownerUsername: (map['ownerUsername'] ?? 'nexmeet_user') as String,
      ownerPhotoUrl: (map['ownerPhotoUrl'] ?? '') as String,
      mediaUrl: (map['mediaUrl'] ?? '') as String,
      mediaType: (map['mediaType'] ?? 'image') as String,
      caption: (map['caption'] ?? '') as String,
      hashtags: ((map['hashtags'] ?? const <dynamic>[]) as List<dynamic>)
          .map((e) => e.toString())
          .toList(),
      createdAt: DateTime.fromMillisecondsSinceEpoch(
        ((map['createdAtMs'] ?? DateTime.now().millisecondsSinceEpoch) as num).toInt(),
      ),
      likesCount: ((map['likesCount'] ?? 0) as num).toInt(),
      commentsCount: ((map['commentsCount'] ?? 0) as num).toInt(),
      sharesCount: ((map['sharesCount'] ?? 0) as num).toInt(),
      savesCount: ((map['savesCount'] ?? 0) as num).toInt(),
      engagementScore: ((map['engagementScore'] ?? 0) as num).toDouble(),
    );
  }

  Map<String, dynamic> toCacheJson() {
    return {
      'id': id,
      'ownerUid': ownerUid,
      'ownerUsername': ownerUsername,
      'ownerPhotoUrl': ownerPhotoUrl,
      'mediaUrl': mediaUrl,
      'mediaType': mediaType,
      'caption': caption,
      'hashtags': hashtags,
      'createdAtMs': createdAt.millisecondsSinceEpoch,
      'likesCount': likesCount,
      'commentsCount': commentsCount,
      'sharesCount': sharesCount,
      'savesCount': savesCount,
      'engagementScore': engagementScore,
    };
  }
}

class FeedPage {
  const FeedPage({
    required this.items,
    required this.hasMore,
    required this.lastDoc,
    this.fromCache = false,
  });

  final List<FeedPost> items;
  final bool hasMore;
  final DocumentSnapshot<Map<String, dynamic>>? lastDoc;
  final bool fromCache;
}


