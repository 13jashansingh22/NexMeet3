/// Environment configuration for different build flavors
class Environment {
  static const String apiBaseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'http://192.168.1.100:5000', // Change to your backend IP/URL
  );

  static const String appName = String.fromEnvironment(
    'APP_NAME',
    defaultValue: 'NexMeet',
  );

  static const String environment = String.fromEnvironment(
    'ENVIRONMENT',
    defaultValue: 'development',
  );

  static bool get isProduction => environment == 'production';
  static bool get isDevelopment => environment == 'development';
  static bool get isStaging => environment == 'staging';
}

