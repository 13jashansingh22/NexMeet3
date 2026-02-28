import 'package:flutter/material.dart';
import '../models/feed_post.dart';

class ProfileReelGrid extends StatelessWidget {
  final List<FeedPost> reels;
  final void Function(FeedPost) onReelTap;

  const ProfileReelGrid({
    super.key,
    required this.reels,
    required this.onReelTap,
  });

  @override
  Widget build(BuildContext context) {
    if (reels.isEmpty) {
      return const Center(child: Text('No reels yet'));
    }
    return GridView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 3,
        crossAxisSpacing: 2,
        mainAxisSpacing: 2,
      ),
      itemCount: reels.length,
      itemBuilder: (context, index) {
        final reel = reels[index];
        return GestureDetector(
          onTap: () => onReelTap(reel),
          child: Stack(
            fit: StackFit.expand,
            children: [
              Image.network(
                reel.mediaUrl,
                fit: BoxFit.cover,
                errorBuilder: (context, error, stackTrace) => const Icon(Icons.broken_image),
              ),
              const Align(
                alignment: Alignment.bottomRight,
                child: Padding(
                  padding: EdgeInsets.all(4),
                  child: Icon(Icons.play_circle_fill, color: Colors.white, size: 24),
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}

