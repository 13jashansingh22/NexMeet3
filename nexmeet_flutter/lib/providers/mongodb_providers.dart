import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../services/http_service.dart';

// User model
class UserModel {
  final String id;
  final String uid;
  final String email;
  final String? phone;
  final String username;
  final String? fullName;
  final String? bio;
  final String? profileImage;
  final int followersCount;
  final int followingCount;
  final bool verified;
  final bool isPrivate;
  final String? website;

  UserModel({
    required this.id,
    required this.uid,
    required this.email,
    this.phone,
    required this.username,
    this.fullName,
    this.bio,
    this.profileImage,
    this.followersCount = 0,
    this.followingCount = 0,
    this.verified = false,
    this.isPrivate = false,
    this.website,
  });

  factory UserModel.fromJson(Map<String, dynamic> json) {
    return UserModel(
      id: json['_id'] ?? json['id'] ?? '',
      uid: json['uid'] ?? '',
      email: json['email'] ?? '',
      phone: json['phone'],
      username: json['username'] ?? '',
      fullName: json['fullName'],
      bio: json['bio'],
      profileImage: json['profileImage'],
      followersCount: (json['followers'] as List?)?.length ?? 0,
      followingCount: (json['following'] as List?)?.length ?? 0,
      verified: json['verified'] ?? false,
      isPrivate: json['isPrivate'] ?? false,
      website: json['website'],
    );
  }
}

// MongoDB User Provider
final mongoDBUserProvider = StateNotifierProvider<MongoDBUserNotifier, AsyncValue<UserModel?>>((ref) {
  final httpService = ref.watch(httpServiceProvider);
  return MongoDBUserNotifier(httpService);
});

class MongoDBUserNotifier extends StateNotifier<AsyncValue<UserModel?>> {
  final HttpService _httpService;

  MongoDBUserNotifier(this._httpService) : super(const AsyncValue.data(null));

  Future<void> signup({
    required String uid,
    required String email,
    required String username,
    required String password,
    String? phone,
    String? fullName,
  }) async {
    state = const AsyncValue.loading();
    try {
      final result = await _httpService.signup(
        uid: uid,
        email: email,
        username: username,
        password: password,
        phone: phone,
        fullName: fullName,
      );

      final user = UserModel.fromJson(result['user']);
      state = AsyncValue.data(user);
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      rethrow;
    }
  }

  Future<void> login(String email, {required String password}) async {
    state = const AsyncValue.loading();
    try {
      final result = await _httpService.login(email: email, password: password);
      final user = UserModel.fromJson(result['user']);
      state = AsyncValue.data(user);
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      rethrow;
    }
  }

  Future<void> getUserById(String userId) async {
    state = const AsyncValue.loading();
    try {
      final result = await _httpService.getUserById(userId);
      final user = UserModel.fromJson(result['user']);
      state = AsyncValue.data(user);
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      rethrow;
    }
  }

  Future<void> updateProfile({
    required String userId,
    String? fullName,
    String? bio,
    String? profileImage,
    String? website,
    bool? isPrivate,
  }) async {
    try {
      await _httpService.updateProfile(
        userId: userId,
        fullName: fullName,
        bio: bio,
        profileImage: profileImage,
        website: website,
        isPrivate: isPrivate,
      );
      // Refresh user data
      if (state.value != null) {
        await getUserById(state.value!.id);
      }
    } catch (e) {
      rethrow;
    }
  }

  void clear() {
    state = const AsyncValue.data(null);
  }
}

// MongoDB Posts Provider
final mongoDBPostsProvider = StateNotifierProvider<MongoDBPostsNotifier, AsyncValue<List<PostModel>>>((ref) {
  final httpService = ref.watch(httpServiceProvider);
  return MongoDBPostsNotifier(httpService);
});

class PostModel {
  final String id;
  final String userId;
  final String? caption;
  final List<String> images;
  final String? location;
  final List<String> hashtags;
  final int likesCount;
  final int commentsCount;
  final DateTime createdAt;

  PostModel({
    required this.id,
    required this.userId,
    this.caption,
    required this.images,
    this.location,
    required this.hashtags,
    this.likesCount = 0,
    this.commentsCount = 0,
    required this.createdAt,
  });

  factory PostModel.fromJson(Map<String, dynamic> json) {
    return PostModel(
      id: json['_id'] ?? '',
      userId: json['userId'] ?? '',
      caption: json['caption'],
      images: List<String>.from(json['images'] ?? []),
      location: json['location'],
      hashtags: List<String>.from(json['hashtags'] ?? []),
      likesCount: (json['likes'] as List?)?.length ?? 0,
      commentsCount: (json['comments'] as List?)?.length ?? 0,
      createdAt: DateTime.parse(json['createdAt'] ?? DateTime.now().toString()),
    );
  }
}

class MongoDBPostsNotifier extends StateNotifier<AsyncValue<List<PostModel>>> {
  final HttpService _httpService;

  MongoDBPostsNotifier(this._httpService) : super(const AsyncValue.data([]));

  Future<void> getPosts({int page = 1, int limit = 10}) async {
    if (page == 1) {
      state = const AsyncValue.loading();
    }
    try {
      final result = await _httpService.getPosts(page: page, limit: limit);
      final posts = (result['posts'] as List)
          .map((post) => PostModel.fromJson(post))
          .toList();

      if (page == 1) {
        state = AsyncValue.data(posts);
      } else {
        final current = state.valueOrNull ?? <PostModel>[];
        final merged = [...current, ...posts];
        state = AsyncValue.data(merged);
      }
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      rethrow;
    }
  }

  Future<void> getUserPosts(String userId) async {
    state = const AsyncValue.loading();
    try {
      final result = await _httpService.getUserPosts(userId);
      final posts = (result['posts'] as List)
          .map((post) => PostModel.fromJson(post))
          .toList();
      state = AsyncValue.data(posts);
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      rethrow;
    }
  }

  Future<void> createPost({
    required String userId,
    String? caption,
    List<String>? images,
    String? location,
    List<String>? hashtags,
  }) async {
    try {
      final result = await _httpService.createPost(
        userId: userId,
        caption: caption,
        images: images,
        location: location,
        hashtags: hashtags,
      );
      final newPost = PostModel.fromJson(result['post']);
      
      // Add to current list
      final currentPosts = state.value ?? [];
      state = AsyncValue.data([newPost, ...currentPosts]);
    } catch (e) {
      rethrow;
    }
  }

  Future<void> likePost({required String postId, required String userId}) async {
    try {
      await _httpService.likePost(postId: postId, userId: userId);
      // Update UI - increment like count
    } catch (e) {
      rethrow;
    }
  }
}

// Health Check Provider
final healthCheckProvider = FutureProvider<bool>((ref) async {
  final httpService = ref.watch(httpServiceProvider);
  try {
    final result = await httpService.healthCheck();
    return result['status'] != null;
  } catch (e) {
    return false;
  }
});

