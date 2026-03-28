import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

import 'post_screen.dart';
import 'chat_screen.dart';
import 'chat_list_screen.dart';
import '../profile/profile_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  int _selectedIndex = 0;

  void _onTabTapped(int index) {
    setState(() {
      _selectedIndex = index;
    });
  }

  void _showCreatePostSheet() {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (context) => _CreatePostSheet(),
    );
  }

  @override
  Widget build(BuildContext context) {
    final List<Widget> _pages = [
      const _FeedTab(),
      const PostScreen(),
      ChatListScreen(),
      const ProfileScreen(),
    ];

    return Scaffold(
      appBar: AppBar(
        title: const Text('NexMeet', style: TextStyle(fontWeight: FontWeight.bold)),
        centerTitle: true,
        actions: [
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
      body: _pages[_selectedIndex],
      floatingActionButton: _selectedIndex == 1
          ? FloatingActionButton.extended(
              onPressed: _showCreatePostSheet,
              icon: const Icon(Icons.add_a_photo),
              label: const Text('Create Post'),
            )
          : null,
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: _selectedIndex,
        onTap: _onTabTapped,
        items: const [
          BottomNavigationBarItem(icon: Icon(Icons.dynamic_feed), label: 'Feed'),
          BottomNavigationBarItem(icon: Icon(Icons.add_box), label: 'Post'),
          BottomNavigationBarItem(icon: Icon(Icons.message), label: 'Chat'),
          BottomNavigationBarItem(icon: Icon(Icons.person), label: 'Profile'),
        ],
      ),
    );
  }
}

class _FeedTab extends StatefulWidget {
  const _FeedTab();

  @override
  State<_FeedTab> createState() => _FeedTabState();
}

class _FeedTabState extends State<_FeedTab> {
  final List<_Story> _stories = [
    _Story(username: 'You', imageUrl: '', isOwn: true),
    _Story(username: 'Alice', imageUrl: 'https://randomuser.me/api/portraits/women/1.jpg'),
    _Story(username: 'Bob', imageUrl: 'https://randomuser.me/api/portraits/men/2.jpg'),
    _Story(username: 'Carol', imageUrl: 'https://randomuser.me/api/portraits/women/3.jpg'),
    _Story(username: 'Dan', imageUrl: 'https://randomuser.me/api/portraits/men/4.jpg'),
  ];

  final List<_Post> _posts = [
    _Post(
      username: 'Alice',
      avatarUrl: 'https://randomuser.me/api/portraits/women/1.jpg',
      imageUrl: 'https://images.unsplash.com/photo-1506744038136-46273834b3fb',
      caption: 'Beautiful day at the lake!',
    ),
    _Post(
      username: 'Bob',
      avatarUrl: 'https://randomuser.me/api/portraits/men/2.jpg',
      imageUrl: 'https://images.unsplash.com/photo-1465101046530-73398c7f28ca',
      caption: 'Hiking adventures.',
    ),
    _Post(
      username: 'Carol',
      avatarUrl: 'https://randomuser.me/api/portraits/women/3.jpg',
      imageUrl: 'https://images.unsplash.com/photo-1519125323398-675f0ddb6308',
      caption: 'City lights at night.',
    ),
  ];

