# 📦 HomeStock — Smart Household Inventory & Expiry Tracker (v1.0.0)

[![Download APK from Google Drive](https://img.shields.io/badge/Download%20APK-Google%20Drive-34A853.svg?style=for-the-badge&logo=googledrive&logoColor=white)](https://drive.google.com/file/d/1JSY37yrmtBgCu06W2ZHTF8jRqy31_Yri/view?usp=sharing)
<br/>

[![Android CI](https://img.shields.io/badge/Platform-Android-green.svg?logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.2-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4.svg?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Database](https://img.shields.io/badge/Database-Room%20SQLite%20v5-4285F4.svg?logo=sqlite)](https://developer.android.com/training/data-storage/room)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

**HomeStock** is a modern, privacy-first Android application designed to track household groceries, pantry items, non-perishable equipment, storage locations, product expiry dates, shopping lists, and household maintenance tasks in one place.

---

## 📲 Direct Download Link

Download the ready-to-install Android APK directly from Google Drive:

👉 **[Download HomeStock v1.0.0 APK (Google Drive)](https://drive.google.com/file/d/1JSY37yrmtBgCu06W2ZHTF8jRqy31_Yri/view?usp=sharing)**

---

## ✨ Feature Highlights

### 🥦 Perishable & 📦 Non-Perishable Product Management
- **Perishable Tracking**: Food, groceries, dairy, beverages, and medicines with optional expiration dates, shelf life (days), and batch-level **FEFO (First-Expired-First-Out)** stock consumption.
- **Non-Perishable Tracking**: Clothes, shoes, bags, appliances, tools, utensils, books, and household equipment with customizable units and minimum stock thresholds.
- **No Sample/Fake Items**: Clean empty state on fresh install (`"No items in your inventory yet."`). All dashboard numbers reflect live Room database records.
- **Complete Edit & Relocation**: Edit all product details post-creation and relocate items between storage locations (*Kitchen*, *Fridge*, *Freezer*, *Pantry*, *Store Room*, *Bathroom*, *Garage*, *Wardrobe*) without creating duplicates.

### 🛒 Complete Shopping to Inventory Purchase Workflow
- **Pending & Purchased Lists**: Organize items by *All*, *Pending*, and *Purchased*.
- **Confirm Purchase Dialog**: When marking items as purchased, prompt for **Actual Purchased Quantity** (editable), **Storage Location**, **Actual Price ($)**, and **Batch Expiry Date** (Material 3 DatePicker).
- **Atomic Stock Addition**: Confirmed purchases update existing inventory stock (or create new products) inside a single Room database transaction (`db.runInTransaction`).

### 🚨 3-Stage Expiry Alerts & Dual Notification System
- **Milestone Push Alerts**: Local WorkManager background alerts at **5 days**, **2 days**, and **on expiry date (0 days)**.
- **In-App Notification Center**: Dedicated notification screen accessible from the Home dashboard with unread counters, category filters (*All*, *Unread*, *Expiry*, *Low Stock*, *Shopping*, *Tasks*), and quick actions (*Mark Read*, *Delete*, *Clear All*).
- **5 Android Notification Channels**: Independent controls for *Expiry Alerts*, *Low Stock Alerts*, *Shopping Reminders*, *Household Tasks*, and *Custom Reminders* with configurable Quiet Hours (10 PM – 7 AM).

### 📊 Real-Time Dashboard & Expired Items Tracking
- **2×2 Statistics Grid**: *Total Items* (unique product count), *Low Stock*, *Expiring Soon*, and *Expired Items*.
- **Dedicated Expired Items Screen**: View expired stock with days ago calculated (*"Expired 3 days ago"*) and **`[Discard Stock]`** logging in transaction history.

### 🔒 Security, Privacy & Local Data Storage
- **100% Offline & Local-Only**: All household records stored on-device in Room SQLite database. Zero silent server uploads or third-party ad tracking.
- **App Lock**: Secure 4-digit PIN (SHA-256 encrypted) and `androidx.biometric` authentication.
- **Data Deletion**: 2-step explicit **Delete All My Data** wipe.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin 2.2
- **UI Framework**: Jetpack Compose with Material 3 Design & Dark Mode
- **Database**: Room SQLite (v5) with Kotlin Flow & Coroutines
- **Background Jobs**: Android WorkManager & AlarmManager
- **Barcode Scanner**: Google Play Services Code Scanner API (`GmsBarcodeScanning`)
- **Security**: AndroidX Biometric API & SharedPreferences SHA-256 PIN Hashing
- **Architecture**: MVVM (Model-View-ViewModel) with Clean Repository Pattern

---

## 🚀 Building & Running

### Prerequisites
- Android Studio Ladybug (2024.2.1+) or newer
- JDK 17
- Android SDK 34/37 (Min SDK: 24)

### Build Debug APK
```bash
./gradlew assembleDebug
```
The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

### Build Release APK / App Bundle
```bash
./gradlew assembleRelease
```
The release APK will be generated at `app/build/outputs/apk/release/app-release-unsigned.apk`.

---

## 🏪 Publishing to App Stores (Release Guide)

### 1. Google Play Store
1. Generate a signed Release Android App Bundle (`.aab`):
   - In Android Studio: **Build → Generate Signed Bundle / APK → Android App Bundle**.
   - Create a Release Keystore (`.jks`) and store passwords securely.
2. Register a Developer Account on [Google Play Console](https://play.google.com/console).
3. Create a new App Listing for **HomeStock**, upload screenshots, app description, and privacy policy URL.
4. Upload `app-release.aab` to Production or Closed Testing track and submit for review.

### 2. Direct Google Drive Download
Users can download the ready-to-install APK directly:
👉 **[Download HomeStock v1.0.0 APK from Google Drive](https://drive.google.com/file/d/1JSY37yrmtBgCu06W2ZHTF8jRqy31_Yri/view?usp=sharing)**

### 3. F-Droid (Open-Source Android App Store)
1. Fork the repo and submit a Merge Request to [fdroiddata](https://gitlab.com/fdroid/fdroiddata).
2. Ensure no non-free dependencies are included (HomeStock uses 100% local open-source dependencies).

### 4. Amazon Appstore
1. Sign up for an [Amazon Developer Account](https://developer.amazon.com/apps-and-services).
2. Upload `app-release.apk`, feature graphics, and metadata.

---

## 📜 License

```
Copyright 2026 HomeStock Engineering Team

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
