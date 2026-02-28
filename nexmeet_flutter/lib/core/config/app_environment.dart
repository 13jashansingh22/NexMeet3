enum AppFlavor { dev, staging, prod }

class AppEnvironment {
  const AppEnvironment._();

  static const String _rawFlavor = String.fromEnvironment(
    'FLAVOR',
    defaultValue: 'dev',
  );

  static AppFlavor get flavor => parseFlavor(_rawFlavor);

  static bool get isProduction => flavor == AppFlavor.prod;

  static bool get enableVerboseLogs => !isProduction;

  static AppFlavor parseFlavor(String raw) {
    switch (raw.toLowerCase().trim()) {
      case 'prod':
      case 'production':
        return AppFlavor.prod;
      case 'staging':
      case 'stage':
        return AppFlavor.staging;
      default:
        return AppFlavor.dev;
    }
  }
}

