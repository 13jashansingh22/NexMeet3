import 'dart:convert';

import 'package:cloud_firestore/cloud_firestore.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import '../models/feed_post.dart';

class FeedService {
  FeedService(this._firestore, this._secureStorage);

  static const int pageSize = 10;
  static const _cachePrefix = 'feed_cache_v1_';

  final FirebaseFirestore _firestore;
  final FlutterSecureStorage _secureStorage;

  CollectionReference<Map<String, dynamic>> get _posts => _firestore.collection('posts');

  Future<FeedPage> fetchFeedPage({
    required FeedMode mode,
    DocumentSnapshot<Map<String, dynamic>>? startAfter,
  }) async {
    Query<Map<String, dynamic>> query;

    if (mode == FeedMode.algorithm) {
      query = _posts.orderBy('engagementScore', descending: true).orderBy('createdAt', descending: true);
    } else {
      query = _posts.orderBy('createdAt', descending: true);
    }

    if (startAfter != null) {
      query = query.startAfterDocument(startAfter);
    }

    try {
      final snapshot = await query.limit(pageSize).get();
      final docs = snapshot.docs;
      final items = docs.map(FeedPost.fromFirestore).toList();

      if (startAfter == null) {
        await _saveFirstPageCache(mode: mode, items: items);
      }

      return FeedPage(
        items: items,
        hasMore: docs.length == pageSize,
        lastDoc: docs.isNotEmpty ? docs.last : null,
      );
    } catch (_) {
      if (startAfter != null) rethrow;

      final cachedItems = await _readFirstPageCache(mode: mode);
      if (cachedItems.isEmpty) rethrow;

      return FeedPage(
        items: cachedItems,
        hasMore: false,
        lastDoc: null,
        fromCache: true,
      );
    }
  }

  Future<void> _saveFirstPageCache({
    required FeedMode mode,
    required List<FeedPost> items,
  }) async {
    final payload = jsonEncode(
      items.map((post) => post.toCacheJson()).toList(),
    );
    await _secureStorage.write(key: _cacheKey(mode), value: payload);
  }

  Future<List<FeedPost>> _readFirstPageCache({required FeedMode mode}) async {
    final raw = await _secureStorage.read(key: _cacheKey(mode));
    if (raw == null || raw.isEmpty) return const [];

    final decoded = jsonDecode(raw);
    if (decoded is! List<dynamic>) return const [];

    return decoded
        .whereType<Map<String, dynamic>>()
        .map(FeedPost.fromCacheJson)
        .toList();
  }

  String _cacheKey(FeedMode mode) => '$_cachePrefix${mode.name}';
}

