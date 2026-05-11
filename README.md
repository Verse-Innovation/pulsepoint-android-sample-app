# PulsePoint Android

The **PulsePoint Android SDK** provides analytics tracking, push notifications, and user engagement tools for Android applications.

## Overview

The **PulsePoint SDK** enables real-time analytics and push notification support for Android applications.  
It captures a wide range of events automatically, provides tools for logging custom events, and integrates seamlessly with Firebase Cloud Messaging (FCM).

## Features

### Analytics

Automatically tracked events:
- App Install
- App Uninstall
- App Open / Launch
- Notification Delivered
- Notification Opened
- Session Duration (time spent)
- App Upgrade

Additionally, the SDK supports:
- **Page View** events
- **Card View** events
- **Custom** application events with key-value parameters

### Push Notifications

- Firebase Cloud Messaging (FCM) integration
- Deep linking support on notification click
- Multi-language localization for notifications

## Getting Started - Setup Instructions

### 1. Firebase Project Setup

This sample app requires Firebase Cloud Messaging (FCM) for push notifications. Follow these steps to set up Firebase:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **"Create a project"** or select an existing project
3. Once your project is created, click **"Add app"** → Select **Android**
4. Register your app with package name: `pulsepoint.sdk.sample`
5. Download the `google-services.json` file from the Firebase console
6. Replace the placeholder values in the existing `google-services.json` file in your project (at `app/google-services.json`)

### 2. Configure Local Properties

The `local.properties` file stores your local development settings. This file should **NOT be committed** to version control (it's already in `.gitignore`).

Create or update your `local.properties` file in the project root with:

```properties
# Android SDK path (required for building)
sdk.dir=/path/to/your/Android/SDK

# PulsePoint API Key (required to run the sample)
# Get this from your PulsePoint account/dashboard
pulsepoint.apiKey=your-pulsepoint-api-key-here
```

**To find your Android SDK path:**
- On macOS: `~/Library/Android/sdk`
- On Linux: `~/Android/sdk`
- On Windows: `%USERPROFILE%\AppData\Local\Android\sdk`

**To get your PulsePoint API Key:**
- Contact your PulsePoint account manager or check your PulsePoint dashboard
- The API key is required to initialize the SDK

### 3. Google Services Configuration

The `google-services.json` file contains your Firebase project configuration. Before running the sample:

1. Download your Firebase `google-services.json` from the [Firebase Console](https://console.firebase.google.com/)
2. Replace the placeholder values in `app/google-services.json` with your actual Firebase credentials:
   - `YOUR_PROJECT_NUMBER` → Your Firebase project number
   - `YOUR_PROJECT_ID` → Your Firebase project ID
   - `YOUR_STORAGE_BUCKET` → Your Firebase storage bucket
   - `YOUR_MOBILESDK_APP_ID` → Your mobile SDK app ID
   - `YOUR_API_KEY` → Your Firebase API key

> **Security Note:** Never commit actual Firebase credentials to version control. The `google-services.json` file should contain template values with clear placeholders for developers to fill in with their own credentials.

## Integration Guide

### Installation

Add the Maven repository (if not already present):

```groovy
buildscript {
    repositories {
        mavenCentral()
    }
}
```

Add the SDK dependency in your app module’s `build.gradle`:

```groovy
dependencies {
    implementation 'com.pulsepoint:pulsepoint-sdk:0.0.1'
}
```

### ProGuard / R8 Configuration

The SDK supports minification and obfuscation. Application does not need to add any specific rules for the SDK.

### Required Permissions

Add the required permissions to your `AndroidManifest.xml`:

```xml
<!-- Required for network access -->
<uses-permission android:name="android.permission.INTERNET" /> 
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- Required for push notifications on Android 13+ -->
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- Optional: Include if your use cases require location access -->
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" /> 
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

### Accessing the SDK Instance

The SDK instance follows a **singleton pattern**.  
You can access it using:

**Kotlin**
```kotlin
val pulsePoint = PulsePointFactory.getPulsePointInstance()
```

**Java**
```java
PulsePoint pulsePoint = PulsePointFactory.getPulsePointInstance();
```

### SDK Initialization

Initialize the SDK in your `Application` class.  
Once initialized, it automatically tracks all default events.

**Kotlin**
```kotlin
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PulsePointFactory.getPulsePointInstance().initialize(
            applicationContext = this,
            apiKey = "your-api-key-here",
            notificationEnabled = true, //pass your current notification state here
            notificationLanguage = Langs.ENGLISH,
            loggingEnabled = BuildConfig.DEBUG
        )
    }
}
```

**Java**
```java
class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        PulsePointFactory.getPulsePointInstance().initialize(
            this,
            "your-api-key-here",
            true, //pass your current notification state here
            Langs.ENGLISH, // Set notification language
            BuildConfig.DEBUG // Enable logging in debug builds
        );
    }
}
```

## Push Notification Setup

### Firebase Cloud Messaging (FCM) Setup

Follow the [official Firebase documentation](https://firebase.google.com/docs/cloud-messaging/get-started?platform=android) to integrate FCM and obtain the `google-services.json` file.  
Place this file in your app module directory.

### Runtime Permission Handling

On Android 13 and above, request the `POST_NOTIFICATIONS` permission at runtime:

**Kotlin**
```kotlin
class MyActivity: AppCompatActivity() {
    companion object {
        private const val REQUEST_CODE_POST_NOTIFICATIONS = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_CODE_POST_NOTIFICATIONS
            )
        } else {
            PulsePointFactory.getPulsePointInstance().setNotificationState(true)
        }
    }
    
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_POST_NOTIFICATIONS) {
            val notificationEnabled = (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            PulsePointFactory.getPulsePointInstance().setNotificationState(true)
        }
    }
}
```


**Java**
```java
class MyActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_POST_NOTIFICATIONS = 1001;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                REQUEST_CODE_POST_NOTIFICATIONS
            );
        } else {
            PulsePointFactory.getPulsePointInstance().setNotificationState(true);
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_POST_NOTIFICATIONS) {
            boolean notificationEnabled = (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED);
            PulsePointFactory.getPulsePointInstance().setNotificationState(true);
        }
    }
}
```

### Firebase Service Declaration

The SDK includes a built-in `FirebaseMessagingService` implementation to handle incoming messages and display notifications.  
Add this service to your manifest:

```xml
<service
    android:name="pulsepoint.sdk.core.api.PulsePointFirebaseMessagingService"
    android:exported="true">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>
