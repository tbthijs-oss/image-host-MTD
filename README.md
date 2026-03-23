# SmartReply for WhatsApp — Wear OS Watch App

A smartwatch app for Samsung Galaxy Watch 7 (Wear OS) that lets you reply to WhatsApp messages by tapping AI-generated reply chips. The app learns your writing style from message history and suggests responses that match how you normally write.

## Architecture

```
┌─────────────────────┐         Wearable Data Layer         ┌──────────────────────┐
│    PHONE APP        │ ◄──────────────────────────────────► │    WATCH APP         │
│                     │                                      │                      │
│  NotificationListener│  ──── suggestions (4 chips) ────►   │  Compose UI          │
│  reads WhatsApp msgs │                                     │  shows sender + msg  │
│                     │  ◄──── selected reply ──────────     │  tappable reply chips│
│  Claude API         │                                      │                      │
│  generates replies   │  Reply sent via WhatsApp            │  haptic feedback     │
│  matching your style │  notification RemoteInput           │  on selection        │
│                     │                                      │                      │
│  MessageStore       │                                      │                      │
│  learns your style   │                                     │                      │
└─────────────────────┘                                      └──────────────────────┘
```

## How It Works

1. **WhatsApp notification arrives** on your phone
2. **Phone app intercepts** it via `NotificationListenerService`
3. **Claude Haiku** analyzes the message + your writing style history and generates 4 short reply suggestions
4. **Suggestions are sent** to your Galaxy Watch via Wearable Data Layer
5. **Watch displays** the sender, message preview, and 4 tappable reply chips
6. **You tap a chip** → reply is sent back to the phone → phone uses the notification's `RemoteInput` to send it through WhatsApp
7. **Your reply is stored** in message history so future suggestions better match your style

## Setup

### Prerequisites

- Android phone running Android 11+ (API 30+)
- Samsung Galaxy Watch 7 (or any Wear OS 3+ watch)
- Both devices paired via the Galaxy Wearable / Wear OS app
- A Claude API key from [console.anthropic.com](https://console.anthropic.com)

### Build & Install

1. Clone this repo and open it in Android Studio
2. Add your Claude API key in one of two ways:
   - **At build time**: Add `CLAUDE_API_KEY=sk-ant-...` to your `local.properties`
   - **In the app**: Enter it in the phone app's setup screen after installing

3. Build and install both modules:
   ```bash
   # Install phone companion app
   ./gradlew :phone:installDebug

   # Install watch app
   ./gradlew :wear:installDebug
   ```

4. On your phone, open **SmartReply for WhatsApp** and:
   - Tap **Enable Notification Access** → find SmartReply → toggle it on
   - Enter your Claude API key and tap Save

5. Done! When a WhatsApp message arrives, your watch will show reply suggestions.

### Permissions Required

| Permission | Why |
|---|---|
| Notification Listener | Read incoming WhatsApp messages to generate replies |
| Internet | Call Claude API for smart reply generation |
| Vibrate (watch) | Haptic feedback when tapping a reply chip |

## Project Structure

```
├── shared/          # Shared data models & Wearable constants
│   └── src/main/java/com/smartreply/shared/
│       ├── MessageData.kt         # WhatsAppMessage, SuggestedReplies, ReplyAction
│       └── WearableConstants.kt   # Paths and keys for Data Layer
│
├── phone/           # Android phone companion app
│   └── src/main/java/com/smartreply/phone/
│       ├── SmartReplyApp.kt
│       ├── data/
│       │   ├── ApiKeyStore.kt       # Secure API key storage
│       │   ├── MessageStore.kt      # Message history for style learning
│       │   └── ReplyGenerator.kt    # Claude API integration
│       ├── service/
│       │   ├── WhatsAppNotificationListener.kt  # Captures WhatsApp notifications
│       │   └── PhoneWearableListenerService.kt  # Receives replies from watch
│       └── ui/
│           └── MainActivity.kt      # Setup screen
│
├── wear/            # Wear OS watch app
│   └── src/main/java/com/smartreply/wear/
│       ├── WearApp.kt
│       ├── service/
│       │   └── WatchWearableListenerService.kt  # Receives suggestions from phone
│       └── ui/
│           ├── WearMainActivity.kt        # Entry point
│           ├── SmartReplyWatchScreen.kt   # Compose UI with reply chips
│           └── WatchReplySender.kt        # Sends selected reply to phone
```

## How Style Learning Works

The app keeps a rolling history of the last 100 messages per conversation. When generating reply suggestions, it sends Claude Haiku:

- Your **recent messages** (up to 30) as writing style examples
- The **conversation context** (last 15 messages in the thread)
- The **incoming message** to reply to

Claude is prompted to match your typical capitalization, punctuation, emoji usage, and tone. Over time, as more of your messages are stored, the suggestions become more personalized.

## Customization

- **Reply count**: Change the number of suggestions in `ReplyGenerator.kt` (prompt says "exactly 4")
- **Style history depth**: Adjust `MAX_HISTORY` in `MessageStore.kt` (default: 100 per conversation)
- **Model**: Change `claude-haiku-4-5-20251001` in `ReplyGenerator.kt` to a different Claude model
- **Chip colors**: Modify the WhatsApp green theme in `SmartReplyWatchScreen.kt`

## Limitations

- Only works while the phone's notification listener is active (Android may kill background services)
- Cannot access full WhatsApp chat history — only learns from messages received while the app is running
- Requires an active internet connection on the phone for Claude API calls
- Reply chips are limited to ~60 characters to fit the watch screen
