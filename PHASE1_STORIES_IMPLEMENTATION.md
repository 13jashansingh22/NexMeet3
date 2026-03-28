# 📖 NexMeet Phase 1 - Stories Implementation Guide

**Status:** READY TO BUILD  
**Duration:** 1 week  
**Complexity:** Medium

---

## 📋 Overview

Implement Instagram-like Stories with:
- Upload photos/videos
- 24-hour auto-delete
- Viewer tracking
- Story reactions
- Story polls
- Story highlights

---

## 🔧 Step-by-Step Implementation

### STEP 1: Database Setup

#### 1.1 Add Story Model (Backend)

Create file: `app/models/Story.js`

```javascript
const mongoose = require('mongoose');

const StorySchema = new mongoose.Schema({
  userId: {
    type: String,
    required: true,
    index: true
  },
  user: {
    id: String,
    username: String,
    avatar: String
  },
  content: {
    type: {
      type: String,
      enum: ['image', 'video'],
      required: true
    },
    url: {
      type: String,
      required: true
    },
    duration: Number // in milliseconds
  },
  caption: String,
  
  // Interactions
  viewers: [{
    userId: String,
    viewedAt: Date
  }],
  reactions: [{
    userId: String,
    emoji: String,
    reactedAt: Date
  }],
  
  // Polls
  polls: [{
    question: String,
    options: [String],
    votes: [
      {
        option: String,
        voters: [String]
      }
    ]
  }],
  
  // Highlights
  highlights: [String],
  
  // Settings
  isPublic: {
    type: Boolean,
    default: true
  },
  closeFriends: [String], // user IDs of close friends only
  
  // Timestamps
  createdAt: {
    type: Date,
    default: Date.now,
    index: true
  },
  expiresAt: {
    type: Date,
    required: true,
    index: true
  }
});

// Auto-delete expired stories
StorySchema.index({ expiresAt: 1 }, { expireAfterSeconds: 0 });

module.exports = mongoose.model('Story', StorySchema);
```

#### 1.2 Update User Model

Add to `app/models/User.js`:

```javascript
// Add these fields to User schema:
storyHighlights: [{
  name: String,
  stories: [String], // story IDs
  coverImage: String,
  createdAt: Date
}],
closeFreinds: [String] // user IDs
```

#### 1.3 Local Database (JSON)

Update `app/local-db.json`:

```json
{
  "users": [...],
  "posts": [...],
  "stories": [],
  "story_viewers": [],
  "story_reactions": []
}
```

---

### STEP 2: Backend API Implementation

#### 2.1 Create Story Routes

Create file: `app/routes/stories.routes.js`

