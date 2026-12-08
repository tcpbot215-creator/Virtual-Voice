IS VIRTUAL VOICE v1.0 — COMPLETE ANDROID PROJECT

Package: com.isvirtualvoice.app
Language: Java
Minimum Android: 6.0 (API 23)
Target SDK: 35
Build: Android Gradle Plugin 8.6.1, Gradle 8.7, Java 17

ফিচার:
- Dark/Purple Home UI
- Audio file import (audio/*)
- Audio play/pause/stop
- Shizuku service ping status

সীমাবদ্ধতা:
- অন্য অ্যাপ বা Free Fire-এ virtual microphone হিসেবে audio পাঠায় না
- system-wide mic injection বা live voice changer নেই
- Shizuku নিজে microphone input replace করে না

GitHub দিয়ে মোবাইল থেকে APK বানানো:
1. এই ZIP extract করুন।
2. GitHub-এ নতুন repository তৈরি করুন।
3. ZIP-এর ভেতরের সব ফাইল ও ফোল্ডার একসাথে repository-র root-এ upload করুন।
   app এবং .github ফোল্ডারের structure পরিবর্তন করবেন না।
4. Commit changes করুন।
5. Repository-র Actions tab খুলুন।
6. Build Android APK workflow নির্বাচন করে Run workflow চাপুন।
7. Build সফল হলে workflow run-এর নিচে Artifacts থেকে
   IS-Virtual-Voice-debug-apk ডাউনলোড করুন।
8. ZIP extract করে app-debug.apk ইনস্টল করুন।

Local build: Android Studio + JDK 17 দিয়ে project খুলে Gradle 8.7 sync/build করুন।
এটি source project; আগে থেকে তৈরি APK এতে নেই।