```

### Customizing Notification Handling

If your app already uses a custom `FirebaseMessagingService`, call the SDK’s methods from your existing implementation.

**Kotlin**
```kotlin
class MyFirebaseMessagingService : FirebaseMessagingService() {
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        if (PulsePointFactory.getPulsePointInstance().isPulsePointNotification(remoteMessage)) {
            PulsePointFactory.getPulsePointInstance().onNotificationReceived(
                remoteMessage,
                (Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
        } else {
            // Handle other notifications
        }
    }

    override fun onNewToken(token: String) {
        PulsePointFactory.getPulsePointInstance().registerNotificationToken(token = token)
    }
}
```

**Java**
```java
class MyFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        if (PulsePointFactory.getPulsePointInstance().isPulsePointNotification(remoteMessage)) {
            PulsePointFactory.getPulsePointInstance().onNotificationReceived(
                remoteMessage,
                (Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
            );
        } else {
            // Handle other notifications
        }
    }
    @Override
    public void onNewToken(String token) {
        PulsePointFactory.getPulsePointInstance().registerNotificationToken(token);
    }    
}
```

If you prefer to **relaunch a running activity** for notification clicks (instead of launching a new one):

**Kotlin**
```kotlin
class DeeplinkActivity: AppCompatActivity() {
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        PulsePointFactory.getPulsePointInstance().onNewIntentReceived(intent)
    }
}
```
**Java**
```java
class DeeplinkActivity extends AppCompatActivity {
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        PulsePointFactory.getPulsePointInstance().onNewIntentReceived(intent);
    }
}
```

### Changing Notification Language
The SDK supports updating the notification language at runtime. The language can be changed using:

**Kotlin**
```kotlin
PulsePointFactory.getPulsePointInstance().setNotificationLanguage(Langs.HINDI)
```

**Java**
```java
PulsePointFactory.getPulsePointInstance().setNotificationLanguage(Langs.HINDI);
```

### Customizing Notification small icon
The SDK allows you to configure different icons for devices running Android 12 (API level 31) and above, as well as for earlier OS versions. This flexibility ensures optimal display. Monochrome icons are best suited for Android 12 and later, while traditional icons remain appropriate for older versions. Additionally, you can define an accent color to be applied to the icon on Android 12 and above. Refer [Notification anatomy](https://developer.android.com/develop/ui/views/notifications#Templates) for more details. To set up these configurations, add the following code snippet in your application tag in the manifest file and replace the placeholder values with the string names of your desired icons and color resources:
```xml
<application>
    <meta-data
        android:name="NOTIFICATION_ICON_OS_12_AND_ABOVE"
        android:value="ic_launcher_monochrome" /> <!-- change with your own image -->

    <meta-data
        android:name="NOTIFICATION_ICON_OS_LESS_THAN_12"
        android:value="ic_launcher_colorful" /> <!-- change with your own image -->

    <meta-data
        android:name="NOTIFICATION_ICON_ACCENT_COLOR"
        android:value="teal_700"/> <!--change with your own accent color -->
