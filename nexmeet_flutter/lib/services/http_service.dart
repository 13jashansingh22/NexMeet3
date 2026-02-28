import 'package:dio/dio.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

// Environment configuration
class ApiConfig {
  // Override with: --dart-define=API_BASE_URL=http://host:5000
  static const String _overrideBaseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: '',
  );

  static String get baseUrl {
    if (_overrideBaseUrl.isNotEmpty) return _overrideBaseUrl;
    if (kIsWeb) return 'http://localhost:5000';
    return 'http://172.20.10.2:5000';
  }

  static const String healthCheck = '/api/health';
  static const String signup = '/api/v1/auth/signup';
  static const String login = '/api/v1/auth/login';
  static const String forgotPassword = '/api/v1/auth/forgot-password';
  static const String legacySignup = '/api/auth/signup';
  static const String legacyLogin = '/api/auth/login';
  static const String legacyForgotPassword = '/api/auth/forgot-password';
  static const String getUser = '/api/users';
  static const String createPost = '/api/posts';
  static const String getPosts = '/api/posts';
}

// HTTP Service using Dio
class HttpService {
  late Dio _dio;

  HttpService() {
    _dio = Dio(
      BaseOptions(
        baseUrl: ApiConfig.baseUrl,
        connectTimeout: const Duration(seconds: 10),
        receiveTimeout: const Duration(seconds: 10),
        headers: {
          'Content-Type': 'application/json',
        },
      ),
    );

    // Add interceptors
    _dio.interceptors.add(
      InterceptorsWrapper(
        onRequest: (options, handler) {
          debugPrint('REQUEST: ${options.method} ${options.path}');
          return handler.next(options);
        },
        onResponse: (response, handler) {
          debugPrint('RESPONSE: ${response.statusCode} ${response.requestOptions.path}');
          return handler.next(response);
        },
        onError: (error, handler) {
          debugPrint('ERROR: ${error.message}');
          return handler.next(error);
        },
      ),
    );
  }

  Future<Response<dynamic>> _postWithFallback({
    required String primaryPath,
    required String fallbackPath,
    required Map<String, dynamic> data,
  }) async {
    try {
      return await _dio.post(primaryPath, data: data);
    } on DioException catch (error) {
      final status = error.response?.statusCode;
      if (status == 404 || status == 405) {
        return _dio.post(fallbackPath, data: data);
      }
      rethrow;
    }
  }

  String _friendlyError(Object error) {
    if (error is DioException) {
      final base = ApiConfig.baseUrl;
      switch (error.type) {
        case DioExceptionType.connectionError:
        case DioExceptionType.unknown:
          return 'Network error: cannot reach server ($base). Check backend is running, CORS, and API_BASE_URL.';
        case DioExceptionType.connectionTimeout:
        case DioExceptionType.receiveTimeout:
          return 'Network timeout: server is slow or unreachable ($base).';
        case DioExceptionType.badResponse:
          final code = error.response?.statusCode;
          final data = error.response?.data;
          return 'Server error ($code): ${data ?? 'Unexpected response'}';
        default:
          return error.message ?? 'Unexpected network error';
      }
    }
    return error.toString();
  }

  // Health check
  Future<Map<String, dynamic>> healthCheck() async {
    try {
      final response = await _dio.get(ApiConfig.healthCheck);
      return response.data;
    } catch (e) {
      throw Exception('Health check failed: ${_friendlyError(e)}');
    }
  }

  // Auth - Signup
  Future<Map<String, dynamic>> signup({
    required String uid,
    required String email,
    required String username,
    required String password,
    String? phone,
    String? fullName,
  }) async {
    try {
      final response = await _postWithFallback(
        primaryPath: ApiConfig.signup,
        fallbackPath: ApiConfig.legacySignup,
        data: {
          'uid': uid,
          'email': email,
          'username': username,
          'password': password,
          'phone': phone,
          'fullName': fullName,
        },
      );
      return response.data;
    } catch (e) {
      throw Exception('Signup failed: ${_friendlyError(e)}');
    }
  }

  // Auth - Login
  Future<Map<String, dynamic>> login({
    required String email,
    required String password,
  }) async {
    try {
      final response = await _postWithFallback(
        primaryPath: ApiConfig.login,
        fallbackPath: ApiConfig.legacyLogin,
        data: {
          'email': email,
          'password': password,
        },
      );
      return response.data;
    } catch (e) {
      throw Exception('Login failed: ${_friendlyError(e)}');
    }
  }

