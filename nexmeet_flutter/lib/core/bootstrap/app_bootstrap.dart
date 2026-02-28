import 'dart:async';
import 'dart:ui';

import 'package:firebase_core/firebase_core.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../config/app_environment.dart';
import '../observability/app_logger.dart';
import '../observability/riverpod_observer.dart';

typedef AppBuilder = Widget Function();

Future<void> bootstrap(AppBuilder builder) async {
  WidgetsFlutterBinding.ensureInitialized();

  // Keep app startup resilient when Firebase config is missing on a device.
  try {
    await Firebase.initializeApp();
  } catch (error, stackTrace) {
    AppLogger.error(
      'Firebase init failed, continuing in limited mode',
      tag: 'bootstrap',
      error: error,
      stackTrace: stackTrace,
    );
  }

  FlutterError.onError = (details) {
    AppLogger.error(
      'Flutter framework error',
      tag: 'bootstrap',
      error: details.exception,
      stackTrace: details.stack,
    );
  };

  PlatformDispatcher.instance.onError = (error, stackTrace) {
    AppLogger.error(
      'Uncaught platform error',
      tag: 'bootstrap',
      error: error,
      stackTrace: stackTrace,
    );
    return true;
  };

  runZonedGuarded(
    () {
      AppLogger.info('Starting app in ${AppEnvironment.flavor.name} mode', tag: 'bootstrap');
      runApp(
        ProviderScope(
          observers: const [AppRiverpodObserver()],
          child: builder(),
        ),
      );
    },
    (error, stackTrace) {
      AppLogger.error(
        'Uncaught zone error',
        tag: 'bootstrap',
        error: error,
        stackTrace: stackTrace,
      );
    },
  );
}

