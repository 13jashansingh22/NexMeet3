import 'package:flutter/material.dart';

class FeedSkeletonList extends StatelessWidget {
  const FeedSkeletonList({super.key, this.itemCount = 4});

  final int itemCount;

  @override
  Widget build(BuildContext context) {
    return ListView.separated(
      itemCount: itemCount,
      separatorBuilder: (context, index) => const SizedBox(height: 12),
      itemBuilder: (context, index) {
        return Card(
          child: Padding(
            padding: const EdgeInsets.all(14),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    const CircleAvatar(radius: 16),
                    const SizedBox(width: 10),
                    Container(width: 120, height: 12, color: Theme.of(context).colorScheme.surfaceContainerHighest),
                  ],
                ),
                const SizedBox(height: 12),
                Container(height: 210, color: Theme.of(context).colorScheme.surfaceContainerHighest),
                const SizedBox(height: 10),
                Container(width: 180, height: 10, color: Theme.of(context).colorScheme.surfaceContainerHighest),
              ],
            ),
          ),
        );
      },
    );
  }
}


