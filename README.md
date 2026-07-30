# Durani AI π
**Your Intelligent AI Assistant for Smart Social Media Management.**

An Android application that helps users manage their Facebook Pages and Profiles using AI-powered content generation, scheduling automation, and analytics insights — all via Meta's official APIs and with complete user control over permissions.

---

## Features

### Core Features
- **Secure OAuth Login**: Official Facebook SDK login, no password storage
- **Facebook Page Management**: Connect managed Pages and publish content
- **Facebook Profile Connection**: Read-only profile insights (personal profiles cannot be auto-posted due to Meta policy)
- **Dark/Light Theme**: Premium neon glassmorphism UI with Material Design 3

### AI Content Creation
- Generate captions, hashtags, and video titles
- Rewrite and translate posts to multiple languages
- Generate social media ideas and image descriptions
- SEO-friendly post optimization
- ChatGPT-like AI assistant for natural language commands

### Media Management
- Upload and organize photos/videos/text posts
- Organize media into folders
- Preview before publishing
- Batch operations

### Automation & Scheduling
- Schedule posts for future times
- Daily, weekly, and monthly recurrence
- Automatic publishing with retry logic
- Queue multiple posts
- Push notifications for publish status

### Analytics
- Page insights (reach, engagement, likes, comments, shares)
- Cached offline analytics
- AI recommendations for improving performance

### Security
- **Encrypted Token Storage**: AES256-GCM encryption via androidx.security
- **OAuth Only**: No password storage, ever
- **User-Controlled Permissions**: Users grant explicit permissions through Facebook's official login flow
- **HTTPS Enforced**: No cleartext traffic
- **No Unofficial APIs**: Only Meta's documented, public Graph API endpoints

---

## Architecture

### Tech Stack
- **Language**: Kotlin with Jetpack Compose
- **Architecture**: MVVM with Repository pattern
- **Local Storage**: Room Database (offline cache)
- **Networking**: Retrofit + OkHttp
- **Dependency Injection**: Hilt
- **Task Scheduling**: WorkManager
- **Authentication**: Firebase Auth + Facebook Official SDK
- **Notifications**: Firebase Cloud Messaging
- **Crash Reporting**: Firebase Crashlytics
- **Performance Monitoring**: Firebase Performance Monitoring

### Project Structure
```
DuraniAIPi/
├── app/
│   ├── build.gradle.kts           # App-level dependencies
│   ├── proguard-rules.pro         # Obfuscation rules
│   ├── src/main/
│   │   ├── java/com/durani/aipi/
│   │   │   ├── di/                # Dependency injection (Hilt)
│   │   │   ├── navigation/        # Compose navigation graph
│   │   │   ├── ui/
│   │   │   │   ├── theme/         # Colors, typography, Material3 theme
│   │   │   │   ├── screens/       # All Compose screens
│   │   │   │   └── components/    # Reusable UI components
│   │   │   ├── data/
│   │   │   │   ├── local/         # Room entities, DAOs, database
│   │   │   │   ├── remote/        # Retrofit API services
│   │   │   │   └── repository/    # Repository layer
│   │   │   ├── domain/model/      # Domain models (business logic)
│   │   │   ├── facebook/          # Facebook SDK integration
│   │   │   ├── worker/            # WorkManager tasks
│   │   │   ├── DuraniApp.kt       # Application class
│   │   │   └── MainActivity.kt    # Entry point
│   │   ├── AndroidManifest.xml
│   │   └── res/
│   │       ├── values/            # strings.xml, themes.xml
│   │       ├── drawable/          # (add custom icons/drawables as needed)
│   │       ├── mipmap-*/          # App icons
│   │       └── xml/               # network_security_config.xml
│   └── google-services.json       # Firebase config (see setup)
├── build.gradle.kts               # Top-level Gradle
├── settings.gradle.kts            # Gradle settings
├── gradle.properties              # Gradle properties
└── README.md                      # This file
```

---

## Setup Instructions

