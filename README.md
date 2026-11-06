# Cellular Intelligence (Network Info)

## Overview
**Cellular Intelligence** (Network Info) is a professional, local-first Android application designed for advanced cellular network monitoring, cell tower identification, radio signal analysis, and GPS-assisted location and distance estimation.

## Key Features
- **Live Cellular Dashboard:** Real-time network operator name, SIM state, MCC, MNC, country ISO, roaming status, and mobile network generation (2G, 3G, 4G LTE, 5G NR).
- **Serving Cell & Radio Information:** Detailed parameters including Cell ID, eNodeB ID, gNodeB ID, TAC/LAC, PCI/PSC, EARFCN/NR-ARFCN, band, frequency, and channel bandwidth.
- **Signal Monitoring & Analytics:** Live tracking and analytics for RSSI, RSRP, RSRQ, SINR/SNR, and Timing Advance (TA), accompanied by historical signal logging stored locally via Room Database.
- **GPS & Tower Proximity Estimation:** Geodesic distance calculations using the Haversine formula between device GPS coordinates and estimated tower positions.
- **Interactive Network Map:** OpenStreetMap (OSMdroid) integration displaying device position, estimated tower marker, connecting lines, and a dedicated "My Location" button.
- **Neighbor Cells Monitoring:** Structured real-time monitoring of neighboring radio transmitters.
- **Developer Profile:** Integrated developer portfolio screen with circular profile picture and secure social media portfolio links.

## Technology Stack
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose & Material 3
- **Architecture:** MVVM (Model-View-ViewModel) with Repository pattern
- **Concurrency:** Kotlin Coroutines & StateFlow
- **Local Storage:** Room Database & DataStore Preferences
- **Location Services:** Fused Location Provider Client & Android LocationManager
- **Mapping:** OSMDroid (OpenStreetMap)

## Android SDK & Compatibility
- **Min SDK:** 24 (Android 7.0 Nougat)
- **Compile SDK:** 37
- **Target SDK:** 37
- **Supported Network Generations:** 2G GSM, 3G WCDMA, 4G LTE, 5G NR

## Installation & Build Instructions
1. Clone or download the repository.
2. Open the project in Android Studio (Jellyfish or newer).
3. Ensure Android SDK 37 is installed.
4. Run `./gradlew assembleDebug` for debug builds or `./gradlew assembleRelease` for signed production release builds.

## Local Production Signing Instructions
1. Place your production keystore file (`keystore.jks`) in the project root directory.
2. Create a `key.properties` file in the root directory with the following structure:
   ```properties
   storePassword=YourKeystorePassword
   keyPassword=YourKeyPassword
   keyAlias=network-info-release
   storeFile=keystore.jks
   ```
3. Run `./gradlew assembleRelease` to generate a signed production APK located at `app/build/outputs/apk/release/app-release.apk`.

## License
Local-first professional utility application. All rights reserved.
