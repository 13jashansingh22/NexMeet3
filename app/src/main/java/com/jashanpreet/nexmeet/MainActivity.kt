package com.jashanpreet.nexmeet

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Patterns
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.jashanpreet.nexmeet.ui.theme.NexMeetTheme
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var analytics: FirebaseAnalytics
    private var notificationBanner by mutableStateOf(NotificationBanner.None)

    private val permissionPrefs by lazy {
        getSharedPreferences(APP_PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                logPermissionEvent("notification_permission_denied")
                handleNotificationPermissionDenied()
            } else {
                notificationBanner = NotificationBanner.None
                logPermissionEvent("notification_permission_granted")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        analytics = FirebaseAnalytics.getInstance(this)
        requestNotificationPermissionIfNeeded()


        setContent {
            NexMeetTheme {
                NexMeetApp(
                    auth = auth,
                    notificationBanner = notificationBanner,
                    onNotificationBannerAction = {
                        when (notificationBanner) {
                            NotificationBanner.Rationale -> {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }

                            NotificationBanner.Settings -> openAppSettings()
                            NotificationBanner.None -> Unit
                        }
                    },
                    onDismissNotificationBanner = { notificationBanner = NotificationBanner.None }
                )
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val permissionState = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        )

        if (permissionState == PackageManager.PERMISSION_GRANTED) {
            notificationBanner = NotificationBanner.None
            return
        }

        val hasPrompted = permissionPrefs.getBoolean(KEY_NOTIFICATION_PROMPTED, false)
        if (hasPrompted) {
            notificationBanner = if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                NotificationBanner.Rationale
            } else {
                NotificationBanner.Settings
            }
            return
        }

        if (permissionState != PackageManager.PERMISSION_GRANTED) {
            permissionPrefs.edit().putBoolean(KEY_NOTIFICATION_PROMPTED, true).apply()
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun handleNotificationPermissionDenied() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        notificationBanner = if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
            NotificationBanner.Rationale
        } else {
            NotificationBanner.Settings
        }
    }

    private fun openAppSettings() {
        logPermissionEvent("notification_permission_settings_opened")
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }

    private fun logPermissionEvent(eventName: String) {
        analytics.logEvent(eventName, null)
    }
}

enum class NotificationBanner {
    None,
    Rationale,
    Settings
}

private const val APP_PREFS_NAME = "nexmeet_prefs"
private const val KEY_NOTIFICATION_PROMPTED = "notification_prompted"
private const val KEY_SAVED_ACCOUNTS = "saved_accounts"
private const val KEY_SELECTED_ACCOUNT_EMAIL = "selected_account_email"
private const val KEY_DRAFT_POST_PROMPT = "draft_post_prompt"
private const val KEY_DRAFT_REEL_PROMPT = "draft_reel_prompt"

@Composable
fun NexMeetApp(
    auth: FirebaseAuth,
    notificationBanner: NotificationBanner,
    onNotificationBannerAction: () -> Unit,
    onDismissNotificationBanner: () -> Unit
) {
    var isLoggedIn by remember { mutableStateOf(auth.currentUser != null) }
    var currentScreen by remember { mutableStateOf(AppScreen.Home) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            isLoggedIn = firebaseAuth.currentUser != null
            if (!isLoggedIn) {
                currentScreen = AppScreen.Home
            }
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (notificationBanner != NotificationBanner.None) {
            NotificationPermissionBanner(
                banner = notificationBanner,
                onActionClick = onNotificationBannerAction,
                onDismiss = onDismissNotificationBanner
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            if (isLoggedIn) {
                when (currentScreen) {
                    AppScreen.Home -> HomeScreen(
                        auth = auth,
                        onOpenSettings = { currentScreen = AppScreen.Settings }
                    )

                    AppScreen.Settings -> SettingsScreen(
                        auth = auth,
                        onBack = { currentScreen = AppScreen.Home }
                    )
                }
            } else {
                AuthScreen(auth = auth)
            }
        }
    }
}

enum class AppScreen {
    Home,
    Settings
}

@Composable
fun NotificationPermissionBanner(
    banner: NotificationBanner,
    onActionClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val message = when (banner) {
        NotificationBanner.Rationale -> "Enable notifications to get activity updates and reminders."
        NotificationBanner.Settings -> "Notifications are off. Open settings to enable them."
        NotificationBanner.None -> ""
    }

    val actionText = when (banner) {
        NotificationBanner.Rationale -> "Allow"
        NotificationBanner.Settings -> "Open Settings"
        NotificationBanner.None -> ""
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(message, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onActionClick) {
                    Text(actionText)
                }
                TextButton(onClick = onDismiss) {
                    Text("Dismiss")
                }
            }
        }
    }
}

