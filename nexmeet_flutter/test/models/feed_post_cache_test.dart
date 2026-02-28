import 'package:flutter_test/flutter_test.dart';
import 'package:nexmeet_flutter/models/feed_post.dart';

void main() {
  test('FeedPost cache serialization round-trip keeps key fields', () {
    final post = FeedPost(
      id: 'post_1',
      ownerUid: 'uid_1',
      ownerUsername: 'tester',
      ownerPhotoUrl: 'https://example.com/p.jpg',
      mediaUrl: 'https://example.com/m.jpg',
      mediaType: 'image',
      caption: 'Hello',
      hashtags: const ['#nexmeet'],
      createdAt: DateTime.fromMillisecondsSinceEpoch(1700000000000),
      likesCount: 2,
      commentsCount: 1,
      sharesCount: 0,
      savesCount: 3,
      engagementScore: 4.2,
    );

    final restored = FeedPost.fromCacheJson(post.toCacheJson());

    expect(restored.id, post.id);
    expect(restored.ownerUid, post.ownerUid);
    expect(restored.ownerUsername, post.ownerUsername);
    expect(restored.mediaUrl, post.mediaUrl);
    expect(restored.caption, post.caption);
    expect(restored.likesCount, post.likesCount);
    expect(restored.createdAt.millisecondsSinceEpoch, post.createdAt.millisecondsSinceEpoch);
  });
}

