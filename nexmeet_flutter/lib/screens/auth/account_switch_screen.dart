import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../providers/auth_providers.dart';

class AccountSwitchScreen extends ConsumerWidget {
  const AccountSwitchScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final authService = ref.watch(authServiceProvider);

    return Scaffold(
      appBar: AppBar(title: const Text('Switch account')),
      body: FutureBuilder<List<String>>(
        future: authService.getSavedAccounts(),
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }

          final accounts = snapshot.data ?? [];
          if (accounts.isEmpty) {
            return const Center(
              child: Text('No saved accounts yet. Login once to store account history.'),
            );
          }

          return ListView.separated(
            itemCount: accounts.length,
            separatorBuilder: (context, index) => const Divider(height: 1),
            itemBuilder: (context, index) {
              final email = accounts[index];
              return ListTile(
                leading: const CircleAvatar(child: Icon(Icons.person)),
                title: Text(email),
                subtitle: const Text('Tap to continue with this account'),
                onTap: () {
                  context.go('/login');
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text('Use password login for $email')),
                  );
                },
              );
            },
          );
        },
      ),
    );
  }
}