</application>
```

## Event Logging

### Page View Events

**Kotlin**
```kotlin
val params = ViewEventParams.Builder()
    .genre("news")
    .servingTime(System.currentTimeMillis().toString())
    .timespent(5000L)
    .referrer("notification")
    .formatType("news_list")
    .hashTags("TRENDING")
    .uiType("uitype_list_1")
    .itemId("page_1234")
    .putAdditionalParams(mapOf(
        "custom_param1" to "value1", 
        "custom_param2" to "value2"
    ))
    .build()
    
PulsePointFactory.getPulsePointInstance().logPageViewEvent(params)
```

**Java**
```java
Map<String, Object> additionalParams = new HashMap<>();
additionalParams.put("custom_param1", "value1");
additionalParams.put("custom_param2", "value2");

ViewEventParams params = new ViewEventParams.Builder()
        .genre("news")
        .servingTime(String.valueOf(System.currentTimeMillis()))
        .timespent(5000L)
        .referrer("notification")
        .formatType("news_list")
        .hashTags("TRENDING")
        .uiType("uitype_list_1")
        .itemId("page_1234")
        .putAdditionalParams(additionalParams)
        .build();
    
PulsePointFactory.getPulsePointInstance().logPageViewEvent(params);
```

### Card View Events

**Kotlin**
```kotlin
ViewEventParams.Builder()
    .itemId("av124iop")
    .genre("sports")
    .formatType("demo_format")
    .uiType("uitype_small_card")
    .cardPosition(2)
    .build().apply{
        PulsePointFactory.getPulsePointInstance().logCardViewEvent(this)
    }
```

**Java**
```java
ViewEventParams builder = new ViewEventParams.Builder()
        .itemId("av124iop")
        .genre("demo_genre")
        .formatType("demo_format")
        .uiType("uitype_small_card")
        .cardPosition(2)
        .build();
PulsePointFactory.getPulsePointInstance().logCardViewEvent(builder);
```

### Custom Events

**Kotlin**
```kotlin
mapOf("name" to "John Doe",
    "gender" to "M",
    "age" to 22
).apply {
    PulsePointFactory.getPulsePointInstance().logEvent("profile_update", this)
}
```

**Java**
```java
Map<String, Object> params = new HashMap<>();
params.put("name", "John Doe");
params.put("gender", "M");
params.put("age", 22);

PulsePointFactory.getPulsePointInstance().logEvent("profile_update", params);
```

## Running the Sample App

Before building and running the sample app, ensure you have completed the following setup steps:

### Prerequisites

1. ✅ **Firebase Setup** - Completed Firebase project configuration (see [Firebase Project Setup](#1-firebase-project-setup))
2. ✅ **PulsePoint API Key** - Added `pulsepoint.apiKey` to `local.properties` (see [Configure Local Properties](#2-configure-local-properties))
3. ✅ **Google Services Configuration** - Updated `app/google-services.json` with your Firebase credentials (see [Google Services Configuration](#3-google-services-configuration))
4. ✅ **Android SDK** - Added `sdk.dir` to `local.properties`

### Build and Run

1. Open the project in Android Studio
2. Sync Gradle files: **File** → **Sync Now**
3. Connect an Android device or start an emulator
4. Click **Run** (▶️) to build and run the sample app

### Verify Setup

Once the app starts:
- ✅ You should see the PulsePoint sample app UI with Home, Events, and Logs tabs
- ✅ Check **Logcat** (with filter `PulsePoint`) to verify SDK initialization logs
- ✅ Navigate to the **Logs** tab to see tracked analytics events

### Troubleshooting

| Issue | Solution |
|-------|----------|
| Build fails with "google-services.json not found" | Ensure you've added `app/google-services.json` with valid Firebase config |
| "PulsePoint SDK: Invalid API Key" in logs | Verify `pulsepoint.apiKey` is correctly set in `local.properties` |
| No events appearing in Logs tab | Enable logging with `loggingEnabled = true` during SDK initialization |
| Gradle sync fails | Ensure `local.properties` contains valid `sdk.dir` path |

## Debugging

Enable SDK logs for debugging by setting `loggingEnabled = true` during initialization.  
Logs will appear in **Logcat** and can be filtered using the SDK's log tag.

> **Tip:** For production builds, disable logging to reduce overhead and protect sensitive data.