  void _showStoryUploadSheet() {
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(24)),
      ),
      builder: (context) => const _CreateStorySheet(),
    );
  }

  void _viewStory(_Story story) {
    showDialog(
      context: context,
      builder: (context) => Dialog(
        backgroundColor: Colors.black,
        insetPadding: const EdgeInsets.all(16),
        child: AspectRatio(
          aspectRatio: 9 / 16,
          child: Stack(
            children: [
              if (story.imageUrl.isNotEmpty)
                Positioned.fill(
                  child: Image.network(story.imageUrl, fit: BoxFit.cover),
                )
              else
                const Center(child: Icon(Icons.person, size: 120, color: Colors.white24)),
              Positioned(
                left: 16,
                top: 16,
                child: CircleAvatar(
                  backgroundImage: story.imageUrl.isNotEmpty ? NetworkImage(story.imageUrl) : null,
                  child: story.imageUrl.isEmpty ? const Icon(Icons.person) : null,
                ),
              ),
              Positioned(
                left: 72,
                top: 24,
                child: Text(
                  story.username,
                  style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold, fontSize: 18),
                ),
              ),
              Positioned(
                right: 8,
                top: 8,
                child: IconButton(
                  icon: const Icon(Icons.close, color: Colors.white),
                  onPressed: () => Navigator.of(context).pop(),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        SizedBox(
          height: 100,
          child: ListView.separated(
            scrollDirection: Axis.horizontal,
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 12),
            itemCount: _stories.length,
            separatorBuilder: (_, __) => const SizedBox(width: 12),
            itemBuilder: (context, i) {
              final story = _stories[i];
              return GestureDetector(
                onTap: () => story.isOwn ? _showStoryUploadSheet() : _viewStory(story),
                child: Column(
                  children: [
                    Stack(
                      children: [
                        CircleAvatar(
                          radius: 32,
                          backgroundColor: story.isOwn ? Colors.grey[300] : Colors.pinkAccent,
                          backgroundImage: story.imageUrl.isNotEmpty ? NetworkImage(story.imageUrl) : null,
                          child: story.imageUrl.isEmpty ? const Icon(Icons.person, size: 32) : null,
                        ),
                        if (story.isOwn)
                          Positioned(
                            right: 0,
                            bottom: 0,
                            child: CircleAvatar(
                              radius: 12,
                              backgroundColor: Colors.white,
                              child: Icon(Icons.add, color: Colors.pinkAccent, size: 18),
                            ),
                          ),
                      ],
                    ),
                    const SizedBox(height: 6),
                    Text(
                      story.username,
                      style: const TextStyle(fontSize: 13, fontWeight: FontWeight.w500),
                    ),
                  ],
                ),
              );
            },
          ),
        ),
        // FEED: Scrollable list of posts
        Expanded(
          child: ListView.separated(
            padding: const EdgeInsets.symmetric(vertical: 8),
            itemCount: _posts.length,
            separatorBuilder: (_, __) => const Divider(height: 24),
            itemBuilder: (context, i) {
              final post = _posts[i];
              return _PostCard(post: post);
            },
          ),
        ),
      ],
    );
  }
}

class _Story {
  final String username;
  final String imageUrl;
  final bool isOwn;
  const _Story({required this.username, this.imageUrl = '', this.isOwn = false});
}

class _CreateStorySheet extends StatefulWidget {
  const _CreateStorySheet();

  @override
  State<_CreateStorySheet> createState() => _CreateStorySheetState();
}

class _CreateStorySheetState extends State<_CreateStorySheet> {
  final _formKey = GlobalKey<FormState>();
  final _imageUrlController = TextEditingController();
  final _captionController = TextEditingController();
  bool _isLoading = false;

  @override
  void dispose() {
    _imageUrlController.dispose();
    _captionController.dispose();
    super.dispose();
  }

  void _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _isLoading = true);
    await Future.delayed(const Duration(seconds: 1)); // Simulate network
    if (!mounted) return;
    setState(() => _isLoading = false);
    Navigator.of(context).pop();
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Story uploaded! (Demo only)')),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: EdgeInsets.only(
        left: 24,
        right: 24,
        top: 24,
        bottom: MediaQuery.of(context).viewInsets.bottom + 24,
      ),
      child: Form(
        key: _formKey,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('Upload Story', style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: 16),
            TextFormField(
              controller: _imageUrlController,
              decoration: const InputDecoration(
                labelText: 'Image URL',
                prefixIcon: Icon(Icons.image),
              ),
              validator: (v) => v == null || v.isEmpty ? 'Enter image URL' : null,
            ),
            const SizedBox(height: 12),
            TextFormField(
              controller: _captionController,
              decoration: const InputDecoration(
                labelText: 'Caption',
                prefixIcon: Icon(Icons.text_fields),
              ),
              validator: (v) => v == null || v.isEmpty ? 'Enter caption' : null,
            ),
            const SizedBox(height: 20),
            _isLoading
                ? const CircularProgressIndicator()
                : ElevatedButton.icon(
                    onPressed: _submit,
                    icon: const Icon(Icons.send),
                    label: const Text('Upload'),
                  ),
          ],
        ),
      ),
    );
  }
}

