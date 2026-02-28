import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../core/theme/instagram_theme.dart';
import '../../providers/mongodb_providers.dart';

class FeedScreen extends ConsumerStatefulWidget {
  const FeedScreen({super.key});

  @override
  ConsumerState<FeedScreen> createState() => _FeedScreenState();
}

class _FeedScreenState extends ConsumerState<FeedScreen> {
  late ScrollController _scrollController;
  int _currentPage = 1;

  @override
  void initState() {
    super.initState();
    _scrollController = ScrollController();
    _scrollController.addListener(_onScroll);
    // Load initial posts
    Future.microtask(() {
      ref.read(mongoDBPostsProvider.notifier).getPosts(page: 1, limit: 10);
    });
  }

  @override
  void dispose() {
    _scrollController.dispose();
    super.dispose();
  }

  void _onScroll() {
    if (_scrollController.position.pixels == _scrollController.position.maxScrollExtent) {
      _currentPage++;
      ref.read(mongoDBPostsProvider.notifier).getPosts(page: _currentPage, limit: 10);
    }
  }

  @override
  Widget build(BuildContext context) {
    final posts = ref.watch(mongoDBPostsProvider);

    return Scaffold(
      appBar: AppBar(
        title: ShaderMask(
          shaderCallback: (bounds) => LinearGradient(
            colors: [
              InstagramColors.primaryGradientStart,
              InstagramColors.accentPink,
              InstagramColors.accentPurple,
            ],
          ).createShader(bounds),
          child: Text(
            'NexMeet',
            style: TextStyle(
              fontSize: 24,
              fontWeight: FontWeight.bold,
              color: Colors.white,
            ),
          ),
        ),
        centerTitle: true,
        elevation: 0,
        backgroundColor: InstagramColors.dark,
        actions: [
          IconButton(
            icon: Icon(Icons.favorite_border, color: InstagramColors.textPrimary),
            onPressed: () {},
          ),
          IconButton(
            icon: Icon(Icons.message_outlined, color: InstagramColors.textPrimary),
            onPressed: () {},
          ),
        ],
      ),
      body: posts.when(
        data: (postList) {
          if (postList.isEmpty) {
            return Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Icon(Icons.image_not_supported, size: 64, color: InstagramColors.textSecondary),
                  SizedBox(height: 16),
                  Text(
                    'No posts yet',
                    style: Theme.of(context).textTheme.titleLarge,
                  ),
                  SizedBox(height: 8),
                  Text(
                    'Start following people to see posts',
                    style: Theme.of(context).textTheme.bodyMedium,
                  ),
                ],
              ),
            );
          }

          return RefreshIndicator(
            onRefresh: () async {
              _currentPage = 1;
              ref.read(mongoDBPostsProvider.notifier).getPosts(page: 1, limit: 10);
            },
            backgroundColor: InstagramColors.accentPurple,
            color: Colors.white,
            child: ListView.separated(
              controller: _scrollController,
              itemCount: postList.length + 1,
              separatorBuilder: (context, index) => Divider(
                color: InstagramColors.darkBorder,
                height: 1,
              ),
              itemBuilder: (context, index) {
                if (index == postList.length) {
                  return Padding(
                    padding: EdgeInsets.all(16),
                    child: CircularProgressIndicator(
                      valueColor: AlwaysStoppedAnimation<Color>(InstagramColors.accentPurple),
                    ),
                  );
                }

                final post = postList[index];
                return FeedPostWidget(post: post, ref: ref);
              },
            ),
          );
        },
        loading: () => Center(
          child: CircularProgressIndicator(
            valueColor: AlwaysStoppedAnimation<Color>(InstagramColors.accentPurple),
          ),
        ),
        error: (error, stackTrace) => Center(
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(Icons.error_outline, size: 64, color: InstagramColors.error),
              SizedBox(height: 16),
              Text(
                'Failed to load posts',
                style: Theme.of(context).textTheme.titleLarge,
              ),
              SizedBox(height: 8),
              Text(
                error.toString(),
                style: Theme.of(context).textTheme.bodyMedium,
                textAlign: TextAlign.center,
              ),
              SizedBox(height: 20),
              ElevatedButton(
                onPressed: () {
                  ref.read(mongoDBPostsProvider.notifier).getPosts(page: 1, limit: 10);
                },
                child: Text('Retry'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class FeedPostWidget extends ConsumerWidget {
  final PostModel post;
  final WidgetRef ref;

  const FeedPostWidget({
    required this.post,
    required this.ref,
    super.key,
  });

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        // Header
        Padding(
          padding: EdgeInsets.symmetric(horizontal: 12, vertical: 12),
          child: Row(
            children: [
              CircleAvatar(
                radius: 20,
                backgroundColor: InstagramColors.accentPurple,
                child: Icon(Icons.person, color: Colors.white),
              ),
              SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'User',
                      style: Theme.of(context).textTheme.titleSmall,
                    ),
                    Text(
                      post.createdAt.toString().split('.')[0],
                      style: Theme.of(context).textTheme.labelSmall,
                    ),
                  ],
                ),
              ),
              IconButton(
                icon: Icon(Icons.more_vert, color: InstagramColors.textSecondary),
                onPressed: () {},
              ),
            ],
          ),
        ),

