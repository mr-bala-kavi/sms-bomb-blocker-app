# SMS Bomb Blocker

A lightweight, privacy-focused Android application that automatically blocks SMS messages from unknown senders (numbers not saved in contacts).

## 🛡️ Features

- **Block Unknown Senders**: Automatically blocks SMS from numbers not in your contacts
- **100% Offline**: No internet permission - all processing is local
- **Privacy First**: Never stores message content, only sender number + timestamp for logs
- **Whitelist Support**: Manually allow specific numbers that aren't in contacts
- **Easy Toggle**: Enable/disable blocking with one tap
- **Blocked Log**: View blocked message history

## 📋 Requirements

- Android 8.0 (API 26) or higher
- Must be set as default SMS app for blocking to work

## 🔐 Permissions

| Permission | Purpose |
|------------|---------|
| `RECEIVE_SMS` | Intercept incoming SMS messages |
| `READ_SMS` | Required for default SMS app status |
| `SEND_SMS` | Required for default SMS app status |
| `READ_CONTACTS` | Check if sender is in contacts |

**Note**: No `INTERNET` permission - the app works completely offline.

---

## 🛡️ How SMS Blocking Works

### The Core Prevention Mechanism

**1. BroadcastReceiver with Highest Priority**
```kotlin
// In AndroidManifest.xml
<receiver android:name=".receiver.SmsReceiver">
    <intent-filter android:priority="999">  <!-- Highest priority! -->
        <action android:name="android.provider.Telephony.SMS_RECEIVED"/>
    </intent-filter>
</receiver>
```
This ensures our app receives SMS **before** any other app.

**2. Block Unknown Senders Logic** (SmsReceiver.kt)
```kotlin
// Check if sender is in contacts
if (!ContactsHelper.isNumberInContacts(context, senderNumber)) {
    // Not in contacts - BLOCK IT!
    abortBroadcast()  // Prevents SMS from reaching inbox
    repository.logBlockedMessage(senderNumber)  // Log for history
}
```

**3. Contact Lookup** (ContactsHelper.kt)
```kotlin
// Query Android's contact database
val cursor = context.contentResolver.query(
    ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
    null,
    normalizedNumber,  // The sender's phone number
    null, null
)
return cursor?.count > 0  // True if found in contacts
```

### Key Prevention Techniques

| Technique | Purpose |
|-----------|---------|
| **Priority 999** | Intercept SMS before other apps |
| **`abortBroadcast()`** | Stop SMS from reaching inbox |
| **Contact Check** | Only allow known senders |
| **Whitelist** | Allow specific numbers not in contacts |
| **Default SMS App** | Required by Android for full control |

### SMS Blocking Flow

```
Incoming SMS
    ↓
SmsReceiver (BroadcastReceiver, priority 999)
    ↓
Check: Is blocking enabled?
    ↓ YES
Normalize phone number
    ↓
Check: Is number in contacts?
    ↓ NO
Check: Is number in whitelist?
    ↓ NO
BLOCK: abortBroadcast() + log to database
```

---

## 🏗️ Architecture

- **Language**: Kotlin
- **Architecture**: MVVM
- **UI**: Jetpack Compose with Material 3
- **Database**: Room (local storage only)
- **Preferences**: DataStore

## 📁 Project Structure

```
app/src/main/java/com/smsblocker/
├── SmsBombBlockerApp.kt        # Application class
├── MainActivity.kt              # Main entry point
├── data/
│   ├── database/               # Room database
│   │   ├── AppDatabase.kt
│   │   ├── BlockedMessage.kt   # Entity (sender + timestamp only)
│   │   ├── BlockedMessageDao.kt
│   │   ├── WhitelistNumber.kt
│   │   └── WhitelistDao.kt
│   ├── preferences/
│   │   └── PreferencesManager.kt
│   └── repository/
│       └── BlockerRepository.kt
├── receiver/
│   ├── SmsReceiver.kt          # Core SMS blocking logic
│   └── MmsReceiver.kt
├── service/
│   └── HeadlessSmsSendService.kt
├── ui/
│   ├── compose/
│   │   ├── MainScreen.kt
│   │   ├── WhitelistScreen.kt
│   │   ├── BlockedLogScreen.kt
│   │   └── theme/
│   └── ComposeSmsActivity.kt
├── util/
│   ├── ContactsHelper.kt       # Contact lookup
│   └── PhoneNumberUtils.kt     # Number normalization
└── viewmodel/
    └── MainViewModel.kt
```

## 🔧 Build Instructions

1. **Open in Android Studio**
   ```
   Open the project folder in Android Studio Arctic Fox or later
   ```

2. **Sync Gradle**
   ```
   File → Sync Project with Gradle Files
   ```

3. **Build Debug APK**
   ```bash
   ./gradlew assembleDebug
   ```
   APK will be in: `app/build/outputs/apk/debug/app-debug.apk`

4. **Build Release APK**
   ```bash
   ./gradlew assembleRelease
   ```

## 📱 Installation & Setup

1. Install the APK on your Android device
2. Grant the requested permissions (SMS, Contacts)
3. **Important**: Set the app as your default SMS app when prompted
4. Enable blocking using the toggle on the main screen

### Why Default SMS App?

Android requires apps to be the default SMS handler to intercept and block messages. This is a security feature. The app will prompt you to set it as default on first launch.

## 🔒 Privacy & Security

- ✅ No internet permission
- ✅ No analytics or tracking
- ✅ No cloud sync
- ✅ Message content is NEVER stored
- ✅ Only sender number and timestamp are logged
- ✅ All data stays on device

## 📄 License

This project is provided as-is for educational and personal use.

## 🤝 Contributing

Feel free to fork and improve the project. Key areas for enhancement:
- MMS blocking (currently allows all MMS)
- Regex-based number patterns
- Time-based blocking rules
- Export/import whitelist
