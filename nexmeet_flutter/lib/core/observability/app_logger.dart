import 'dart:developer';

import 'package:flutter/foundation.dart';

import '../config/app_environment.dart';

class AppLogger {
  const AppLogger._();

  static void debug(String message, {String tag = 'app'}) {
    if (kReleaseMode || !AppEnvironment.enableVerboseLogs) return;
    _log('DEBUG', message, tag: tag);
  }

  static void info(String message, {String tag = 'app'}) {
    _log('INFO', message, tag: tag);
  }

  static void warn(String message, {String tag = 'app'}) {
    _log('WARN', message, tag: tag);
  }

  static void error(
    String message, {
    Object? error,
    StackTrace? stackTrace,
    String tag = 'app',
  }) {
    _log('ERROR', message, tag: tag, error: error, stackTrace: stackTrace);
  }

  static void _log(
    String level,
    String message, {
    required String tag,
    Object? error,
    StackTrace? stackTrace,
  }) {
    log(
      '[$level][$tag] $message',
      name: 'NexMeet',
      error: error,
      stackTrace: stackTrace,
    );
  }
}