        // Image
        if (post.images.isNotEmpty)
          Image.network(
            post.images[0],
            height: 400,
            fit: BoxFit.cover,
            errorBuilder: (context, error, stackTrace) => Container(
              height: 400,
              color: InstagramColors.darkCard,
              child: Center(
                child: Icon(Icons.image_not_supported, color: InstagramColors.textSecondary),
              ),
            ),
          ),

        // Engagement Buttons
        Padding(
          padding: EdgeInsets.symmetric(horizontal: 8, vertical: 8),
          child: Row(
            children: [
              IconButton(
                icon: Icon(Icons.favorite_border, color: InstagramColors.textPrimary, size: 24),
                onPressed: () {
                  ref.read(mongoDBPostsProvider.notifier).likePost(
                    postId: post.id,
                    userId: 'current_user',
                  );
                },
              ),
              IconButton(
                icon: Icon(Icons.comment_outlined, color: InstagramColors.textPrimary, size: 24),
                onPressed: () {},
              ),
              IconButton(
                icon: Icon(Icons.send_outlined, color: InstagramColors.textPrimary, size: 24),
                onPressed: () {},
              ),
              Spacer(),
              IconButton(
                icon: Icon(Icons.bookmark_outline, color: InstagramColors.textPrimary, size: 24),
                onPressed: () {},
              ),
            ],
          ),
        ),

        // Likes count
        Padding(
          padding: EdgeInsets.symmetric(horizontal: 12),
          child: Text(
            '${post.likesCount} likes',
            style: TextStyle(
              color: InstagramColors.textPrimary,
              fontWeight: FontWeight.w600,
              fontSize: 12,
            ),
          ),
        ),
        SizedBox(height: 4),

        // Caption
        if (post.caption != null && post.caption!.isNotEmpty)
          Padding(
            padding: EdgeInsets.symmetric(horizontal: 12),
            child: RichText(
              text: TextSpan(
                children: [
                  TextSpan(
                    text: 'User ',
                    style: TextStyle(
                      color: InstagramColors.textPrimary,
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                  TextSpan(
                    text: post.caption,
                    style: TextStyle(color: InstagramColors.textPrimary),
                  ),
                ],
              ),
            ),
          ),

        // Hashtags
        if (post.hashtags.isNotEmpty)
          Padding(
            padding: EdgeInsets.symmetric(horizontal: 12, vertical: 4),
            child: Text(
              post.hashtags.map((tag) => '#$tag').join(' '),
              style: TextStyle(
                color: InstagramColors.accentPurple,
                fontSize: 12,
              ),
            ),
          ),

        // Comments count
        Padding(
          padding: EdgeInsets.symmetric(horizontal: 12, vertical: 4),
          child: Text(
            'View all ${post.commentsCount} comments',
            style: TextStyle(
              color: InstagramColors.textSecondary,
              fontSize: 12,
            ),
          ),
        ),
        SizedBox(height: 8),
      ],
    );
  }
}

