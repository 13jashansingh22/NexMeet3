import 'package:cloud_firestore/cloud_firestore.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../models/feed_post.dart';
import '../services/feed_service.dart';
import 'auth_providers.dart';
import 'profile_providers.dart';

class FeedState {
  const FeedState({
    this.items = const [],
    this.mode = FeedMode.algorithm,
    this.isInitialLoading = false,
    this.isLoadingMore = false,
    this.hasMore = true,
    this.error,
    this.lastDoc,
    this.likedPostIds = const {},
    this.showingCachedData = false,
  });

  final List<FeedPost> items;
  final FeedMode mode;
  final bool isInitialLoading;
  final bool isLoadingMore;
  final bool hasMore;
  final String? error;
  final DocumentSnapshot<Map<String, dynamic>>? lastDoc;
  final Set<String> likedPostIds;
  final bool showingCachedData;

  FeedState copyWith({
    List<FeedPost>? items,
    FeedMode? mode,
    bool? isInitialLoading,
    bool? isLoadingMore,
    bool? hasMore,
    String? error,
    bool clearError = false,
    DocumentSnapshot<Map<String, dynamic>>? lastDoc,
    Set<String>? likedPostIds,
    bool? showingCachedData,
  }) {
    return FeedState(
      items: items ?? this.items,
      mode: mode ?? this.mode,
      isInitialLoading: isInitialLoading ?? this.isInitialLoading,
      isLoadingMore: isLoadingMore ?? this.isLoadingMore,
      hasMore: hasMore ?? this.hasMore,
      error: clearError ? null : (error ?? this.error),
      lastDoc: lastDoc ?? this.lastDoc,
      likedPostIds: likedPostIds ?? this.likedPostIds,
      showingCachedData: showingCachedData ?? this.showingCachedData,
    );
  }
}

final feedServiceProvider = Provider<FeedService>((ref) {
  return FeedService(
    ref.watch(firestoreProvider),
    ref.watch(secureStorageProvider),
  );
});

class FeedController extends StateNotifier<FeedState> {
  FeedController(this._feedService) : super(const FeedState());

  final FeedService _feedService;

  Future<void> loadInitial() async {
    state = state.copyWith(
      isInitialLoading: true,
      clearError: true,
      items: [],
      hasMore: true,
      lastDoc: null,
      showingCachedData: false,
    );

    try {
      final page = await _feedService.fetchFeedPage(mode: state.mode);
      state = state.copyWith(
        isInitialLoading: false,
        items: page.items,
        hasMore: page.hasMore,
        lastDoc: page.lastDoc,
        showingCachedData: page.fromCache,
      );
    } on FirebaseException catch (e) {
      state = state.copyWith(
        isInitialLoading: false,
        error: _mapFeedError(e),
      );
    } catch (e) {
      state = state.copyWith(
        isInitialLoading: false,
        error: 'Could not load feed. Pull to retry.',
      );
    }
  }

  Future<void> refresh() async {
    await loadInitial();
  }

  Future<void> loadMore() async {
    if (state.isLoadingMore || state.isInitialLoading || !state.hasMore) return;

    state = state.copyWith(isLoadingMore: true, clearError: true);

    try {
      final page = await _feedService.fetchFeedPage(
        mode: state.mode,
        startAfter: state.lastDoc,
      );
      state = state.copyWith(
        isLoadingMore: false,
        items: [...state.items, ...page.items],
        hasMore: page.hasMore,
        lastDoc: page.lastDoc,
        showingCachedData: false,
      );
    } on FirebaseException catch (e) {
      state = state.copyWith(
        isLoadingMore: false,
        error: _mapFeedError(e, isLoadMore: true),
      );
    } catch (e) {
      state = state.copyWith(
        isLoadingMore: false,
        error: 'Could not load more posts.',
      );
    }
  }

  Future<void> switchMode(FeedMode mode) async {
    if (mode == state.mode) return;
    state = state.copyWith(mode: mode);
    await loadInitial();
  }

  void toggleLikeLocally(String postId) {
    final updatedLikes = {...state.likedPostIds};
    final list = [...state.items];
    final index = list.indexWhere((e) => e.id == postId);
    if (index == -1) return;

    final post = list[index];
    final alreadyLiked = updatedLikes.contains(postId);

    if (alreadyLiked) {
      updatedLikes.remove(postId);
      list[index] = post.copyWith(likesCount: (post.likesCount - 1).clamp(0, 1 << 30));
    } else {
      updatedLikes.add(postId);
      list[index] = post.copyWith(likesCount: post.likesCount + 1);
    }

    state = state.copyWith(items: list, likedPostIds: updatedLikes);
  }
}

String _mapFeedError(FirebaseException error, {bool isLoadMore = false}) {
  switch (error.code) {
    case 'permission-denied':
      return 'Feed access is not ready yet. Please complete Firebase rules setup and retry.';
    case 'failed-precondition':
      return isLoadMore
          ? 'Feed is still being configured. Try again shortly.'
          : 'Feed setup is pending. Open Latest or pull to retry.';
    case 'unavailable':
      return 'No internet connection. Check network and retry.';
    default:
      return isLoadMore ? 'Could not load more posts.' : 'Could not load feed. Pull to retry.';
  }
}

final feedControllerProvider = StateNotifierProvider<FeedController, FeedState>((ref) {
  return FeedController(ref.watch(feedServiceProvider));
});