```javascript
const express = require('express');
const router = express.Router();
const Story = require('../models/Story');
const User = require('../models/User');

// Upload story
router.post('/upload', async (req, res) => {
  try {
    const {
      userId,
      type, // 'image' or 'video'
      url,
      caption,
      closeFriendsOnly
    } = req.body;

    // Get user info
    const user = await User.findById(userId);
    if (!user) {
      return res.status(404).json({ error: 'User not found' });
    }

    // Create story (expires in 24 hours)
    const expiresAt = new Date(Date.now() + 24 * 60 * 60 * 1000);

    const story = new Story({
      userId,
      user: {
        id: user._id,
        username: user.username,
        avatar: user.profileImage
      },
      content: {
        type,
        url,
        duration: type === 'video' ? 15000 : 5000 // default durations
      },
      caption,
      closeFriends: closeFriendsOnly ? user.closeFriends : [],
      expiresAt
    });

    await story.save();

    res.json({
      success: true,
      story,
      expiresIn: '24 hours'
    });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Get stories feed (for story ring)
router.get('/feed/:userId', async (req, res) => {
  try {
    const { userId } = req.params;
    const user = await User.findById(userId);
    
    if (!user) {
      return res.status(404).json({ error: 'User not found' });
    }

    // Get stories from users that this user follows
    const followingIds = user.following || [];

    const stories = await Story.find({
      userId: { $in: followingIds },
      createdAt: { $gt: new Date(Date.now() - 24 * 60 * 60 * 1000) },
      $or: [
        { isPublic: true },
        { closeFriends: userId }
      ]
    })
    .sort({ createdAt: -1 })
    .limit(50);

    res.json({ stories });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Get story details
router.get('/:storyId', async (req, res) => {
  try {
    const story = await Story.findById(req.params.storyId);
    if (!story) {
      return res.status(404).json({ error: 'Story not found' });
    }
    res.json(story);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// View story (track viewers)
router.post('/:storyId/view', async (req, res) => {
  try {
    const { userId } = req.body;
    const { storyId } = req.params;

    const story = await Story.findById(storyId);
    if (!story) {
      return res.status(404).json({ error: 'Story not found' });
    }

    // Add viewer if not already there
    const alreadyViewed = story.viewers.some(v => v.userId === userId);
    if (!alreadyViewed) {
      story.viewers.push({
        userId,
        viewedAt: new Date()
      });
      await story.save();
    }

    res.json({ success: true, viewerCount: story.viewers.length });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// React to story
router.post('/:storyId/react', async (req, res) => {
  try {
    const { userId, emoji } = req.body;
    const { storyId } = req.params;

    const story = await Story.findById(storyId);
    if (!story) {
      return res.status(404).json({ error: 'Story not found' });
    }

    // Remove old reaction if exists
    story.reactions = story.reactions.filter(r => r.userId !== userId);
    
    // Add new reaction
    story.reactions.push({
      userId,
      emoji,
      reactedAt: new Date()
    });

    await story.save();
    res.json({ success: true });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Get story viewers
router.get('/:storyId/viewers', async (req, res) => {
  try {
    const story = await Story.findById(req.params.storyId);
    if (!story) {
      return res.status(404).json({ error: 'Story not found' });
    }

    const viewers = await User.find({
      _id: { $in: story.viewers.map(v => v.userId) }
    }).select('username profileImage');

    res.json({ viewers });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Add to highlight
router.post('/:storyId/highlight', async (req, res) => {
  try {
    const { userId, highlightName } = req.body;
    const { storyId } = req.params;

    const story = await Story.findById(storyId);
    if (!story || story.userId !== userId) {
      return res.status(404).json({ error: 'Story not found or not owned by user' });
    }

    // Add highlight if not already there
    if (!story.highlights.includes(highlightName)) {
      story.highlights.push(highlightName);
    }

    await story.save();
    res.json({ success: true, highlights: story.highlights });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// Delete story
router.delete('/:storyId', async (req, res) => {
  try {
    const { userId } = req.body;
    const { storyId } = req.params;

    const story = await Story.findById(storyId);
    if (!story || story.userId !== userId) {
      return res.status(404).json({ error: 'Unauthorized' });
    }

    await Story.findByIdAndDelete(storyId);
    res.json({ success: true });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

module.exports = router;
```

#### 2.2 Add Routes to Main Server

Update `app/local-server.js`:

```javascript
// Add this line with other routes:
app.use('/api/stories', require('./routes/stories.routes'));
```

---

### STEP 3: Flutter Frontend Implementation

#### 3.1 Create Data Model

Create file: `lib/models/story_model.dart`

```dart
import 'package:flutter/material.dart';

class StoryContent {
  final String type; // 'image' or 'video'
  final String url;
  final int? duration;

  StoryContent({
    required this.type,
    required this.url,
    this.duration,
  });

  factory StoryContent.fromJson(Map<String, dynamic> json) {
    return StoryContent(
      type: json['type'],
      url: json['url'],
      duration: json['duration'],
    );
  }
}

class StoryUser {
  final String id;
  final String username;
  final String? avatar;

  StoryUser({
    required this.id,
    required this.username,
    this.avatar,
  });

  factory StoryUser.fromJson(Map<String, dynamic> json) {
    return StoryUser(
      id: json['id'],
      username: json['username'],
      avatar: json['avatar'],
    );
  }
}

class Story {
  final String id;
  final String userId;
  final StoryUser user;
  final StoryContent content;
  final String? caption;
  final List<String> viewers;
  final List<String> reactions;
  final DateTime createdAt;
  final DateTime expiresAt;

  Story({
    required this.id,
    required this.userId,
    required this.user,
    required this.content,
    this.caption,
    this.viewers = const [],
    this.reactions = const [],
    required this.createdAt,
    required this.expiresAt,
  });

  bool get hasExpired => DateTime.now().isAfter(expiresAt);

  factory Story.fromJson(Map<String, dynamic> json) {
    return Story(
      id: json['_id'],
      userId: json['userId'],
      user: StoryUser.fromJson(json['user']),
      content: StoryContent.fromJson(json['content']),
      caption: json['caption'],
      viewers: List<String>.from(json['viewers']?.map((v) => v['userId']) ?? []),
      reactions: List<String>.from(json['reactions']?.map((r) => r['emoji']) ?? []),
      createdAt: DateTime.parse(json['createdAt']),
      expiresAt: DateTime.parse(json['expiresAt']),
    );
  }
}
```

