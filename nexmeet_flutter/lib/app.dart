import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'core/config/feature_flags.dart';
import 'core/network/connectivity_providers.dart';
import 'core/router/app_router.dart';
import 'core/theme/app_theme.dart';

class NexMeetApp extends ConsumerWidget {
  const NexMeetApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final router = ref.watch(appRouterProvider);
    final isOnline = ref.watch(isOnlineProvider);

    return MaterialApp.router(
      title: 'NexMeet',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.light,
      darkTheme: AppTheme.dark,
      themeMode: ThemeMode.system,
      routerConfig: router,
      builder: (context, child) {
        if (!FeatureFlags.enableOfflineBanner) {
          return child ?? const SizedBox.shrink();
        }

        return Stack(
          children: [
            child ?? const SizedBox.shrink(),
            Positioned(
              left: 12,
              right: 12,
              top: 12,
              child: isOnline.when(
                data: (online) {
                  if (online) return const SizedBox.shrink();
                  return Material(
                    elevation: 3,
                    color: Colors.transparent,
                    child: Container(
                      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
                      decoration: BoxDecoration(
                        color: Colors.orange.shade700,
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: const Text(
                        'Offline mode: showing cached data when available.',
                        style: TextStyle(color: Colors.white, fontWeight: FontWeight.w600),
                        textAlign: TextAlign.center,
                      ),
                    ),
                  );
                },
                loading: () => const SizedBox.shrink(),
                error: (error, stackTrace) => const SizedBox.shrink(),
              ),
            ),
          ],
        );
      },
    );
  }
}

