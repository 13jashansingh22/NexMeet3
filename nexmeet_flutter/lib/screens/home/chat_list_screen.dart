import 'package:flutter/material.dart';
import 'chat_screen.dart';

class ChatListScreen extends StatelessWidget {
  final List<String> users = [
    'Alice',
    'Bob',
    'Carol',
    'Dan',
    'Eve',
    'DatingBot',
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Messages'),
        actions: [
          IconButton(
            icon: const Icon(Icons.favorite),
            tooltip: 'Dating Chat',
            onPressed: () {
              Navigator.of(context).push(
                MaterialPageRoute(
                  builder: (_) => const ChatScreen(chatWith: 'DatingBot'),
                ),
              );
            },
          ),
        ],
      ),
      body: ListView.separated(
        itemCount: users.length,
        separatorBuilder: (_, __) => const Divider(height: 1),
        itemBuilder: (context, i) {
          final user = users[i];
          return ListTile(
            leading: CircleAvatar(child: Text(user[0])),
            title: Text(user),
            subtitle: user == 'DatingBot' ? const Text('Find your match!') : null,
            trailing: const Icon(Icons.chevron_right),
            onTap: () {
              Navigator.of(context).push(
                MaterialPageRoute(
                  builder: (_) => ChatScreen(chatWith: user),
                ),
              );
            },
          );
        },
      ),
    );
  }
}

