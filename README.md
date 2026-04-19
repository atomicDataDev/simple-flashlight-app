# 📱 Simple Flashlight Widget App

A lightweight Android flashlight application with home screen widget support, designed with simplicity and accessibility in mind.

## 🎯 Purpose

This app was created for my grandmother to provide an easy way to control the phone's flashlight directly from the home screen without needing to open an app. Perfect for users who need quick, hassle-free access to their phone's flashlight.

## ✨ Features

- **Home Screen Widget**: Toggle flashlight on/off directly from your home screen
- **Simple UI**: Large, easy-to-read buttons and status text (perfect for elderly users)
- **Visual Feedback**: Clear color-coded indicators (green for ON, red for OFF)
- **Haptic Feedback**: Gentle vibration on button press
- **Synchronized State**: Widget and app always show the same state
- **Minimal Permissions**: Only requires camera access

## 📋 Requirements

- Android 6.0 (API 23) or higher
- Device with camera flash/torch capability
- Camera permission

## 🚀 Installation

1. Clone this repository:
```bash
git clone https://github.com/atomicDataDev/flashlight-app.git
```

2. Open the project in **Android Studio**

3. Build and run on your device or emulator

You can also download the latest APK from the [Releases](https://github.com/atomicDataDev/flashlight-app/releases) section.


---

## Permissions

- **CAMERA** – Required to control the flashlight (used via `setTorchMode`, not full camera access)

---

## 📲 How to Use

### In-App Control
1. Open the app
2. Grant camera permission when prompted
3. Tap the large flashlight button to toggle on/off
4. Status text shows current state (ВКЛ/ВЫКЛ)

### Widget Control
1. Long-press on your home screen
2. Select "Widgets"
3. Find "Flashlight Widget"
4. Drag to your home screen
5. Tap the widget to toggle flashlight on/off

## 🏗️ Project Structure

```
com.example.newflashlight/
├── MainActivity.kt          # Main app activity with flashlight control
├── FlashlightWidget.kt      # Widget provider for home screen
└── res/
    ├── layout/
    │   ├── activity_main.xml       # Main app UI
    │   └── widget_flashlight.xml   # Widget layout
    └── drawable/
        ├── btn_on.xml              # ON state button
        ├── btn_off.xml             # OFF state button
        ├── widget_bg_on.xml        # Widget background ON
        └── widget_bg_off.xml       # Widget background OFF
```

## 🔧 Technical Details

- **Language**: Kotlin
- **Min SDK**: 23 (Android 6.0)
- **Target SDK**: Latest
- **Permissions**: CAMERA, VIBRATE
- **Camera API**: Camera2 API for torch control
- **State Management**: SharedPreferences for persistent state

## 🎨 Key Components

### MainActivity
- Manages flashlight toggle functionality
- Handles camera permissions
- Provides haptic feedback
- Syncs with widget state
- Visual status updates

### FlashlightWidget
- AppWidgetProvider implementation
- Handles widget clicks
- Updates widget UI based on flashlight state
- Broadcasts state changes to all widget instances

## 🔄 State Synchronization

The app uses SharedPreferences to maintain flashlight state:
- Changes in the app automatically update all widgets
- Changes from widgets automatically update the app UI
- State persists across app restarts

## 🤝 Contributing

Contributions are welcome! Feel free to:
- Report bugs
- Suggest new features
- Submit pull requests

## 📝 License

This project is open source and available under the [MIT License](LICENSE).


## 📧 Contact

If you have any questions or suggestions, please open an issue on GitHub.

---

**Note**: This app is designed to be simple and straightforward. The flashlight will remain on even if you close the app, allowing for hands-free use. Simply tap the widget or open the app to turn it off.