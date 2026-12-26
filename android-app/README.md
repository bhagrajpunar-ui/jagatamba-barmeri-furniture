# Jagatamba Barmeri Furniture — Native Android app

Kotlin + Jetpack Compose starter using Firebase Authentication and Cloud Firestore.

## Firebase setup required before running

1. Open Firebase Console and create/select the store's Firebase project.
2. Add an Android app with package name `com.bhagraj.jagatambafurniture`.
3. Download `google-services.json` and place it at `android-app/app/google-services.json`.
4. Enable **Authentication → Email/Password** for the current starter login screen.
5. Create a Cloud Firestore database.
6. In Firestore, create collection `admins` and a document whose ID is the owner's Firebase Authentication UID. This document grants access to the Admin tab.
7. Add product documents to the `products` collection, or use the Admin screen after signing in as an approved admin.

Do not commit service-account private keys or share passwords. The Android `google-services.json` is Firebase client configuration, not an admin credential, but keep Firestore Security Rules restrictive.

## Suggested Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function isAdmin() {
      return request.auth != null &&
        exists(/databases/$(database)/documents/admins/$(request.auth.uid));
    }
    match /admins/{uid} {
      allow read: if request.auth != null && request.auth.uid == uid;
      allow write: if false;
    }
    match /products/{productId} {
      allow read: if true;
      allow create, update, delete: if isAdmin();
    }
  }
}
```

Create the admin UID document using the Firebase Console while signed in as the intended owner. Do not allow the app to create its own admin document.

## Build

Open the `android-app` folder in Android Studio with JDK 17 and Gradle 8.9, sync, then build the debug APK:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

The repository workflow also builds an APK after Firebase configuration is added.

## Included in this starter

- Native Compose home screen and bottom navigation
- Firebase email/password sign-up and sign-in
- Firestore product catalogue
- Admin-only product creation form (admin UID allowlist)
- WhatsApp product enquiry, tap-to-call and store location
- Forest-green, ivory and champagne-gold brand palette

## Still to complete before release

- Add Firebase project configuration and test real sign-in/Firestore access.
- Decide whether the customer login should use phone OTP or Google Sign-In instead of the current email/password starter.
- Add product image upload/storage, product edit/delete UI, customer profile and full QA.
- Add app icon, release signing, privacy policy and Play Store listing.