// Add Create Post Sheet for post creation modal
class _CreatePostSheet extends StatefulWidget {
  @override
  State<_CreatePostSheet> createState() => _CreatePostSheetState();
}

class _CreatePostSheetState extends State<_CreatePostSheet> {
  final _formKey = GlobalKey<FormState>();
  final _imageUrlController = TextEditingController();
  final _captionController = TextEditingController();
  bool _isLoading = false;

  @override
  void dispose() {
    _imageUrlController.dispose();
    _captionController.dispose();
    super.dispose();
  }

  void _submit() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _isLoading = true);
    await Future.delayed(const Duration(seconds: 1)); // Simulate network
    if (!mounted) return;
    setState(() => _isLoading = false);
    Navigator.of(context).pop();
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Post uploaded! (Demo only)')),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: EdgeInsets.only(
        left: 24,
        right: 24,
        top: 24,
        bottom: MediaQuery.of(context).viewInsets.bottom + 24,
      ),
      child: Form(
        key: _formKey,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text('Create Post', style: Theme.of(context).textTheme.titleLarge),
            const SizedBox(height: 16),
            TextFormField(
              controller: _imageUrlController,
              decoration: const InputDecoration(
                labelText: 'Image URL',
                prefixIcon: Icon(Icons.image),
              ),
              validator: (v) => v == null || v.isEmpty ? 'Enter image URL' : null,
            ),
            const SizedBox(height: 12),
            TextFormField(
              controller: _captionController,
              decoration: const InputDecoration(
                labelText: 'Caption',
                prefixIcon: Icon(Icons.text_fields),
              ),
              validator: (v) => v == null || v.isEmpty ? 'Enter caption' : null,
            ),
            const SizedBox(height: 20),
            _isLoading
                ? const CircularProgressIndicator()
                : ElevatedButton.icon(
                    onPressed: _submit,
                    icon: const Icon(Icons.send),
                    label: const Text('Upload'),
                  ),
          ],
        ),
      ),
    );
  }
}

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

class _Post {
  final String username;
  final String avatarUrl;
  final String imageUrl;
  final String caption;
  bool isLiked;
  _Post({required this.username, required this.avatarUrl, required this.imageUrl, required this.caption, this.isLiked = false});
}

class _PostCard extends StatefulWidget {
  final _Post post;
  const _PostCard({required this.post});

  @override
  State<_PostCard> createState() => _PostCardState();
}

class _PostCardState extends State<_PostCard> {
  late bool _isLiked;

  @override
  void initState() {
    super.initState();
    _isLiked = widget.post.isLiked;
  }

  void _toggleLike() {
    setState(() {
      _isLiked = !_isLiked;
      widget.post.isLiked = _isLiked;
    });
  }

  void _showComments() {
    showModalBottomSheet(
      context: context,
      builder: (context) => const Center(child: Text('Comments coming soon!')),
    );
  }

  void _sharePost() {
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Share feature coming soon!')),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.symmetric(horizontal: 12),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          ListTile(
            leading: CircleAvatar(
              backgroundImage: NetworkImage(widget.post.avatarUrl),
            ),
            title: Text(widget.post.username, style: const TextStyle(fontWeight: FontWeight.bold)),
            trailing: IconButton(
              icon: const Icon(Icons.more_vert),
              onPressed: () {},
            ),
          ),
          if (widget.post.imageUrl.isNotEmpty)
            ClipRRect(
              borderRadius: BorderRadius.circular(12),
              child: Image.network(widget.post.imageUrl, fit: BoxFit.cover, width: double.infinity, height: 220, loadingBuilder: (context, child, progress) => progress == null ? child : const Center(child: CircularProgressIndicator())),
            ),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
            child: Text(widget.post.caption),
          ),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 8),
            child: Row(
              children: [
                IconButton(
                  icon: Icon(_isLiked ? Icons.favorite : Icons.favorite_border, color: _isLiked ? Colors.pink : null),
                  onPressed: _toggleLike,
                ),
                IconButton(
                  icon: const Icon(Icons.comment_outlined),
                  onPressed: _showComments,
                ),
                IconButton(
                  icon: const Icon(Icons.share_outlined),
                  onPressed: _sharePost,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