#### 3.2 Create Story Service

Create file: `lib/services/stories_service.dart`

```dart
import 'package:dio/dio.dart';
import '../models/story_model.dart';

class StoriesService {
  final Dio _dio;
  final String baseUrl;

  StoriesService(this._dio, this.baseUrl);

  // Upload story
  Future<Story> uploadStory({
    required String userId,
    required String type, // 'image' or 'video'
    required String url,
    String? caption,
    bool closeFriendsOnly = false,
  }) async {
    try {
      final response = await _dio.post(
        '$baseUrl/api/stories/upload',
        data: {
          'userId': userId,
          'type': type,
          'url': url,
          'caption': caption,
          'closeFriendsOnly': closeFriendsOnly,
        },
      );
      return Story.fromJson(response.data['story']);
    } catch (e) {
      throw Exception('Failed to upload story: $e');
    }
  }

  // Get stories feed
  Future<List<Story>> getStoriesFeed(String userId) async {
    try {
      final response = await _dio.get('$baseUrl/api/stories/feed/$userId');
      final stories = (response.data['stories'] as List)
          .map((s) => Story.fromJson(s))
          .toList();
      // Filter expired stories
      return stories.where((s) => !s.hasExpired).toList();
    } catch (e) {
      throw Exception('Failed to load stories: $e');
    }
  }

  // Get single story
  Future<Story> getStory(String storyId) async {
    try {
      final response = await _dio.get('$baseUrl/api/stories/$storyId');
      return Story.fromJson(response.data);
    } catch (e) {
      throw Exception('Failed to load story: $e');
    }
  }

  // View story (track view)
  Future<void> viewStory(String storyId, String userId) async {
    try {
      await _dio.post(
        '$baseUrl/api/stories/$storyId/view',
        data: {'userId': userId},
      );
    } catch (e) {
      print('Error tracking view: $e');
    }
  }

  // React to story
  Future<void> reactToStory({
    required String storyId,
    required String userId,
    required String emoji,
  }) async {
    try {
      await _dio.post(
        '$baseUrl/api/stories/$storyId/react',
        data: {
          'userId': userId,
          'emoji': emoji,
        },
      );
    } catch (e) {
      throw Exception('Failed to react: $e');
    }
  }

  // Get story viewers
  Future<List<String>> getViewers(String storyId) async {
    try {
      final response = await _dio.get('$baseUrl/api/stories/$storyId/viewers');
      return List<String>.from(response.data['viewers'].map((v) => v['username']));
    } catch (e) {
      throw Exception('Failed to load viewers: $e');
    }
  }

  // Delete story
  Future<void> deleteStory({
    required String storyId,
    required String userId,
  }) async {
    try {
      await _dio.delete(
        '$baseUrl/api/stories/$storyId',
        data: {'userId': userId},
      );
    } catch (e) {
      throw Exception('Failed to delete story: $e');
    }
  }
}
```

#### 3.3 Create Riverpod Providers

Create file: `lib/providers/stories_provider.dart`

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../models/story_model.dart';
import '../services/stories_service.dart';

final storiesServiceProvider = Provider((ref) {
  // Get from your DI or create here
  return StoriesService(dioClient, 'http://localhost:5000');
});

final storiesFeedProvider = FutureProvider.family<List<Story>, String>((ref, userId) async {
  final service = ref.watch(storiesServiceProvider);
  return service.getStoriesFeed(userId);
});

final storyDetailsProvider = FutureProvider.family<Story, String>((ref, storyId) async {
  final service = ref.watch(storiesServiceProvider);
  return service.getStory(storyId);
});

