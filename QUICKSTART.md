# Quick Start Guide

## 5-Minute Setup

### 1. Open in Android Studio
```bash
cd DuraniAIPi
open -a "Android Studio" .
```

### 2. Add Firebase Config
- Download `google-services.json` from Firebase Console
- Place in `app/` directory

### 3. Update Facebook Credentials
Edit `app/src/main/res/values/strings.xml`:
```xml
<string name="facebook_app_id">YOUR_APP_ID</string>
<string name="facebook_client_token">YOUR_CLIENT_TOKEN</string>
<string name="fb_login_protocol_scheme">fbYOUR_APP_ID</string>
```

### 4. Build & Run
```bash
# In Android Studio: Run → Run 'app'
# Or via CLI:
./gradlew installDebug
```

### 5. Test
- Tap "Connect Facebook"
- Log in with your Facebook test account
- See your managed Pages on the Dashboard

---

## Detailed Setup
See **README.md** for complete setup instructions with Facebook App configuration.

---

## Common Issues

| Issue | Solution |
|-------|----------|
| `google-services.json` not found | Download from Firebase Console, place in `app/` |
| Facebook login fails | Verify App ID, Client Token, and key hash |
| AI API returns 404 | Update `AppModule.kt` with correct backend URL |
| Gradle sync fails | Run `./gradlew clean`, then sync in Android Studio |

---

## File Checklist
- [ ] `app/google-services.json` (download from Firebase)
- [ ] `app/src/main/res/values/strings.xml` (update Facebook credentials)
- [ ] `app/src/main/java/com/durani/aipi/di/AppModule.kt` (update AI backend URL if needed)

---

**That's it!** You're ready to build and test. See README.md for advanced setup and deployment.
