import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';

import '../../models/user_profile.dart';
import '../../models/feed_post.dart';
import '../../providers/profile_providers.dart';
import '../../widgets/profile_tabs.dart';
import '../../widgets/profile_post_grid.dart';
import '../../widgets/profile_reel_grid.dart';
import '../../widgets/profile_saved_grid.dart';
import 'profile_options_screen.dart';

class ProfileScreen extends ConsumerStatefulWidget {
  const ProfileScreen({super.key});

  @override
  ConsumerState<ProfileScreen> createState() => _ProfileScreenState();
}

class _ProfileScreenState extends ConsumerState<ProfileScreen> with TickerProviderStateMixin {
  late TabController _tabController;
  late TabController _mainTabController;

  // Dummy data for demonstration; replace with real data from backend/providers
  final List<FeedPost> _posts = const [];
  final List<FeedPost> _reels = const [];
  final List<FeedPost> _saved = const [];

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 3, vsync: this);
    _mainTabController = TabController(length: 3, vsync: this);
  }

  @override
  void dispose() {
    _tabController.dispose();
    _mainTabController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final profileAsync = ref.watch(currentUserProfileProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('NexMeet', style: TextStyle(fontWeight: FontWeight.bold)),
        centerTitle: true,
        backgroundColor: Theme.of(context).colorScheme.primary,
        actions: [
          IconButton(
            icon: const Icon(Icons.settings),
            onPressed: () {
              Navigator.of(context).push(
                MaterialPageRoute(builder: (_) => const ProfileOptionsScreen()),
              );
            },
          ),
          IconButton(
            icon: const Icon(Icons.search),
            onPressed: () {
              showSearch(
                context: context,
                delegate: _NexMeetSearchDelegate(),
              );
            },
          ),
        ],
      ),
      body: Column(
        children: [
          // Main Tabs: Feed, Posts, Status
          Material(
            color: Theme.of(context).scaffoldBackgroundColor,
            child: TabBar(
              controller: _mainTabController,
              labelColor: Theme.of(context).colorScheme.primary,
              unselectedLabelColor: Colors.grey,
              indicatorColor: Theme.of(context).colorScheme.primary,
              tabs: const [
                Tab(icon: Icon(Icons.dynamic_feed), text: 'Feed'),
                Tab(icon: Icon(Icons.post_add), text: 'Posts'),
                Tab(icon: Icon(Icons.auto_awesome), text: 'Status'),
              ],
            ),
          ),
          Expanded(
            child: TabBarView(
              controller: _mainTabController,
              children: [
                // Feed Tab
                Center(child: Text('Feed coming soon', style: TextStyle(fontSize: 18))),
                // Posts Tab (show profile body)
                profileAsync.when(
                  data: (profile) => _ProfileBody(
                    profile: profile,
                    tabController: _tabController,
                    posts: _posts,
                    reels: _reels,
                    saved: _saved,
                  ),
                  loading: () => const Center(child: CircularProgressIndicator()),
                  error: (error, stack) => Center(
                    child: Padding(
                      padding: const EdgeInsets.all(24),
                      child: Text('Could not load profile: $error'),
                    ),
                  ),
                ),
                // Status Tab
                Center(child: Text('Status/Stories coming soon', style: TextStyle(fontSize: 18))),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

// Simple search delegate for demonstration
class _NexMeetSearchDelegate extends SearchDelegate<String> {
  @override
  List<Widget>? buildActions(BuildContext context) => [
        IconButton(
          icon: const Icon(Icons.clear),
          onPressed: () => query = '',
        ),
      ];

  @override
  Widget? buildLeading(BuildContext context) => IconButton(
        icon: const Icon(Icons.arrow_back),
        onPressed: () => close(context, ''),
      );

  @override
  Widget buildResults(BuildContext context) => Center(
        child: Text('Search for "$query"'),
      );

  @override
  Widget buildSuggestions(BuildContext context) => ListView(
        children: [
          ListTile(
            leading: const Icon(Icons.search),
            title: Text('Try searching for users, posts, or hashtags'),
          ),
        ],
      );
}

class _ProfileBody extends StatelessWidget {
  const _ProfileBody({
    required this.profile,
    required this.tabController,
    required this.posts,
    required this.reels,
    required this.saved,
  });

  final UserProfile profile;
  final TabController tabController;
  final List<FeedPost> posts;
  final List<FeedPost> reels;
  final List<FeedPost> saved;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return ListView(
      padding: const EdgeInsets.all(16),
      children: [
        // Profile info card
        Card(
          elevation: 3,
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),
          margin: EdgeInsets.zero,
          child: Padding(
            padding: const EdgeInsets.all(20),
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                CircleAvatar(
                  radius: 44,
                  backgroundImage: profile.photoUrl.isNotEmpty ? NetworkImage(profile.photoUrl) : null,
                  child: profile.photoUrl.isEmpty ? const Icon(Icons.person, size: 44) : null,
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          Flexible(
                            child: Text(
                              profile.username,
                              style: theme.textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold),
                              overflow: TextOverflow.ellipsis,
                            ),
                          ),
                          if (profile.isVerified) ...[
                            const SizedBox(width: 6),
                            const Icon(Icons.verified, color: Colors.blue),
                          ],
                        ],
                      ),
                      const SizedBox(height: 4),
                      Text(profile.displayName, style: theme.textTheme.bodyMedium),
                      const SizedBox(height: 4),
                      Text(
                        profile.isProfessional ? 'Professional (${profile.category})' : 'Personal account',
                        style: theme.textTheme.labelMedium,
                      ),
                      const SizedBox(height: 8),
                      Row(
                        children: [
                          _StatTile(label: 'Followers', value: NumberFormat.compact().format(profile.followersCount)),
                          const SizedBox(width: 16),
                          _StatTile(label: 'Following', value: NumberFormat.compact().format(profile.followingCount)),
                          const SizedBox(width: 16),
                          _StatTile(label: 'Posts', value: NumberFormat.compact().format(posts.length)),
                        ],
                      ),
                      const SizedBox(height: 8),
                      if (profile.bio.isNotEmpty) Text(profile.bio, style: theme.textTheme.bodyMedium),
                      if (profile.website.isNotEmpty) ...[
                        const SizedBox(height: 8),
                        Text(profile.website, style: theme.textTheme.bodyMedium?.copyWith(color: theme.colorScheme.primary)),
                      ],
                    ],
                  ),
                ),
                IconButton(
                  icon: const Icon(Icons.more_vert),
                  onPressed: () {
                    // Open profile options/settings screen
                    Navigator.of(context).push(
                      MaterialPageRoute(builder: (_) => const ProfileOptionsScreen()),
                    );
                  },
                  tooltip: 'Profile Options',
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 20),
        // Action buttons (edit profile, follow, message, etc.)
        Row(
          children: [
            Expanded(
              child: ElevatedButton.icon(
                onPressed: () => GoRouter.of(context).push('/edit-profile'),
                icon: const Icon(Icons.edit),
                label: const Text('Edit Profile'),
                style: ElevatedButton.styleFrom(minimumSize: const Size.fromHeight(40)),
              ),
            ),
            // Add more action buttons here if needed (e.g., follow, message)
          ],
        ),
        const SizedBox(height: 20),
        // Instagram-style tabs
        ProfileTabs(
          tabController: tabController,
          tabs: const [
            Tab(icon: Icon(Icons.grid_on), text: 'Posts'),
            Tab(icon: Icon(Icons.video_collection), text: 'Reels'),
            Tab(icon: Icon(Icons.bookmark_border), text: 'Saved'),
          ],
          tabViews: [
            // Posts grid with empty state
            posts.isEmpty
                ? Center(
                    child: Padding(
                      padding: const EdgeInsets.all(32),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Icon(Icons.photo_library_outlined, size: 60, color: Colors.grey[400]),
                          const SizedBox(height: 12),
                          Text('No posts yet', style: theme.textTheme.titleMedium?.copyWith(color: Colors.grey)),
                        ],
                      ),
                    ),
                  )
                : ProfilePostGrid(posts: posts, onPostTap: (post) {}),
            // Reels grid with empty state
            reels.isEmpty
                ? Center(
                    child: Padding(
                      padding: const EdgeInsets.all(32),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Icon(Icons.video_collection_outlined, size: 60, color: Colors.grey[400]),
                          const SizedBox(height: 12),
                          Text('No reels yet', style: theme.textTheme.titleMedium?.copyWith(color: Colors.grey)),
                        ],
                      ),
                    ),
                  )
                : ProfileReelGrid(reels: reels, onReelTap: (reel) {}),
            // Saved grid with empty state
            saved.isEmpty
                ? Center(
                    child: Padding(
                      padding: const EdgeInsets.all(32),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Icon(Icons.bookmark_border, size: 60, color: Colors.grey[400]),
                          const SizedBox(height: 12),
                          Text('No saved posts', style: theme.textTheme.titleMedium?.copyWith(color: Colors.grey)),
                        ],
                      ),
                    ),
                  )
                : ProfileSavedGrid(savedPosts: saved, onSavedTap: (post) {}),
          ],
        ),
      ],
    );
  }
}

class _StatTile extends StatelessWidget {
  const _StatTile({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    return Column(
      children: [
        Text(value, style: theme.textTheme.titleMedium),
        const SizedBox(height: 2),
        Text(label, style: theme.textTheme.labelMedium),
      ],
    );
  }
}
