import 'app.dart';
import 'core/bootstrap/app_bootstrap.dart';

Future<void> main() async {
  await bootstrap(() => const NexMeetApp());
}
