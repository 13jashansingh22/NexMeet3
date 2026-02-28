import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

class AdminPanelScreen extends StatelessWidget {
  const AdminPanelScreen({super.key, this.email});

  final String? email;

  @override
  Widget build(BuildContext context) {
    final currentEmail = email ?? 'admin@nexmeet.com';

    return Scaffold(
      appBar: AppBar(
        title: const Text('Admin Panel'),
        actions: [
          IconButton(
            tooltip: 'Logout',
            icon: const Icon(Icons.logout),
            onPressed: () {
              context.go('/admin/login');
            },
          ),
        ],
      ),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Card(
            child: ListTile(
              leading: const Icon(Icons.verified_user),
              title: const Text('Signed in as'),
              subtitle: Text(currentEmail),
            ),
          ),
          const SizedBox(height: 10),
          _AdminActionCard(
            icon: Icons.people_alt_outlined,
            title: 'User Management',
            subtitle: 'Review and manage user accounts',
            onTap: () {},
          ),
          _AdminActionCard(
            icon: Icons.feed_outlined,
            title: 'Feed Moderation',
            subtitle: 'Review flagged posts and content',
            onTap: () {},
          ),
          _AdminActionCard(
            icon: Icons.analytics_outlined,
            title: 'Analytics',
            subtitle: 'Track app growth and engagement',
            onTap: () {},
          ),
          _AdminActionCard(
            icon: Icons.settings_outlined,
            title: 'Admin Settings',
            subtitle: 'Manage permissions and system settings',
            onTap: () {},
          ),
        ],
      ),
    );
  }
}

class _AdminActionCard extends StatelessWidget {
  const _AdminActionCard({
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.onTap,
  });

  final IconData icon;
  final String title;
  final String subtitle;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Card(
      child: ListTile(
        onTap: onTap,
        leading: Icon(icon),
        title: Text(title),
        subtitle: Text(subtitle),
        trailing: const Icon(Icons.chevron_right),
      ),
    );
  }
}