### Prerequisites
1. **Android Studio**: Latest stable version (Electric Eel or newer)
2. **Java 17+**: Required by this project
3. **Facebook App**: Created on [developers.facebook.com](https://developers.facebook.com)
4. **Firebase Project**: Created on [Firebase Console](https://console.firebase.google.com)

### Step 1: Clone & Open Project
```bash
git clone <repository-url>
cd DuraniAIPi
open -a "Android Studio" .
```

### Step 2: Facebook App Setup

1. **Create a Facebook App**:
   - Go to [developers.facebook.com](https://developers.facebook.com)
   - Click "Create App" → "Consumer"
   - Choose "Business" as the app type
   - Fill in app name and business email

2. **Add Facebook Login Product**:
   - In your app dashboard, click "Add Product"
   - Find "Facebook Login" and click "Setup"
   - Choose "Android"
   - Follow the setup wizard:
     - **Package Name**: `com.durani.aipi`
     - **Class Name**: `com.durani.aipi.MainActivity`
     - Download your key hash:
       ```bash
       keytool -exportcert -alias androiddebugkey -keystore ~/.android/debug.keystore | openssl sha1 -binary | base64
       ```
     - Paste the key hash in the Facebook dashboard

3. **Set Required Permissions**:
   - In "Settings" → "Basic", find your **App ID** and **Client Token**
   - In "Roles" → "Test Users", add your Facebook test account
   - In "Settings" → "App Roles", ensure your account has "Admin" access

4. **App Review** (for production):
   - Submit for review: `pages_show_list`, `pages_read_engagement`, `pages_manage_posts`, `pages_manage_metadata`
   - Wait for Meta approval before releasing to production

### Step 3: Firebase Setup

1. **Create a Firebase Project**:
   - Go to [Firebase Console](https://console.firebase.google.com)
   - Click "Create Project"
   - Enable Analytics (optional but recommended)
   - Create for Android

2. **Add Your App to Firebase**:
   - Register Android app with package name `com.durani.aipi`
   - Download `google-services.json`
   - Place it in `app/` directory (next to build.gradle.kts)

3. **Enable Required Services**:
   - Authentication → Enable "Email/Password" (optional, for backend login)
   - Cloud Messaging → Copy your **Server Key** (for push notifications backend)
   - Crashlytics → Enabled by default once google-services.json is added
   - Performance Monitoring → Enabled by default

### Step 4: Update Configuration Files

1. **app/src/main/res/values/strings.xml**:
   ```xml
   <string name="facebook_app_id">YOUR_FACEBOOK_APP_ID</string>
   <string name="facebook_client_token">YOUR_FACEBOOK_CLIENT_TOKEN</string>
   <string name="fb_login_protocol_scheme">fbYOUR_FACEBOOK_APP_ID</string>
   ```
   - Replace `YOUR_FACEBOOK_APP_ID` with your actual App ID
   - Replace `YOUR_FACEBOOK_CLIENT_TOKEN` with your actual Client Token
   - Both are found in Facebook App Dashboard → Settings → Basic

2. **app/build.gradle.kts**:
   - Verify the `applicationId` is `com.durani.aipi`
   - Verify `minSdk = 26` and `targetSdk = 34` (or latest)

3. **app/src/main/java/com/durani/aipi/di/AppModule.kt** (AI Backend):
   - If you're hosting your own AI backend (LLM proxy), update:
     ```kotlin
     private const val AI_BACKEND_BASE_URL = "https://your-ai-backend.example.com/"
     ```
   - Otherwise, use a public LLM API (e.g., Anthropic, OpenAI)

### Step 5: Build & Run

1. **Sync Gradle**:
   ```bash
   # In Android Studio: File → Sync Now
   ```

2. **Build Debug APK**:
   ```bash
   ./gradlew assembleDebug
   ```

3. **Install on Emulator/Device**:
   ```bash
   # Via Android Studio: Run → Run 'app'
   # Or via CLI:
   ./gradlew installDebug
   ```

4. **Test Login**:
   - Launch the app
   - Tap "Connect Facebook"
   - Log in with your Facebook test account
   - Approve requested permissions
   - You should now see connected Pages on the Dashboard

---

## API Integrations

### Facebook Graph API
**Base URL**: `https://graph.facebook.com/v19.0/`

The app calls only official, documented Graph API endpoints:
- `GET /me/accounts` – Fetch managed Pages
- `GET /{pageId}/insights` – Fetch Page performance metrics
- `POST /{pageId}/feed` – Publish text posts
- `POST /{pageId}/photos` – Publish photos
- `POST /{pageId}/videos` – Publish videos

**No Personal Profile Posting**: Facebook does not provide an API to automatically post to personal profiles. The app does not attempt to bypass this — it simply disables personal-profile publishing.

### AI Content Backend
**Base URL**: `https://api.durani-ai-backend.example.com/` (customizable)

Endpoints:
- `POST /v1/generate/caption` – Generate post captions
- `POST /v1/generate/hashtags` – Generate hashtags
- `POST /v1/generate/rewrite` – Rewrite existing posts
- `POST /v1/generate/translate` – Translate posts
- `POST /v1/generate/ideas` – Generate social media ideas
- `POST /v1/generate/image-description` – Describe images
- `POST /v1/generate/video-title` – Generate video titles
- `POST /v1/generate/seo-post` – SEO-optimize posts
- `POST /v1/chat` – ChatGPT-like conversations
- `POST /v1/recommendations` – AI recommendations based on insights

**Build Your Backend**:
You need to host your own backend that:
1. Accepts these POST requests
2. Forwards to your chosen LLM (Anthropic Claude, OpenAI GPT, etc.)
3. Returns JSON responses matching the expected schema

Example Node.js backend (stub):
```javascript
const express = require('express');
const app = express();

app.post('/v1/generate/caption', async (req, res) => {
  const { topic, tone } = req.body;
  const caption = await generateWithLLM(topic, tone);
  res.json({ text: caption });
});

// ... other endpoints
```

---

## Security Notes

### OAuth & Tokens
- The app uses **Facebook's official OAuth 2.0 login flow** — no password is ever requested or stored
- Access tokens are encrypted using **AES256-GCM** via `androidx.security.EncryptedSharedPreferences`
- Tokens are scoped to only the permissions the user explicitly grants during login
- Users can revoke access at any time from Facebook Account Settings

### Network Security
- **HTTPS only**: `network_security_config.xml` disables cleartext traffic
- **No logging of credentials**: OkHttp interceptor logs only status lines, not request/response bodies
- **API key management**: Never commit real credentials — use environment variables or Gradle build variants for production secrets

### Permissions
The app requests only what it needs:
- `INTERNET` – API calls
- `POST_NOTIFICATIONS` – Publishing status alerts
- `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO` – User selects files to upload

Facebook SDK permissions requested during login:
- `public_profile` – Display user identity
- `pages_show_list` – List Pages you manage
- `pages_read_engagement` – Read post engagement metrics
- `pages_manage_posts` – Publish text/photo/video to Pages
- `pages_manage_metadata` – Access Page insights

---

## Known Limitations

### Facebook
1. **Personal Profile Posting**: Meta does not provide an API to automatically post to personal profiles. This app does not attempt to bypass this — it is by design.
2. **Rate Limits**: Facebook applies rate limits to Graph API calls. The app respects these; failed publishes are retried via WorkManager with exponential backoff.
3. **File Size Limits**: Images are capped at ~5MB, videos at ~4GB per Meta's limits.

### AI Backend
- Responses depend on your backend's LLM provider (latency, accuracy, rate limits)
- Ensure your backend is available 24/7 or add fallback responses

---

## Troubleshooting

### "Facebook login fails with 'Invalid package key hash'"
**Solution**: Re-run the keytool command and update the key hash in Facebook App Dashboard:
```bash
keytool -exportcert -alias androiddebugkey -keystore ~/.android/debug.keystore -storepass android -keypass android | openssl sha1 -binary | base64
```

### "google-services.json not found"
**Solution**: Download `google-services.json` from Firebase Console and place it in the `app/` directory.

### "AI content API returns 404"
**Solution**: Update `AppModule.kt` with the correct AI backend base URL. Ensure your backend is running and accessible.

### "Scheduled posts not publishing"
**Solution**: 
- Ensure WorkManager is running (not force-stopped)
- Check Firebase logs for any errors
- Verify the page access token is still valid (re-authenticate if needed)

### "Crash on startup: DexPathList"
**Solution**: 
- Invalidate Caches and Restart Android Studio
- Run `./gradlew clean`
- Rebuild

---

## Development Workflow

### Adding a New Screen
1. Create a `XXXScreen.kt` in `ui/screens/xxx/`
2. Create a corresponding `XXXViewModel.kt`
3. Add a new route to `navigation/NavGraph.kt`:
   ```kotlin
   composable(Screen.MyScreen.route) { MyScreen() }
   ```
4. Update `Screen` sealed class with the new route

### Adding a New API Endpoint
1. Add method to `data/remote/ApiServices.kt`
2. Create a repository method in `data/repository/`
3. Inject the repository into the ViewModel
4. Call from the screen

### Database Schema Changes
1. Update the entity in `data/local/entity/`
2. Increment the `version` in `AppDatabase.kt`
3. Implement a migration or use `fallbackToDestructiveMigration()`

---

## Release Checklist

- [ ] All Facebook permissions submitted for App Review
- [ ] Firebase production credentials configured
- [ ] AI backend URL updated and tested
- [ ] ProGuard rules verified (`proguard-rules.pro`)
- [ ] Release keystore created and secured
- [ ] Version code and name updated in `build.gradle.kts`
- [ ] All strings externalized (no hardcoded values)
- [ ] Privacy Policy and Terms of Service prepared
- [ ] APK/AAB tested on real device
- [ ] App signed with release key
- [ ] Uploaded to Google Play Store

---

## Support & Contribution

For issues, feature requests, or PRs, please open an issue on the repository.

### Contributors
- Built with ❤️ using Kotlin, Jetpack Compose, and Meta's official APIs

---

## License

[Specify your license here, e.g., MIT, Apache 2.0, etc.]

---

## Disclaimer

**This app complies with Meta's Platform Policies**. It does not:
- Scrape Facebook
- Bypass authentication or rate limits
- Post to personal profiles without official API support
- Store passwords
- Share user data with third parties without consent

By using this app, you agree to Meta's Terms of Service and acknowledge that your actions on Facebook (e.g., publishing posts) are your responsibility.

---

**Last Updated**: July 29, 2026  
**Durani AI π v1.0.0**
