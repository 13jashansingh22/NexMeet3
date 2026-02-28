import 'package:flutter_test/flutter_test.dart';
import 'package:nexmeet_flutter/core/config/app_environment.dart';

void main() {
  group('AppEnvironment.parseFlavor', () {
    test('returns prod for production-like strings', () {
      expect(AppEnvironment.parseFlavor('prod'), AppFlavor.prod);
      expect(AppEnvironment.parseFlavor('production'), AppFlavor.prod);
    });

    test('returns staging for staging-like strings', () {
      expect(AppEnvironment.parseFlavor('staging'), AppFlavor.staging);
      expect(AppEnvironment.parseFlavor('stage'), AppFlavor.staging);
    });

    test('defaults to dev for unknown strings', () {
      expect(AppEnvironment.parseFlavor('anything-else'), AppFlavor.dev);
      expect(AppEnvironment.parseFlavor(''), AppFlavor.dev);
    });
  });
}