final storyViewersProvider = FutureProvider.family<List<String>, String>((ref, storyId) async {
  final service = ref.watch(storiesServiceProvider);
  return service.getViewers(storyId);
});
```

#### 3.4 Create Stories Screen

Create file: `lib/screens/stories/stories_list_screen.dart`

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../models/story_model.dart';
import '../../providers/stories_provider.dart';
import 'story_item.dart';

class StoriesListScreen extends ConsumerWidget {
  final String userId;

  const StoriesListScreen({required this.userId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final storiesFeed = ref.watch(storiesFeedProvider(userId));

    return storiesFeed.when(
      data: (stories) {
        if (stories.isEmpty) {
          return Center(
            child: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Icon(Icons.image_not_supported, size: 64),
                SizedBox(height: 16),
                Text('No stories yet'),
              ],
            ),
          );
        }

        return SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Padding(
            padding: EdgeInsets.all(8),
            child: Row(
              children: [
                // Your story
                StoryItemWidget(
                  isYourStory: true,
                  onTap: () => context.push('/stories/create'),
                ),
                // Other stories
                ...stories.map((story) => StoryItemWidget(
                  story: story,
                  onTap: () => context.push('/stories/${story.id}'),
                )),
              ],
            ),
          ),
        );
      },
      loading: () => Center(child: CircularProgressIndicator()),
      error: (err, stack) => Center(child: Text('Error: $err')),
    );
  }
}
```

#### 3.5 Create Story Viewer Screen

Create file: `lib/screens/stories/story_viewer_screen.dart`

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:video_player/video_player.dart';
import '../../models/story_model.dart';
import '../../providers/stories_provider.dart';

class StoryViewerScreen extends ConsumerStatefulWidget {
  final String storyId;
  final String userId;

  const StoryViewerScreen({
    required this.storyId,
    required this.userId,
  });

  @override
  ConsumerState<StoryViewerScreen> createState() => _StoryViewerScreenState();
}

