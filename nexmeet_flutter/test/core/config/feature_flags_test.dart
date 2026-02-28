import 'package:flutter_test/flutter_test.dart';
import 'package:nexmeet_flutter/core/config/feature_flags.dart';

void main() {
  test('feature flags have safe defaults', () {
    expect(FeatureFlags.enableDiagnosticsBadge, isTrue);
    expect(FeatureFlags.enableOfflineBanner, isTrue);
  });
}

