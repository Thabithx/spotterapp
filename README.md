# Spotter 🌍

Spotter is a modern, dark-green themed travel branding application that integrates dynamic maps, weather reports, and interactive place discovery.

This repository is configured to keep all developer-specific API credentials and configuration files completely private and secure. Follow the steps below to set up your own local environment and start contributing!

---

## 🚀 Getting Started

Follow these step-by-step instructions to get the application running on your local machine.

### 📋 Prerequisites
* **Android Studio** (Koala or newer recommended)
* **Android SDK** (API Level 34 or newer)
* **Git** installed on your system

---

## 🛠️ Setup Instructions

### 1. Clone the Repository
Clone the codebase to your local machine:
```bash
git clone https://github.com/Thabithx/spotterapp.git
cd spotterapp
```

---

### 2. Set Up API Keys (`local.properties`)
The app uses Google Maps and OpenWeather APIs. These keys are kept secure and are **never** committed to version control. 

1. In the root directory, make a copy of `local.properties.example` and rename it to `local.properties`:
   ```bash
   cp local.properties.example local.properties
   ```
2. Open your new `local.properties` file and replace the placeholder text with your own personal API keys:
   ```properties
   # Location of the SDK (Android Studio usually sets this automatically)
   sdk.dir=/Users/YOUR_USERNAME/Library/Android/sdk

   # Spotter API Keys
   google_maps_key=YOUR_ACTUAL_GOOGLE_MAPS_API_KEY
   openweather_api_key=YOUR_ACTUAL_OPENWEATHER_API_KEY
   ```

> 💡 **Where to get these keys?**
> * **Google Maps Key:** Get it from the [Google Cloud Console](https://console.cloud.google.com/). Ensure **Maps SDK for Android** is enabled.
> * **OpenWeather Key:** Sign up and get a free key from the [OpenWeatherMap Portal](https://openweathermap.org/api).

---

### 3. Set Up Firebase (`google-services.json`)
To protect database credentials, the Firebase configuration file `google-services.json` is ignored by Git. You must connect the app to your own Firebase project:

1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a new project (e.g., "Spotter Test").
2. Click **Add App** and select **Android**.
3. Use the exact package name of this app: `com.example.spotter`
4. Register the app and download the `google-services.json` file.
5. Move the downloaded `google-services.json` file into the `app/` directory of this project:
   ```bash
   # File path should be:
   spotterapp/app/google-services.json
   ```
6. Set up the **Cloud Firestore** database in your Firebase Console and enable **Anonymous Authentication** (or Email/Password Auth) in the Authentication tab to allow logins.

---

### 4. Build and Run
1. Open **Android Studio**.
2. Select **Open** and choose the `spotterapp` directory.
3. Let Gradle sync completely (this may take a few minutes on the first run).
4. Run the app on an Emulator or a physical device!

---

## 🔒 Security Best Practices for Contributors
* **Never commit real keys:** Do not hardcode API keys in any source code. Always use `local.properties` and read them dynamically via Gradle.
* **Keep config files private:** `local.properties` and `app/google-services.json` are listed in `.gitignore` to prevent leaks. Do not remove them from `.gitignore`.