@Composable
fun AuthScreen(auth: FirebaseAuth) {
    val context = LocalContext.current
    val activity = context as? Activity
    val tabs = listOf("Login", "Sign Up")
    var selectedTab by remember { mutableIntStateOf(0) }

    var email by remember { mutableStateOf(getSelectedAccountEmail(context)) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    val googleWebClientId = remember(context) {
        val id = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (id != 0) context.getString(id) else ""
    }

    val googleSignInClient = remember(context, googleWebClientId) {
        val builder = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
        if (googleWebClientId.isNotBlank()) {
            builder.requestIdToken(googleWebClientId)
        }
        val options = builder.build()
        GoogleSignIn.getClient(context, options)
    }

    fun signInWithPhoneCredential(credential: PhoneAuthCredential) {
        isLoading = true
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                isLoading = false
                if (task.isSuccessful) {
                    showMessage("Phone login successful.")
                } else {
                    showMessage(task.exception?.localizedMessage ?: "Phone login failed.")
                }
            }
    }

    fun sendOtp(shouldResend: Boolean) {
        val act = activity
        if (act == null) {
            showMessage("Phone login needs an active screen context.")
            return
        }
        if (phoneNumber.isBlank()) {
            showMessage("Enter phone number with country code, e.g. +919876543210")
            return
        }

        isLoading = true
        val builder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber.trim())
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(act)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    signInWithPhoneCredential(credential)
                }

                override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                    isLoading = false
                    showMessage(e.localizedMessage ?: "OTP request failed.")
                }

                override fun onCodeSent(
                    id: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    verificationId = id
                    resendToken = token
                    isLoading = false
                    showMessage("OTP sent successfully.")
                }
            })

        if (shouldResend && resendToken != null) {
            builder.setForceResendingToken(resendToken!!)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    }

    val googleAuthLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            showMessage("Google sign in cancelled.")
            return@rememberLauncherForActivityResult
        }

        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                .getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken.isNullOrBlank()) {
                showMessage("Google token missing. Add OAuth web client in Firebase console.")
                return@rememberLauncherForActivityResult
            }
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            isLoading = true
            auth.signInWithCredential(credential)
                .addOnCompleteListener { task ->
                    isLoading = false
                    if (task.isSuccessful) {
                        val accountEmail = task.result?.user?.email.orEmpty()
                        if (accountEmail.isNotBlank()) {
                            saveAccountEmail(context, accountEmail)
                            setSelectedAccountEmail(context, accountEmail)
                        }
                        showMessage("Google login successful.")
                    } else {
                        showMessage(task.exception?.localizedMessage ?: "Google login failed.")
                    }
                }
        } catch (e: Exception) {
            showMessage(e.localizedMessage ?: "Google sign in failed.")
        }
    }

    fun validateInput(isSignUp: Boolean): String? {
        if (email.isBlank() || password.isBlank()) {
            return "Email and password are required."
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return "Please enter a valid email address."
        }
        if (password.length < 6) {
            return "Password must be at least 6 characters long."
        }
        if (isSignUp && password != confirmPassword) {
            return "Passwords do not match."
        }
        return null
    }

    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("NexMeet", style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(24.dp))

            TabRow(selectedTabIndex = selectedTab, modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                enabled = !isLoading,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                enabled = !isLoading,
                singleLine = true,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (selectedTab == 1) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm Password") },
                    enabled = !isLoading,
                    singleLine = true,
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (confirmPasswordVisible) {
                                    "Hide confirm password"
                                } else {
                                    "Show confirm password"
                                }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { googleAuthLauncher.launch(googleSignInClient.signInIntent) },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue with Google")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Mobile (+countrycode)") },
                enabled = !isLoading,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { sendOtp(shouldResend = false) },
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Send OTP")
                }

                Button(
                    onClick = { sendOtp(shouldResend = true) },
                    enabled = !isLoading && resendToken != null,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Resend")
                }
            }

            if (verificationId != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { otpCode = it },
                    label = { Text("Enter OTP") },
                    enabled = !isLoading,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val code = otpCode.trim()
                        val id = verificationId
                        if (id.isNullOrBlank() || code.isBlank()) {
                            showMessage("Enter valid OTP.")
                            return@Button
                        }
                        signInWithPhoneCredential(PhoneAuthProvider.getCredential(id, code))
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Verify OTP")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val isSignUp = selectedTab == 1
                    val validationError = validateInput(isSignUp)
                    if (validationError != null) {
                        showMessage(validationError)
                        return@Button
                    }

                    isLoading = true
                    val cleanEmail = email.trim()

                    if (isSignUp) {
                        auth.createUserWithEmailAndPassword(cleanEmail, password)
                            .addOnCompleteListener { task ->
                                isLoading = false
                                if (task.isSuccessful) {
                                    val uid = task.result?.user?.uid
                                    if (uid != null) {
                                        val profile = mapOf(
                                            "email" to cleanEmail,
                                            "name" to cleanEmail.substringBefore("@").replaceFirstChar { char ->
                                                if (char.isLowerCase()) char.titlecase() else char.toString()
                                            },
                                            "createdAt" to ServerValue.TIMESTAMP
                                        )
                                        FirebaseDatabase.getInstance().reference
                                            .child("users")
                                            .child(uid)
                                            .setValue(profile)
                                    }
                                    saveAccountEmail(context, cleanEmail)
                                    setSelectedAccountEmail(context, cleanEmail)
                                    showMessage("Account created successfully.")
                                } else {
                                    showMessage(task.exception?.localizedMessage ?: "Sign up failed.")
                                }
                            }
                    } else {
                        auth.signInWithEmailAndPassword(cleanEmail, password)
                            .addOnCompleteListener { task ->
                                isLoading = false
                                if (task.isSuccessful) {
                                    saveAccountEmail(context, cleanEmail)
                                    setSelectedAccountEmail(context, cleanEmail)
                                    showMessage("Login successful.")
                                } else {
                                    showMessage(task.exception?.localizedMessage ?: "Login failed.")
                                }
                            }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (selectedTab == 0) "Login" else "Create Account")
            }

            if (selectedTab == 0) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        if (email.isBlank()) {
                            showMessage("Enter your email first.")
                            return@TextButton
                        }
                        auth.sendPasswordResetEmail(email.trim())
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    showMessage("Password reset email sent.")
                                } else {
                                    showMessage(task.exception?.localizedMessage ?: "Reset email failed.")
                                }
                            }
                    },
                    enabled = !isLoading
                ) {
                    Text("Forgot Password?")
                }
            }

            if (isLoading) {
                Spacer(modifier = Modifier.height(12.dp))
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
fun HomeScreen(auth: FirebaseAuth, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    var selectedCreateType by remember { mutableStateOf(ContentFilter.Posts) }
    var prompt by remember { mutableStateOf(getDraftPrompt(context, selectedCreateType)) }
    var generatedStatus by remember { mutableStateOf("") }
    var capturedMedia by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCameraType by remember { mutableStateOf(ContentFilter.Posts) }
    var capturedMediaType by remember { mutableStateOf(ContentFilter.Posts) }
    var feedStatuses by remember { mutableStateOf<List<AIStatus>>(emptyList()) }
    var trendingTopics by remember { mutableStateOf<List<TrendingTopic>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFeedFilter by remember { mutableStateOf(ContentFilter.All) }
    var selectedSearchFilter by remember { mutableStateOf(ContentFilter.All) }
    var feedLoading by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val currentUser = auth.currentUser

    val navItems = listOf(
        SocialNavItem("Feed", Icons.Filled.Home),
        SocialNavItem("Search", Icons.Filled.Search),
        SocialNavItem("Create", Icons.Filled.AddBox),
        SocialNavItem("IQ AI", Icons.Filled.AutoAwesome),
        SocialNavItem("Reels", Icons.Filled.SmartDisplay),
        SocialNavItem("Activity", Icons.Filled.Notifications),
        SocialNavItem("Profile", Icons.Filled.Person)
    )

    var followingUsers by remember { mutableStateOf(setOf<String>()) }
    val suggestedUsers = remember {
        listOf("dailygrind", "fitwithaman", "designbykiara", "simran.codes", "travelwithdev")
    }
    var activityFeed by remember {
        mutableStateOf(listOf(
            "Aman liked your post",
            "Simran started following you",
            "Your reel reached 1,200 views",
            "Dev shared your status",
            "Priya commented: '🔥 Great vibe'"
        ))
    }
    var aiInput by remember { mutableStateOf("") }
    var aiMessages by remember {
        mutableStateOf(
            listOf(
                IQMessage(
                    role = "ai",
                    text = "Hi! I am IQ AI. Ask me for reel ideas, captions, hooks, growth strategy, or posting schedule."
                )
            )
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedMedia = bitmap
            capturedMediaType = pendingCameraType
            generatedStatus = "Shot on camera for ${capturedMediaType.label.lowercase()}"
            scope.launch { snackbarHostState.showSnackbar("Camera capture ready for ${capturedMediaType.label.lowercase()}") }
        } else {
            scope.launch { snackbarHostState.showSnackbar("Camera capture cancelled") }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            scope.launch { snackbarHostState.showSnackbar("Camera permission denied") }
        }
    }

    fun launchCameraFor(type: ContentFilter) {
        pendingCameraType = type
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            cameraLauncher.launch(null)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val stories = remember {
        listOf(
            StoryItem("You", hasStory = true),
            StoryItem("Aman", hasStory = true),
            StoryItem("Simran", hasStory = true),
            StoryItem("Karan", hasStory = false),
            StoryItem("Priya", hasStory = true),
            StoryItem("Dev", hasStory = false)
        )
    }

    val quickCaptionTemplates = remember {
        listOf(
            "How to stay consistent daily",
            "My creator routine in 30 seconds",
            "One lesson from this week",
            "Mindset shift that changed my growth"
        )
    }

    fun createViralStatus(input: String): String {
        val hooks = listOf(
            "POV:",
            "Unpopular opinion:",
            "Build in public update:",
            "Late-night thought:"
        )
        val endings = listOf(
            "Who else relates?",
            "Drop your take below.",
            "Tag someone who needs this.",
            "Saving this energy for every day."
        )
        val topic = input.trim().ifBlank { "consistency beats motivation" }
        return "${hooks[Random.nextInt(hooks.size)]} $topic ${endings[Random.nextInt(endings.size)]}"
    }

    fun addActivity(text: String) {
        activityFeed = (listOf(text) + activityFeed).take(30)
    }

    fun refreshFeed() {
        feedLoading = true
        fetchAllStatuses { statuses ->
            feedStatuses = statuses
            feedLoading = false
            generateTrendingTopics(statuses) { topics ->
                trendingTopics = topics
            }
            addActivity("Feed refreshed")
        }
    }

    LaunchedEffect(Unit) {
        refreshFeed()
    }

    LaunchedEffect(selectedCreateType) {
        prompt = getDraftPrompt(context, selectedCreateType)
    }

    LaunchedEffect(prompt, selectedCreateType) {
        saveDraftPrompt(context, selectedCreateType, prompt)
    }

    fun saveGeneratedStatusToDb(status: String, contentType: String = "post") {
        val uid = auth.currentUser?.uid ?: return
        val statusRef = FirebaseDatabase.getInstance().reference
            .child("aiStatuses")
            .child(uid)
            .push()

        val payload = mapOf(
            "text" to status,
            "prompt" to prompt.trim(),
            "contentType" to contentType,
            "createdAt" to ServerValue.TIMESTAMP
        )

        statusRef.setValue(payload).addOnCompleteListener { task ->
            scope.launch {
                val message = if (task.isSuccessful) {
                    prompt = ""
                    generatedStatus = ""
                    fetchAllStatuses { statuses ->
                        feedStatuses = statuses
                    }
                    addActivity("You uploaded a $contentType")
                    "${contentType.replaceFirstChar { it.uppercase() }} saved."
                } else {
                    task.exception?.localizedMessage ?: "Could not save status."
                }
                snackbarHostState.showSnackbar(message)
            }
        }
    }

    fun saveStoryToDb(text: String) {
        val uid = auth.currentUser?.uid ?: return
        val storyRef = FirebaseDatabase.getInstance().reference
            .child("stories")
            .child(uid)
            .push()

        val payload = mapOf(
            "text" to text,
            "createdAt" to ServerValue.TIMESTAMP,
            "expiresAt" to (System.currentTimeMillis() + 24L * 60L * 60L * 1000L)
        )

        storyRef.setValue(payload).addOnCompleteListener { task ->
            scope.launch {
                if (task.isSuccessful) {
                    addActivity("You uploaded a story")
                }
                snackbarHostState.showSnackbar(
                    if (task.isSuccessful) "Story uploaded." else "Story upload failed."
                )
            }
        }
    }

    Scaffold(
        topBar = {
            Surface(shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("NexMeet", style = MaterialTheme.typography.titleLarge)
                        Text("Instagram-style social feed", style = MaterialTheme.typography.labelMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { refreshFeed() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh feed")
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Filled.Settings, contentDescription = "Open settings")
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = null,
                        alwaysShowLabel = false
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> {
                val feedItems = feedStatuses.filter {
                    when (selectedFeedFilter) {
                        ContentFilter.All -> true
                        ContentFilter.Posts -> it.contentType.equals("post", ignoreCase = true)
                        ContentFilter.Reels -> it.contentType.equals("reel", ignoreCase = true)
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Stories", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(stories) { story ->
                                Surface(
                                    tonalElevation = 2.dp,
                                    shape = CircleShape,
                                    color = if (story.hasStory) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .size(76.dp)
                                            .padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(if (story.hasStory) "●" else "○")
                                        Text(story.name, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("Trending", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (trendingTopics.isEmpty()) {
                            Text("No trending topics yet", style = MaterialTheme.typography.bodySmall)
                        } else {
                            trendingTopics.take(5).forEach { topic ->
                                Surface(tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#${topic.topic}")
                                        Text("${topic.count} posts ${topic.trend}")
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }

                    item {
                        Text("Feed", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(ContentFilter.All, ContentFilter.Posts, ContentFilter.Reels).forEach { filter ->
                                val selected = selectedFeedFilter == filter
                                Button(
                                    onClick = { selectedFeedFilter = filter },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (selected) "${filter.label} ✓" else filter.label)
                                }
                            }
                        }
                    }

                    if (feedLoading) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    } else if (feedItems.isEmpty()) {
                        item {
                            Surface(tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("No posts yet")
                                    Text("Create from the Create tab", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    } else {
                        items(feedItems) { status ->
                            AIStatusCard(status) { sharedText ->
                                addActivity("You shared a post")
                                scope.launch { snackbarHostState.showSnackbar("Shared: ${sharedText.take(48)}") }
                            }
                        }
                    }
                }
            }

            1 -> {
                val filtered = feedStatuses.filter {
                    val q = searchQuery.trim()
                    val textMatch = q.isBlank() ||
                        it.text.contains(q, ignoreCase = true) ||
                        it.prompt.contains(q, ignoreCase = true) ||
                        it.userEmail.contains(q, ignoreCase = true)
                    val typeMatch = when (selectedSearchFilter) {
                        ContentFilter.All -> true
                        ContentFilter.Posts -> it.contentType.equals("post", ignoreCase = true)
                        ContentFilter.Reels -> it.contentType.equals("reel", ignoreCase = true)
                    }
                    textMatch && typeMatch
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Search", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Search posts, reels, people") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(ContentFilter.All, ContentFilter.Posts, ContentFilter.Reels).forEach { filter ->
                                val selected = selectedSearchFilter == filter
                                Button(onClick = { selectedSearchFilter = filter }, modifier = Modifier.weight(1f)) {
                                    Text(if (selected) "${filter.label} ✓" else filter.label)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("${filtered.size} results", style = MaterialTheme.typography.bodySmall)
                    }

                    item {
                        Text("Suggested accounts", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    items(suggestedUsers) { userHandle ->
                        Surface(tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("@$userHandle", style = MaterialTheme.typography.labelLarge)
                                    Text("Creator account", style = MaterialTheme.typography.labelSmall)
                                }
                                val isFollowing = followingUsers.contains(userHandle)
                                Button(onClick = {
                                    followingUsers = if (isFollowing) {
                                        followingUsers - userHandle
                                    } else {
                                        followingUsers + userHandle
                                    }
                                    addActivity(
                                        if (isFollowing) "You unfollowed @$userHandle" else "You followed @$userHandle"
                                    )
                                }) {
                                    Text(if (isFollowing) "Following" else "Follow")
                                }
                            }
                        }
                    }

                    items(filtered) { status ->
                        AIStatusCard(status) { sharedText ->
                            addActivity("You shared from search")
                            scope.launch { snackbarHostState.showSnackbar("Shared: ${sharedText.take(48)}") }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Create", style = MaterialTheme.typography.titleMedium)
                        Text("Post, Story and Reel creation", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(ContentFilter.Posts, ContentFilter.Reels).forEach { type ->
                                val selected = selectedCreateType == type
                                Button(onClick = {
                                    selectedCreateType = type
                                    generatedStatus = ""
                                    capturedMedia = null
                                }, modifier = Modifier.weight(1f)) {
                                    Text(if (selected) "${type.label} ✓" else type.label)
                                }
                            }
                        }
                    }

                    item {
                        Text("Quick templates", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(quickCaptionTemplates) { template ->
                                Surface(
                                    tonalElevation = 1.dp,
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    TextButton(onClick = {
                                        prompt = template
                                        generatedStatus = createViralStatus(template)
                                    }) {
                                        Text(template)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            label = { Text("Topic for status/reel/post") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Button(
                            onClick = { generatedStatus = createViralStatus(prompt) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Generate AI Caption") }
                    }

                    if (generatedStatus.isNotBlank()) {
                        item {
                            Surface(
                                tonalElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(generatedStatus, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                saveGeneratedStatusToDb(
                                    generatedStatus.ifBlank { createViralStatus(prompt) },
                                    contentType = "post"
                                )
                            }, modifier = Modifier.weight(1f)) {
                                Text("Post Upload")
                            }
                            Button(onClick = {
                                val storyText = generatedStatus.ifBlank { createViralStatus(prompt) }
                                saveStoryToDb(storyText)
                            }, modifier = Modifier.weight(1f)) {
                                Text("Story Upload")
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                saveGeneratedStatusToDb(
                                    generatedStatus.ifBlank { createViralStatus(prompt) },
                                    contentType = "reel"
                                )
                            }, modifier = Modifier.weight(1f)) {
                                Text("Reel Upload")
                            }
                            Button(onClick = {
                                launchCameraFor(selectedCreateType)
                            }, modifier = Modifier.weight(1f)) {
                                Text("Open Camera")
                            }
                        }
                    }

                    if (capturedMedia != null) {
                        item {
                            Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Camera Preview (${capturedMediaType.label})", style = MaterialTheme.typography.labelLarge)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Image(
                                        bitmap = capturedMedia!!.asImageBitmap(),
                                        contentDescription = "Captured media preview",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(220.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            saveGeneratedStatusToDb(
                                                status = generatedStatus.ifBlank {
                                                    "Captured from camera for ${capturedMediaType.label.lowercase()}"
                                                },
                                                contentType = if (capturedMediaType == ContentFilter.Reels) {
                                                    "reel"
                                                } else {
                                                    "post"
                                                }
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Upload Camera ${capturedMediaType.label.dropLast(1)}")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                val myPosts = feedStatuses.count { it.uid == currentUser?.uid }
                val myReels = feedStatuses.count {
                    it.uid == currentUser?.uid && it.contentType.equals("reel", ignoreCase = true)
                }
                val myTotalLikes = feedStatuses.filter { it.uid == currentUser?.uid }.sumOf { it.likes }
                val myTotalViews = feedStatuses.filter { it.uid == currentUser?.uid }.sumOf { it.views }
                val iqScore = calculateCreatorIqScore(myPosts, myReels, myTotalLikes, myTotalViews)

                fun respondFromIqAi(question: String): String {
                    val lower = question.lowercase()
                    return when {
                        lower.contains("reel") -> "Use 3-part reel formula: Hook (0-2s), Value (3-15s), CTA (last 2s). Post 1 reel daily for 14 days."
                        lower.contains("caption") -> "Caption formula: 1 bold hook + 1 relatable line + 1 CTA. Example: 'Consistency > motivation. Which habit are you building this week?'"
                        lower.contains("growth") || lower.contains("viral") -> "Growth sprint: 2 reels/day, 1 story every 4 hours, 15 meaningful comments/day on niche creators."
                        lower.contains("hashtag") -> "Use 3 broad + 5 niche + 2 branded hashtags. Keep under 10 to avoid spam feel."
                        lower.contains("schedule") || lower.contains("time") -> "Best test schedule: 9 AM, 1 PM, 8 PM. Track 7 days, then keep top 2 slots."
                        else -> "For your current profile (IQ ${iqScore}/100), prioritize short reels, stronger hooks, and more story consistency for fastest lift."
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("IQ AI Assistant", style = MaterialTheme.typography.titleMedium)
                        Text("Meta-style creator coach for your account", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Creator IQ Score: $iqScore/100", style = MaterialTheme.typography.titleSmall)
                                Text("Posts: $myPosts | Reels: $myReels | Likes: $myTotalLikes | Views: $myTotalViews")
                            }
                        }
                    }

                    items(aiMessages) { message ->
                        Surface(
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth(),
                            color = if (message.role == "ai") {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = if (message.role == "ai") "IQ AI: ${message.text}" else "You: ${message.text}",
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = aiInput,
                            onValueChange = { aiInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Ask IQ AI anything") }
                        )
                    }

                    item {
                        Button(
                            onClick = {
                                val question = aiInput.trim()
                                if (question.isNotEmpty()) {
                                    val answer = respondFromIqAi(question)
                                    aiMessages = aiMessages + IQMessage("user", question) + IQMessage("ai", answer)
                                    addActivity("You asked IQ AI")
                                    aiInput = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ask IQ AI")
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "Give me 7-day growth plan",
                                "Best reel hooks today",
                                "Caption for motivation post"
                            ).forEach { quickPrompt ->
                                Button(
                                    onClick = {
                                        aiInput = quickPrompt
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Quick")
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                val reelItems = feedStatuses.filter { it.contentType.equals("reel", ignoreCase = true) }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Reels", style = MaterialTheme.typography.titleMedium)
                        Text("Short video style feed", style = MaterialTheme.typography.bodySmall)
                    }
                    if (reelItems.isEmpty()) {
                        item {
                            Text("No reels yet. Use Create tab to upload.")
                        }
                    } else {
                        items(reelItems.take(20)) { status ->
                            Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("@${status.userEmail.substringBefore("@")}", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(status.text, style = MaterialTheme.typography.bodyLarge)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("❤️ ${status.likes}")
                                        Text("👁 ${status.views}")
                                        Text("🎬 Reel")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            5 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("Activity", style = MaterialTheme.typography.titleMedium)
                        Text("Likes, follows and comments updates", style = MaterialTheme.typography.bodySmall)
                    }

                    items(activityFeed) { activityItem ->
                        Surface(tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                activityItem,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            else -> {
                val myPosts = feedStatuses.count { it.uid == currentUser?.uid }
                val myReels = feedStatuses.count {
                    it.uid == currentUser?.uid && it.contentType.equals("reel", ignoreCase = true)
                }
                val myTotalLikes = feedStatuses.filter { it.uid == currentUser?.uid }.sumOf { it.likes }
                val myTotalViews = feedStatuses.filter { it.uid == currentUser?.uid }.sumOf { it.views }
                val followingCount = followingUsers.size
                val profileScore = calculateCreatorIqScore(myPosts, myReels, myTotalLikes, myTotalViews)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Profile", style = MaterialTheme.typography.titleMedium)
                    Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(currentUser?.email ?: "NexMeet User")
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Posts: $myPosts")
                            Text("Reels: $myReels")
                            Text("Likes: $myTotalLikes")
                            Text("Views: $myTotalViews")
                            Text("Following: $followingCount")
                            Text("Creator score: $profileScore/100")
                        }
                    }

                    Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                        Text("Account Settings")
                    }
                    Button(onClick = { auth.signOut() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Logout")
                    }
                }
            }
        }
    }
}

data class SocialNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

data class StoryItem(
    val name: String,
    val hasStory: Boolean
)

enum class ContentFilter(val label: String) {
    All("All"),
    Posts("Posts"),
    Reels("Reels")
}

data class IQMessage(
    val role: String,
    val text: String
)

@Composable
fun SettingsScreen(auth: FirebaseAuth, onBack: () -> Unit) {
    val context = LocalContext.current
    var savedAccounts by remember { mutableStateOf(getSavedAccounts(context)) }
    val currentEmail = auth.currentUser?.email.orEmpty()
    val currentUid = auth.currentUser?.uid.orEmpty()
    var showEarningsDetails by remember { mutableStateOf(false) }
    var userEarnings by remember { mutableStateOf(UserEarnings()) }
    var earningBreakdown by remember { mutableStateOf(EarningBreakdown()) }
    var isLoadingEarnings by remember { mutableStateOf(true) }

    LaunchedEffect(currentUid) {
        if (currentUid.isNotEmpty()) {
            fetchUserEarnings(currentUid) { earnings ->
                userEarnings = earnings
                isLoadingEarnings = false
            }
            fetchEarningBreakdown(currentUid) { breakdown ->
                earningBreakdown = breakdown
            }
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineSmall)
            
            // Accounts Section
            Text("Accounts", style = MaterialTheme.typography.titleMedium)

            if (savedAccounts.isEmpty()) {
                Text("No saved accounts yet.")
            } else {
                savedAccounts.forEach { accountEmail ->
                    Surface(
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(accountEmail)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (accountEmail == currentEmail) {
                                    Text("Active account")
                                } else {
                                    Button(onClick = {
                                        setSelectedAccountEmail(context, accountEmail)
                                        auth.signOut()
                                    }) {
                                        Text("Switch")
                                    }
                                }

                                TextButton(onClick = {
                                    removeSavedAccount(context, accountEmail)
                                    savedAccounts = getSavedAccounts(context)
                                }) {
                                    Text("Remove")
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    setSelectedAccountEmail(context, "")
                    auth.signOut()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Another Account")
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Real Earnings Dashboard
            Text("💰 Earnings", style = MaterialTheme.typography.titleMedium)
            
            if (isLoadingEarnings) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                Surface(
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total Earnings", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "₹${String.format("%.2f", userEarnings.totalEarnings)}",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                            Text("📈", style = MaterialTheme.typography.headlineLarge)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                tonalElevation = 1.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Pending", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        "₹${String.format("%.2f", userEarnings.pendingEarnings)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Surface(
                                tonalElevation = 1.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Withdrawn", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        "₹${String.format("%.2f", userEarnings.withdrawnEarnings)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { showEarningsDetails = !showEarningsDetails },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Withdraw ₹${String.format("%.2f", userEarnings.pendingEarnings)}")
                        }

                        if (showEarningsDetails) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                tonalElevation = 1.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Earnings Breakdown", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("From Likes", style = MaterialTheme.typography.bodySmall)
                                        Text("₹${String.format("%.2f", earningBreakdown.fromLikes)}")
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("From Views", style = MaterialTheme.typography.bodySmall)
                                        Text("₹${String.format("%.2f", earningBreakdown.fromViews)}")
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("From Tips", style = MaterialTheme.typography.bodySmall)
                                        Text("₹${String.format("%.2f", earningBreakdown.fromTips)}")
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Payment Methods", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    listOf("Bank Account", "UPI", "PayPal").forEach { method ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(method, style = MaterialTheme.typography.bodySmall)
                                            Text("✓", color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            // Monetization Section
            Text("Monetization", style = MaterialTheme.typography.titleMedium)
            Surface(
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "💸 Earn Real Money",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Get paid for likes, views, tips & sponsorships",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "✅ Live & Active",
                            modifier = Modifier.padding(8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextButton(onClick = onBack) {
                Text("← Back")
            }
        }
    }
}

data class AIStatus(
    val uid: String = "",
    val userEmail: String = "",
    val text: String = "",
    val prompt: String = "",
    val createdAt: Long = 0L,
    val likes: Int = 0,
    val views: Int = 0,
    val contentType: String = "post"
)

data class TrendingTopic(
    val topic: String = "",
    val count: Int = 0,
    val trend: String = "📈" // up, down, stable
)

data class UserEarnings(
    val uid: String = "",
    val totalEarnings: Double = 0.0,
    val pendingEarnings: Double = 0.0,
    val withdrawnEarnings: Double = 0.0,
    val lastUpdated: Long = 0L
)

data class EarningBreakdown(
    val fromLikes: Double = 0.0,  // ₹0.05 per like
    val fromViews: Double = 0.0,  // ₹0.01 per 10 views
    val fromTips: Double = 0.0,   // Direct tips from users
    val updatedAt: Long = 0L
)

data class TipTransaction(
    val tipper: String = "",
    val creator: String = "",
    val amount: Double = 0.0,
    val statusId: String = "",
    val timestamp: Long = 0L,
    val transactionId: String = ""
)

@Composable
fun AIStatusCard(status: AIStatus, onShare: (String) -> Unit = {}) {
    var showTipDialog by remember { mutableStateOf(false) }
    var tipAmount by remember { mutableStateOf("") }
    var likeCount by remember(status.uid, status.createdAt) { mutableIntStateOf(status.likes) }
    var isLiked by remember(status.uid, status.createdAt) { mutableStateOf(false) }
    var isSaved by remember(status.uid, status.createdAt) { mutableStateOf(false) }
    var isFollowing by remember(status.uid) { mutableStateOf(false) }
    var commentInput by remember(status.uid, status.createdAt) { mutableStateOf("") }
    var comments by remember(status.uid, status.createdAt) { mutableStateOf(listOf<String>()) }

    Surface(
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // User Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        status.userEmail.substringBefore("@"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        formatTimestamp(status.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        status.contentType.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                // Pro Badge
                if (status.likes > 50) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            "⭐ Pro",
                            modifier = Modifier.padding(4.dp, 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status Text
            Text(status.text, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))

            // Prompt
            Text(
                "Prompt: ${status.prompt}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { isFollowing = !isFollowing },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isFollowing) "Following" else "Follow")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Instagram-style interaction row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        if (isLiked) {
                            likeCount = (likeCount - 1).coerceAtLeast(0)
                        } else {
                            likeCount += 1
                        }
                        isLiked = !isLiked
                    }) {
                        Text(if (isLiked) "Liked $likeCount" else "Like $likeCount")
                    }
                    TextButton(onClick = {
                        if (commentInput.isNotBlank()) {
                            comments = (listOf(commentInput.trim()) + comments).take(8)
                            commentInput = ""
                        }
                    }) {
                        Text("Comment ${comments.size}")
                    }
                    TextButton(onClick = { onShare(status.text) }) {
                        Text("Share")
                    }
                }
                TextButton(onClick = { isSaved = !isSaved }) {
                    Text(if (isSaved) "Saved" else "Save")
                }
            }

            Text("${status.views} views", style = MaterialTheme.typography.labelSmall)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = commentInput,
                onValueChange = { commentInput = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Add a comment") },
                singleLine = true
            )

            if (comments.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                comments.take(3).forEach { comment ->
                    Text("- $comment", style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tip Button
            Button(
                onClick = { showTipDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("💸 Send Tip")
            }

            // Tip Dialog
            if (showTipDialog) {
                Surface(
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text("Send a tip to creator", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("₹10", "₹50", "₹100", "₹500").forEach { amount ->
                                Button(
                                    onClick = {
                                        tipAmount = amount.replace("₹", "")
                                        processTip(status.uid, tipAmount.toDoubleOrNull() ?: 10.0)
                                        showTipDialog = false
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(amount)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { showTipDialog = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancel")
                        }
                    }
                }
            }
        }
    }
}

fun processTip(creatorUid: String, amount: Double) {
    val currentUser = FirebaseAuth.getInstance().currentUser ?: return
    val timestamp = System.currentTimeMillis()
    val transactionId = "tip_${timestamp}_${(Math.random() * 10000).toInt()}"

    val tipData = mapOf(
        "tipper" to currentUser.email,
        "creator" to creatorUid,
        "amount" to amount,
        "timestamp" to timestamp,
        "transactionId" to transactionId
    )

    FirebaseDatabase.getInstance().reference
        .child("tips")
        .push()
        .setValue(tipData)

    // Update creator earnings
    updateCreatorEarnings(creatorUid, amount, "tip")
}

fun updateCreatorEarnings(creatorUid: String, amount: Double, source: String) {
    FirebaseDatabase.getInstance().reference
        .child("earnings")
        .child(creatorUid)
        .get()
        .addOnSuccessListener { snapshot ->
            val currentEarnings = snapshot.getValue(UserEarnings::class.java) ?: UserEarnings()

            val updatedEarnings = currentEarnings.copy(
                uid = creatorUid,
                pendingEarnings = currentEarnings.pendingEarnings + amount,
                lastUpdated = System.currentTimeMillis()
            )

            FirebaseDatabase.getInstance().reference
                .child("earnings")
                .child(creatorUid)
                .setValue(updatedEarnings)

            // Update breakdown
            updateEarningBreakdown(creatorUid, amount, source)
        }
}

fun updateEarningBreakdown(creatorUid: String, amount: Double, source: String) {
    FirebaseDatabase.getInstance().reference
        .child("earning_breakdown")
        .child(creatorUid)
        .get()
        .addOnSuccessListener { snapshot ->
            val currentBreakdown = snapshot.getValue(EarningBreakdown::class.java) ?: EarningBreakdown()

            val updated = when (source) {
                "like" -> currentBreakdown.copy(fromLikes = currentBreakdown.fromLikes + amount)
                "view" -> currentBreakdown.copy(fromViews = currentBreakdown.fromViews + amount)
                "tip" -> currentBreakdown.copy(fromTips = currentBreakdown.fromTips + amount)
                else -> currentBreakdown
            }.copy(updatedAt = System.currentTimeMillis())

            FirebaseDatabase.getInstance().reference
                .child("earning_breakdown")
                .child(creatorUid)
                .setValue(updated)
        }
}

fun fetchUserEarnings(uid: String, callback: (UserEarnings) -> Unit) {
    FirebaseDatabase.getInstance().reference
        .child("earnings")
        .child(uid)
        .addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val earnings = snapshot.getValue(UserEarnings::class.java)
                    ?: UserEarnings(uid = uid)
                callback(earnings)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(UserEarnings(uid = uid))
            }
        })
}

fun fetchEarningBreakdown(uid: String, callback: (EarningBreakdown) -> Unit) {
    FirebaseDatabase.getInstance().reference
        .child("earning_breakdown")
        .child(uid)
        .addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val breakdown = snapshot.getValue(EarningBreakdown::class.java)
                    ?: EarningBreakdown()
                callback(breakdown)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(EarningBreakdown())
            }
        })
}

fun formatTimestamp(timestamp: Long): String {
    if (timestamp == 0L) return "Just now"
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60000 -> "Just now"
        diff < 3600000 -> "${diff / 60000}m ago"
        diff < 86400000 -> "${diff / 3600000}h ago"
        else -> "${diff / 86400000}d ago"
    }
}

fun generateTrendingTopics(statuses: List<AIStatus>, callback: (List<TrendingTopic>) -> Unit) {
    val topicCounts = mutableMapOf<String, Int>()

    statuses.forEach { status ->
        val words = status.prompt.split(" ")
        words.forEach { word ->
            if (word.length > 3) {
                topicCounts[word] = topicCounts.getOrDefault(word, 0) + 1
            }
        }
    }

    val trending = topicCounts
        .map { (topic, count) ->
            TrendingTopic(
                topic = topic.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase() else ch.toString() },
                count = count,
                trend = if (count > 3) "📈" else if (count == 3) "➡️" else "📉"
            )
        }
        .sortedByDescending { it.count }
        .take(10)

    callback(trending)
}

fun calculateCreatorIqScore(posts: Int, reels: Int, likes: Int, views: Int): Int {
    val contentScore = (posts * 2) + (reels * 3)
    val engagementScore = (likes / 5) + (views / 40)
    return (20 + contentScore + engagementScore).coerceIn(20, 100)
}

fun fetchAllStatuses(callback: (List<AIStatus>) -> Unit) {
    val rootRef = FirebaseDatabase.getInstance().reference
    rootRef.child("users")
        .addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(usersSnapshot: DataSnapshot) {
                val emailMap = mutableMapOf<String, String>()
                usersSnapshot.children.forEach { userNode ->
                    val uid = userNode.key.orEmpty()
                    val email = userNode.child("email").getValue(String::class.java).orEmpty()
                    if (uid.isNotBlank() && email.isNotBlank()) {
                        emailMap[uid] = email
                    }
                }

                rootRef.child("aiStatuses")
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            val statuses = mutableListOf<AIStatus>()
                            snapshot.children.forEach { userSnapshot ->
                                val uid = userSnapshot.key ?: ""
                                val userEmail = emailMap[uid] ?: getUserEmailFromUid(uid)
                                userSnapshot.children.forEach { statusSnapshot ->
                                    try {
                                        val status = statusSnapshot.getValue(AIStatus::class.java)
                                        if (status != null) {
                                            val stableSeed = "${uid}_${statusSnapshot.key.orEmpty()}"
                                            statuses.add(
                                                status.copy(
                                                    uid = uid,
                                                    userEmail = userEmail,
                                                    likes = if (status.likes > 0) status.likes else stableMetric(stableSeed, 8, 180),
                                                    views = if (status.views > 0) status.views else stableMetric(stableSeed.reversed(), 40, 900),
                                                    contentType = status.contentType.ifBlank { "post" }
                                                )
                                            )
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            }
                            statuses.sortByDescending { it.createdAt }
                            callback(statuses)
                        }

                        override fun onCancelled(error: DatabaseError) {
                            callback(emptyList())
                        }
                    })
            }

            override fun onCancelled(error: DatabaseError) {
                callback(emptyList())
            }
        })
}

fun getUserEmailFromUid(uid: String): String {
    return "user_${uid.take(6)}" // Placeholder
}

fun stableMetric(seed: String, min: Int, spread: Int): Int {
    if (spread <= 0) return min
    val hash = seed.hashCode().let { if (it == Int.MIN_VALUE) 0 else kotlin.math.abs(it) }
    return min + (hash % spread)
}

private fun getAppPrefs(context: Context) =
    context.getSharedPreferences(APP_PREFS_NAME, Context.MODE_PRIVATE)

private fun saveAccountEmail(context: Context, email: String) {
    val prefs = getAppPrefs(context)
    val updated = prefs.getStringSet(KEY_SAVED_ACCOUNTS, emptySet()).orEmpty().toMutableSet()
    updated.add(email)
    prefs.edit().putStringSet(KEY_SAVED_ACCOUNTS, updated).apply()
}

private fun getSavedAccounts(context: Context): List<String> {
    return getAppPrefs(context)
        .getStringSet(KEY_SAVED_ACCOUNTS, emptySet())
        .orEmpty()
        .sorted()
}

private fun removeSavedAccount(context: Context, email: String) {
    val prefs = getAppPrefs(context)
    val updated = prefs.getStringSet(KEY_SAVED_ACCOUNTS, emptySet()).orEmpty().toMutableSet()
    updated.remove(email)
    prefs.edit().putStringSet(KEY_SAVED_ACCOUNTS, updated).apply()
}

private fun setSelectedAccountEmail(context: Context, email: String) {
    getAppPrefs(context).edit().putString(KEY_SELECTED_ACCOUNT_EMAIL, email).apply()
}

private fun getSelectedAccountEmail(context: Context): String {
    return getAppPrefs(context).getString(KEY_SELECTED_ACCOUNT_EMAIL, "").orEmpty()
}

private fun getDraftPrompt(context: Context, contentType: ContentFilter): String {
    val key = if (contentType == ContentFilter.Reels) KEY_DRAFT_REEL_PROMPT else KEY_DRAFT_POST_PROMPT
    return getAppPrefs(context).getString(key, "").orEmpty()
}

private fun saveDraftPrompt(context: Context, contentType: ContentFilter, prompt: String) {
    val key = if (contentType == ContentFilter.Reels) KEY_DRAFT_REEL_PROMPT else KEY_DRAFT_POST_PROMPT
    getAppPrefs(context).edit().putString(key, prompt).apply()
}

