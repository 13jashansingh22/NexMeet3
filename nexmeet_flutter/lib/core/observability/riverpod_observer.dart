import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'app_logger.dart';

class AppRiverpodObserver extends ProviderObserver {
  const AppRiverpodObserver();

  @override
  void didUpdateProvider(
    ProviderBase<Object?> provider,
    Object? previousValue,
    Object? newValue,
    ProviderContainer container,
  ) {
    AppLogger.debug(
      'Provider ${provider.name ?? provider.runtimeType} updated',
      tag: 'riverpod',
    );
    super.didUpdateProvider(provider, previousValue, newValue, container);
  }

  @override
  void providerDidFail(
    ProviderBase<Object?> provider,
    Object error,
    StackTrace stackTrace,
    ProviderContainer container,
  ) {
    AppLogger.error(
      'Provider ${provider.name ?? provider.runtimeType} failed',
      tag: 'riverpod',
      error: error,
      stackTrace: stackTrace,
    );
    super.providerDidFail(provider, error, stackTrace, container);
  }
}


