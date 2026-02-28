import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../screens/admin/admin_panel_screen.dart';
import '../../screens/auth/admin_login_screen.dart';
import '../../screens/auth/login_screen.dart';
import '../../screens/auth/signup_screen.dart';
import '../../screens/home/home_screen.dart';

final appRouterProvider = Provider<GoRouter>((ref) {
  return GoRouter(
    initialLocation: '/login',
    routes: [
      GoRoute(
        path: '/login',
        builder: (context, state) => const LoginScreen(),
      ),
      GoRoute(
        path: '/signup',
        builder: (context, state) => const SignupScreen(),
      ),
      GoRoute(
        path: '/admin/login',
        builder: (context, state) => const AdminLoginScreen(),
      ),
      GoRoute(
        path: '/admin',
        builder: (context, state) => AdminPanelScreen(
          email: state.uri.queryParameters['email'],
        ),
      ),
      GoRoute(
        path: '/home',
        builder: (context, state) => const HomeScreen(),
      ),
      GoRoute(
        path: '/transport',
        redirect: (context, state) => '/home',
      ),
      GoRoute(
        path: '/transport/ai-help',
        redirect: (context, state) => '/home',
      ),
      GoRoute(
        path: '/transport/chatbot',
        redirect: (context, state) => '/home',
      ),
    ],
  );
});

