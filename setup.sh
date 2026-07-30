#!/bin/bash

# Durani AI π Setup Script
# Automates initial project setup for development

set -e

echo "🚀 Durani AI π Setup Script"
echo "================================"
echo ""

# Check if running on macOS or Linux
if [[ "$OSTYPE" == "darwin"* ]]; then
    echo "✓ Detected macOS"
    SDK_PATH="$HOME/Library/Android/sdk"
elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
    echo "✓ Detected Linux"
    SDK_PATH="$HOME/Android/Sdk"
else
    echo "❌ Unsupported OS. Please run on macOS or Linux."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | grep -oP 'version "\K[0-9]+' | head -1)
if [[ $JAVA_VERSION -ge 17 ]]; then
    echo "✓ Java version: $JAVA_VERSION (OK)"
else
    echo "❌ Java 17+ required. Current: $JAVA_VERSION"
    echo "   Install Java 17+ and try again."
    exit 1
fi

# Create local.properties if it doesn't exist
if [ ! -f "local.properties" ]; then
    echo ""
    echo "📝 Creating local.properties..."
    cp local.properties.template local.properties
    sed -i '' "s|YOUR_USERNAME|$USER|g" local.properties
    echo "✓ local.properties created. Edit with your SDK path if needed."
else
    echo "✓ local.properties already exists"
fi

# Check for google-services.json
echo ""
echo "📱 Firebase Setup"
if [ ! -f "app/google-services.json" ]; then
    echo "⚠️  google-services.json not found!"
    echo "   1. Go to Firebase Console: https://console.firebase.google.com"
    echo "   2. Create a new project or select existing one"
    echo "   3. Add Android app with package: com.durani.aipi"
    echo "   4. Download google-services.json"
    echo "   5. Place in: app/google-services.json"
    echo ""
    read -p "Press Enter after placing google-services.json..."
fi

if [ -f "app/google-services.json" ]; then
    echo "✓ google-services.json found"
else
    echo "❌ google-services.json still not found. Continuing anyway..."
fi

# Check for Facebook credentials
echo ""
echo "📘 Facebook App Setup"
echo "   1. Go to developers.facebook.com"
echo "   2. Create a Consumer app"
echo "   3. Add Facebook Login product"
echo "   4. Get your App ID and Client Token"
echo "   5. Update app/src/main/res/values/strings.xml with:"
echo "      - facebook_app_id"
echo "      - facebook_client_token"
echo ""
read -p "Press Enter after updating Facebook credentials..."

# Sync Gradle
echo ""
echo "📦 Syncing Gradle dependencies..."
./gradlew wrapper
echo "✓ Gradle sync complete"

echo ""
echo "================================"
echo "✨ Setup Complete!"
echo "================================"
echo ""
echo "Next steps:"
echo "1. Open project in Android Studio:"
echo "   open -a 'Android Studio' ."
echo "2. Wait for Gradle sync to complete"
echo "3. Run the app: Run → Run 'app'"
echo ""
echo "For detailed setup, see: README.md"
echo "For quick reference, see: QUICKSTART.md"
