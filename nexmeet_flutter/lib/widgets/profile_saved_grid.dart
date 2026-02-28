import 'package:flutter/material.dart';
import '../models/feed_post.dart';

class ProfileSavedGrid extends StatelessWidget {
  final List<FeedPost> savedPosts;
  final void Function(FeedPost) onSavedTap;

  const ProfileSavedGrid({
    super.key,
    required this.savedPosts,
    required this.onSavedTap,
  });

  @override
  Widget build(BuildContext context) {
    if (savedPosts.isEmpty) {
      return const Center(child: Text('No saved posts yet'));
    }
    return GridView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 3,
        crossAxisSpacing: 2,
        mainAxisSpacing: 2,
      ),
      itemCount: savedPosts.length,
      itemBuilder: (context, index) {
        final post = savedPosts[index];
        return GestureDetector(
          onTap: () => onSavedTap(post),
          child: Image.network(
            post.mediaUrl,
            fit: BoxFit.cover,
            errorBuilder: (context, error, stackTrace) => const Icon(Icons.broken_image),
          ),
        );
      },
    );
  }
}