class _StoryViewerScreenState extends ConsumerState<StoryViewerScreen>
    with TickerProviderStateMixin {
  late AnimationController _progressController;
  VideoPlayerController? _videoController;

  @override
  void initState() {
    super.initState();
    _progressController = AnimationController(
      duration: const Duration(seconds: 5),
      vsync: this,
    );

    // Track view
    WidgetsBinding.instance.addPostFrameCallback((_) {
      final service = ref.read(storiesServiceProvider);
      service.viewStory(widget.storyId, widget.userId);
    });
  }

  @override
  void dispose() {
    _progressController.dispose();
    _videoController?.dispose();
    super.dispose();
  }

  void _playStory(Story story) {
    if (story.content.type == 'video') {
      _videoController = VideoPlayerController.network(story.content.url)
        ..initialize().then((_) {
          setState(() {});
          _videoController!.play();
          _progressController.duration =
              Duration(milliseconds: story.content.duration ?? 15000);
          _progressController.forward();
        });
    } else {
      // Image story
      _progressController.duration = const Duration(seconds: 5);
      _progressController.forward();
    }
  }

  @override
  Widget build(BuildContext context) {
    final story = ref.watch(storyDetailsProvider(widget.storyId));

    return story.when(
      data: (storyData) => _buildStoryView(storyData),
      loading: () => Scaffold(body: Center(child: CircularProgressIndicator())),
      error: (err, stack) => Scaffold(
        body: Center(child: Text('Error: $err')),
      ),
    );
  }

  Widget _buildStoryView(Story story) {
    return GestureDetector(
      onTapUp: (_) => _progressController.forward(),
      onTapDown: (_) => _progressController.stop(),
      onVerticalDragEnd: (_) => Navigator.pop(context),
      child: Scaffold(
        body: Stack(
          children: [
            // Story content
            story.content.type == 'image'
                ? Image.network(
                    story.content.url,
                    fit: BoxFit.cover,
                  )
                : _videoController?.value.isInitialized ?? false
                    ? VideoPlayer(_videoController!)
                    : Container(),

            // Progress bar
            Positioned(
              top: 0,
              left: 0,
              right: 0,
              child: LinearProgressIndicator(
                value: _progressController.value,
                minHeight: 3,
              ),
            ),

            // Header with user info
            Positioned(
              top: 16,
              left: 16,
              right: 16,
              child: _buildHeader(story),
            ),

            // Story reactions overlay
            Positioned(
              bottom: 16,
              left: 16,
              right: 16,
              child: _buildReactionBar(story),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildHeader(Story story) {
    return Row(
      children: [
        CircleAvatar(
          backgroundImage: NetworkImage(story.user.avatar ?? ''),
        ),
        SizedBox(width: 12),
        Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              story.user.username,
              style: TextStyle(
                color: Colors.white,
                fontWeight: FontWeight.bold,
              ),
            ),
            Text(
              '2 hours ago',
              style: TextStyle(color: Colors.white70, fontSize: 12),
            ),
          ],
        ),
        Spacer(),
        IconButton(
          icon: Icon(Icons.close, color: Colors.white),
          onPressed: () => Navigator.pop(context),
        ),
      ],
    );
  }

  Widget _buildReactionBar(Story story) {
    return Row(
      children: [
        Expanded(
          child: Container(
            padding: EdgeInsets.symmetric(horizontal: 12, vertical: 8),
            decoration: BoxDecoration(
              color: Colors.black.withOpacity(0.3),
              borderRadius: BorderRadius.circular(20),
            ),
            child: Text(
              'Tap emoji to react...',
              style: TextStyle(color: Colors.white),
            ),
          ),
        ),
        SizedBox(width: 8),
        IconButton(
          icon: Icon(Icons.more_vert, color: Colors.white),
          onPressed: () {
            // Show options menu
          },
        ),
      ],
    );
  }
}
```

---

### STEP 4: Update Navigation

#### 4.1 Add Routes to `lib/app.dart`

```dart
// Add these routes to your GoRouter:
GoRoute(
  path: '/stories',
  builder: (context, state) => StoriesListScreen(
    userId: currentUser.id,
  ),
),
GoRoute(
  path: '/stories/:id',
  builder: (context, state) => StoryViewerScreen(
    storyId: state.pathParameters['id']!,
    userId: currentUser.id,
  ),
),
GoRoute(
  path: '/stories/create',
  builder: (context, state) => CreateStoryScreen(),
),
```

---

### STEP 5: Create Story Upload Screen

Create file: `lib/screens/stories/create_story_screen.dart`

```dart
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';

class CreateStoryScreen extends StatefulWidget {
  @override
  State<CreateStoryScreen> createState() => _CreateStoryScreenState();
}

class _CreateStoryScreenState extends State<CreateStoryScreen> {
  final ImagePicker _picker = ImagePicker();
  XFile? _selectedImage;

  Future<void> _pickImage() async {
    try {
      final image = await _picker.pickImage(source: ImageSource.gallery);
      if (image != null) {
        setState(() => _selectedImage = image);
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Error picking image: $e')),
      );
    }
  }

  Future<void> _uploadStory() async {
    if (_selectedImage == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Please select an image')),
      );
      return;
    }

    // Upload logic here
    // showLoadingDialog();
    // await service.uploadStory(...)
    // hideLoadingDialog();
    // Navigator.pop(context);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text('Create Story')),
      body: Column(
        children: [
          if (_selectedImage != null)
            Expanded(
              child: Image.file(File(_selectedImage!.path)),
            )
          else
            Expanded(
              child: Center(
                child: Icon(Icons.image, size: 64),
              ),
            ),
          Padding(
            padding: EdgeInsets.all(16),
            child: Row(
              children: [
                Expanded(
                  child: ElevatedButton.icon(
                    onPressed: _pickImage,
                    icon: Icon(Icons.photo),
                    label: Text('Choose Image'),
                  ),
                ),
                SizedBox(width: 12),
                Expanded(
                  child: ElevatedButton.icon(
                    onPressed: _uploadStory,
                    icon: Icon(Icons.upload),
                    label: Text('Upload'),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
```

---

## ✅ Testing Checklist

- [ ] Upload story succeeds
- [ ] Story appears in feed
- [ ] Story expires after 24 hours
- [ ] View tracking works
- [ ] Can react to stories
- [ ] Viewer list shows correct users
- [ ] Can delete own story
- [ ] UI is responsive
- [ ] Error handling works
- [ ] Performance is acceptable

---

## 🚀 Next Steps After Stories

1. **Test thoroughly** with real users
2. **Gather feedback** on UI/UX
3. **Optimize performance** (especially video)
4. **Add analytics** (views, engagement)
5. **Start Phase 1.2: Reels Implementation**

---

**Status:** READY TO IMPLEMENT  
**Estimated Time:** 5-7 days  
**Difficulty:** Medium  

**Let's build Stories!** 🎬


