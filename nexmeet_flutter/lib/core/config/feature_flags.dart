class FeatureFlags {
  const FeatureFlags._();

  static const bool enableDiagnosticsBadge = bool.fromEnvironment(
    'ENABLE_DIAGNOSTICS_BADGE',
    defaultValue: true,
  );

  static const bool enableOfflineBanner = bool.fromEnvironment(
    'ENABLE_OFFLINE_BANNER',
    defaultValue: true,
  );
}