  Future<Map<String, dynamic>> forgotPassword({
    required String email,
  }) async {
    try {
      final response = await _postWithFallback(
        primaryPath: ApiConfig.forgotPassword,
        fallbackPath: ApiConfig.legacyForgotPassword,
        data: {'email': email},
      );
      return response.data;
    } catch (e) {
      throw Exception('Forgot password failed: ${_friendlyError(e)}');
    }
  }

  // Get user by ID
  Future<Map<String, dynamic>> getUserById(String userId) async {
    try {
      final response = await _dio.get('${ApiConfig.getUser}/$userId');
      return response.data;
    } catch (e) {
      throw Exception('Get user failed: ${_friendlyError(e)}');
    }
  }

  // Get user by username
  Future<Map<String, dynamic>> getUserByUsername(String username) async {
    try {
      final response = await _dio.get('${ApiConfig.getUser}/username/$username');
      return response.data;
    } catch (e) {
      throw Exception('Get user failed: ${_friendlyError(e)}');
    }
  }

  // Update user profile
  Future<Map<String, dynamic>> updateProfile({
    required String userId,
    String? fullName,
    String? bio,
    String? profileImage,
    String? website,
    bool? isPrivate,
  }) async {
    try {
      final response = await _dio.put(
        '${ApiConfig.getUser}/$userId',
        data: {
          'fullName': fullName,
          'bio': bio,
          'profileImage': profileImage,
          'website': website,
          'isPrivate': isPrivate,
        },
      );
      return response.data;
    } catch (e) {
      throw Exception('Update profile failed: ${_friendlyError(e)}');
    }
  }

  // Create post
  Future<Map<String, dynamic>> createPost({
    required String userId,
    String? caption,
    List<String>? images,
    String? location,
    List<String>? hashtags,
  }) async {
    try {
      final response = await _dio.post(
        ApiConfig.createPost,
        data: {
          'userId': userId,
          'caption': caption,
          'images': images,
          'location': location,
          'hashtags': hashtags,
        },
      );
      return response.data;
    } catch (e) {
      throw Exception('Create post failed: ${_friendlyError(e)}');
    }
  }

  // Get posts
  Future<Map<String, dynamic>> getPosts({
    int page = 1,
    int limit = 10,
  }) async {
    try {
      final response = await _dio.get(
        ApiConfig.getPosts,
        queryParameters: {
          'page': page,
          'limit': limit,
        },
      );
      return response.data;
    } catch (e) {
      throw Exception('Get posts failed: ${_friendlyError(e)}');
    }
  }

  // Get user posts
  Future<Map<String, dynamic>> getUserPosts(String userId) async {
    try {
      final response = await _dio.get('${ApiConfig.getPosts}/user/$userId');
      return response.data;
    } catch (e) {
      throw Exception('Get user posts failed: ${_friendlyError(e)}');
    }
  }

  // Like post
  Future<Map<String, dynamic>> likePost({
    required String postId,
    required String userId,
  }) async {
    try {
      final response = await _dio.post(
        '${ApiConfig.getPosts}/$postId/like/$userId',
      );
      return response.data;
    } catch (e) {
      throw Exception('Like post failed: ${_friendlyError(e)}');
    }
  }

  // Follow user
  Future<Map<String, dynamic>> followUser({
    required String userId,
    required String followId,
  }) async {
    try {
      final response = await _dio.post(
        '${ApiConfig.getUser}/$userId/follow/$followId',
      );
      return response.data;
    } catch (e) {
      throw Exception('Follow failed: ${_friendlyError(e)}');
    }
  }

  // Unfollow user
  Future<Map<String, dynamic>> unfollowUser({
    required String userId,
    required String followId,
  }) async {
    try {
      final response = await _dio.post(
        '${ApiConfig.getUser}/$userId/unfollow/$followId',
      );
      return response.data;
    } catch (e) {
      throw Exception('Unfollow failed: ${_friendlyError(e)}');
    }
  }
}

// Riverpod provider
final httpServiceProvider = Provider<HttpService>((ref) {
  return HttpService();
});

