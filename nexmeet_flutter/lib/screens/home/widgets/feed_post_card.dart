import 'package:flutter/material.dart';

import '../../../models/feed_post.dart';

class FeedPostCard extends StatefulWidget {
  const FeedPostCard({
    super.key,
    required this.post,
    required this.isLiked,
    required this.onToggleLike,
  });

  final FeedPost post;
  final bool isLiked;
  final VoidCallback onToggleLike;

  @override
  State<FeedPostCard> createState() => _FeedPostCardState();
}

class _FeedPostCardState extends State<FeedPostCard> with TickerProviderStateMixin {
  bool _showHeart = false;
  late AnimationController _heartController;
  late Animation<double> _heartScale;

  @override
  void initState() {
    super.initState();
    _heartController = AnimationController(
      duration: const Duration(milliseconds: 600),
      vsync: this,
    );
    _heartScale = Tween<double>(begin: 0.5, end: 1.3).animate(
      CurvedAnimation(parent: _heartController, curve: Curves.elasticOut),
    );
  }

  @override
  void dispose() {
    _heartController.dispose();
    super.dispose();
  }

  Future<void> _handleDoubleTap() async {
    if (!widget.isLiked) {
      widget.onToggleLike();
    }
    setState(() => _showHeart = true);
    _heartController.forward(from: 0);
    await Future<void>.delayed(const Duration(milliseconds: 600));
    if (mounted) {
      setState(() => _showHeart = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;
    final hashtags = widget.post.hashtags.take(3).join(' ');

    return Card(
      margin: const EdgeInsets.fromLTRB(12, 8, 12, 10),
      clipBehavior: Clip.antiAlias,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
        // Header with profile info
          Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
          child: Row(
            children: [
              CircleAvatar(
                radius: 20,
                backgroundImage: widget.post.ownerPhotoUrl.isNotEmpty
                    ? NetworkImage(widget.post.ownerPhotoUrl)
                    : null,
                child: widget.post.ownerPhotoUrl.isEmpty
                    ? const Icon(Icons.person_outline, size: 20)
                    : null,
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      widget.post.ownerUsername,
                      style: const TextStyle(
                        fontWeight: FontWeight.w600,
                        fontSize: 14,
                      ),
                    ),
                    Text(
                      widget.post.isVideo ? '📹 Video' : '📷 Photo',
                      style: TextStyle(
                        fontSize: 12,
                        color: colorScheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
              ),
              IconButton(
                onPressed: () {},
                icon: const Icon(Icons.more_vert),
                constraints: const BoxConstraints(),
                padding: EdgeInsets.zero,
              ),
            ],
          ),
        ),
        // Image with double tap animation
          GestureDetector(
          onDoubleTap: _handleDoubleTap,
          child: Stack(
            alignment: Alignment.center,
            children: [
              AspectRatio(
                aspectRatio: 1,
                child: Container(
                  color: colorScheme.surfaceContainer,
                  child: widget.post.mediaUrl.isEmpty
                      ? const Center(child: Icon(Icons.image_outlined, size: 50))
                      : Image.network(
                          widget.post.mediaUrl,
                          fit: BoxFit.cover,
                          errorBuilder: (context, error, stackTrace) {
                            return const Center(
                              child: Icon(Icons.broken_image_outlined, size: 50),
                            );
                          },
                        ),
                ),
              ),
              // Animated heart on double tap
              if (_showHeart)
                ScaleTransition(
                  scale: _heartScale,
                  child: Container(
                    decoration: BoxDecoration(
                      color: Colors.black.withValues(alpha: 0.3),
                      shape: BoxShape.circle,
                    ),
                    padding: const EdgeInsets.all(20),
                    child: const Icon(
                      Icons.favorite,
                      size: 80,
                      color: Colors.white,
                    ),
                  ),
                ),
            ],
          ),
        ),
        // Action buttons row
          Padding(
          padding: const EdgeInsets.symmetric(horizontal: 4, vertical: 8),
          child: Row(
            children: [
              IconButton(
                onPressed: widget.onToggleLike,
                icon: Icon(
                  widget.isLiked ? Icons.favorite : Icons.favorite_border,
                  color: widget.isLiked ? Colors.red : null,
                ),
                iconSize: 24,
              ),
              IconButton(
                onPressed: () {},
                icon: const Icon(Icons.chat_bubble_outline),
                iconSize: 24,
              ),
              IconButton(
                onPressed: () {},
                icon: const Icon(Icons.send_outlined),
                iconSize: 24,
              ),
              const Spacer(),
              IconButton(
                onPressed: () {},
                icon: const Icon(Icons.bookmark_border),
                iconSize: 24,
              ),
            ],
          ),
        ),
        // Likes count
          Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Text(
            '${widget.post.likesCount} likes',
            style: const TextStyle(
              fontWeight: FontWeight.w600,
              fontSize: 14,
            ),
          ),
        ),
          const SizedBox(height: 8),
        // Caption with username
          Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: RichText(
            text: TextSpan(
              children: [
                TextSpan(
                  text: '${widget.post.ownerUsername} ',
                  style: TextStyle(
                    fontWeight: FontWeight.w600,
                    color: theme.colorScheme.onSurface,
                  ),
                ),
                TextSpan(
                  text: widget.post.caption.isEmpty ? 'No caption' : widget.post.caption,
                  style: TextStyle(
                    color: theme.colorScheme.onSurface,
                  ),
                ),
              ],
            ),
          ),
        ),
        // Hashtags
        if (hashtags.isNotEmpty) ...[
          const SizedBox(height: 6),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Text(
              hashtags,
              style: TextStyle(
                color: colorScheme.primary,
                fontWeight: FontWeight.w500,
              ),
            ),
          ),
        ],
          const SizedBox(height: 12),
        // Divider
          Divider(height: 1, color: colorScheme.outlineVariant.withValues(alpha: 0.35)),
        ],
      ),
    );
  }
}


