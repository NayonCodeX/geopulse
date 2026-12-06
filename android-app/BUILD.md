# GeoPulse Android অ্যাপ — APK বানানোর ধাপ

## APK বানানোর আগে (জরুরি)

1. **Firebase কনফিগ বসাও:** `www/firebase-config.json` খুলে `databaseURL` (আর চাইলে `apiKey`, `projectId`) বসাও।
   ধাপ: উপরের `../README.md`-তে **"Firebase সেটআপ (৫ মিনিট)"** দেখো। URL ছাড়া অ্যাপ লোকেশন পাঠাতে পারবে না।
2. **ড্যাশবোর্ডেও একই URL বসাও:** ড্যাশবোর্ডের ⚙️ সেটিংস থেকে, অথবা `../index.html`-এর `FIREBASE_CONFIG`-এ।

## পদ্ধতি ১ — Android Studio (সবচেয়ে সহজ, সুপারিশ করা)

1. Android Studio খোলো (https://developer.android.com/studio থেকে ডাউনলোড করো)।
2. **Open** → এই প্রজেক্টের `android/` ফোল্ডারটা খোলো।
3. প্রথমবার Gradle sync হবে — ইন্টারনেট লাগবে (Android Gradle Plugin + লাইব্রেরি ডাউনলোড হবে)।
4. ফোন USB দিয়ে কানেক্ট করো (Developer options → USB debugging অন) অথবা এমুলেটর চালাও।
5. **Run ▶️** চাপো — অ্যাপ ফোনে ইনস্টল হবে।
6. APK ফাইল পেতে: **Build → Build App Bundle(s) / APK(s) → Build APK(s)** → `android/app/build/outputs/apk/debug/app-debug.apk` পাবে।

## পদ্ধতি ২ — কমান্ড লাইন (নিজের কম্পিউটারে)

```bash
cd android-app
npm install
npx cap sync android
cd android
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

> Windows-এ `./gradlew` এর বদলে `gradlew.bat assembleDebug` লিখো।

## Release APK (Play Store / শেয়ার করার জন্য)

1. Android Studio-তে **Build → Generate Signed App Bundle / APK** → APK → নতুন keystore বানাও (নিজের পছন্দের শক্ত পাসওয়ার্ড দাও)।
2. **keystore ফাইল আর পাসওয়ার্ড কাউকে দিও না, GitHub-এ পুশ কোরো না** — হারালে আর ওই key দিয়ে আপডেট দেওয়া যাবে না।
3. Release build: `app/build.gradle`-এর `release` ব্লকেই আছে (minify বন্ধ)।

## এই VM-এ বিল্ডের চেষ্টা (২০২৬-১২-০৭)

এই VM-এ `gradle assembleDebug` **দুইবার চেষ্টা করা হয়েছিল, দুইবারই ব্যর্থ**:

1. সাধারণভাবে: `FAILURE: A new daemon was started but could not be connected to` — Gradle ডেমন 127.0.0.1-তে শুনছিল, কিন্তু ক্লায়েন্ট তার সাথে TCP সংযোগ করতে পারেনি।
2. `--no-daemon` দিয়ে: `FAILURE: The first result from the daemon was empty. The daemon process may have died`।

কারণ: এই VM-এ Java প্রসেসের loopback (127.0.0.1) TCP সংযোগ বাধা পায় — NexaAuth-এর সময় Java-র HTTPS-ও একইভাবে প্রক্সি দিয়ে যেত না। এটা কোডের সমস্যা না, পরিবেশের সীমাবদ্ধতা — AGP ডাউনলোডের ধাপ পর্যন্ত পৌঁছানোই যায়নি। তাই এখানে APK বানানো যায়নি — **নিজের কম্পিউটারে Android Studio দিয়ে বানাও (পদ্ধতি ১)**।

## অফলাইন — ইন্টারনেট ছাড়াও GPS জমা থাকে

- নেট না থাকলে প্রতি GPS পয়েন্ট ফোনে **লোকাল কিউ ফাইলে** জমা হয় (`location-queue.jsonl`) — একটা পয়েন্টও হারায় না।
- নেট ফিরলেই অ্যাপ নিজে জমা পয়েন্টগুলো ক্রমানুসারে Firebase-এ পাঠিয়ে দেয়; Firebase নিলে (HTTP 2xx) তবেই কিউ থেকে মুছে।
- অ্যাপের হোম স্ক্রিনে **"অফলাইনে জমা: N পয়েন্ট"** দেখাবে — N>0 মানেই নেট নেই বা সিঙ্ক বাকি।
- কিউর লজিক শুধু Java-তে (`LocationQueue.java`, কোনো Android API নেই) — তাই সরাসরি টেস্ট করা যায়, দেখো `tests/QueueTest.java`।

## হোম জোন (Geofence) + গতি

- অ্যাপে **"এখনকার জায়গা = বাসা"** চাপলে বাসার জায়গা + radius সেভ হয়। এরপর ফোন নিজে প্রতি GPS ফিক্সে জোন চেক করে — বাসায় ঢুকলে/বেরোলে `geofence-events` পাথে খবর পাঠায় (ড্যাশবোর্ডও দিনের পয়েন্ট থেকে একই ঘটনা হিসাব করে দেখায়)।
- GPS-এর গতিবেগ (কিমি/ঘণ্টা) পয়েন্টের `speed` ফিল্ডে যায় — ড্যাশবোর্ডে বর্তমান + সর্বোচ্চ গতি দেখায়।

## টেস্ট (কোড বদলালে চালাও)

```bash
# Payload ফরম্যাট + geofence ইভেন্ট (Node — দ্রুত):
node tests/payload-test.js
# অফলাইন কিউ (JDK 17 — লোকাল HTTP সার্ভারের বিপরীতে আসল ফ্লাশ টেস্ট):
javac -encoding UTF-8 -d /tmp/queue-test-classes \
  android/app/src/main/java/com/nayoncodex/geopulse/LocationQueue.java \
  tests/QueueTest.java
timeout 60 java -cp /tmp/queue-test-classes com.nayoncodex.geopulse.QueueTest
```
> QueueTest-এ সার্ভার ডাউন (500) থাকলে ফ্লাশ কিছু পাঠায় না আর কিউ সব ধরে রাখে; সার্ভার উঠলে (200) ৩টা পয়েন্ট ক্রমানুসারে যায় আর কিউ খালি হয়।

## ফোনে প্রথম চালু

1. অ্যাপ খোলো → লোকেশন পারমিশন দাও (**"সবসময় অনুমতি দাও" / Allow all the time** বেছে নাও — নাহলে অ্যাপ বন্ধ থাকলে লোকেশন আসবে না)।
2. নোটিফিকেশন পারমিশন দাও (Android 13+)।
3. **"ট্র্যাকিং চালু করো"** চাপো → নোটিফিকেশনে "লোকেশন শেয়ার চালু আছে" দেখাবে।
4. ড্যাশবোর্ড খোলো (https://geopulse-nayoncodex.vercel.app/) → লাইভ মোডে ফোনের জায়গা দেখাবে।
5. ব্যাটারি অপটিমাইজেশন: ফোনের Settings → Apps → GeoPulse → Battery → **Unrestricted** করে দিলে ব্যাকগ্রাউন্ডে আরও নির্ভরযোগ্যভাবে চলবে।

## কী পাঠায় (আর কী পাঠায় না)

- পাঠায়: GPS লোকেশন (lat/lng), নির্ভুলতা, ব্যাটারি %, সময় — Firebase-এ।
- পাঠায় না: SMS, কল লগ, ছবি, কন্ট্যাক্ট, অন্য কোনো ডেটা।
- ট্র্যাকিং চালু থাকলে সবসময় নোটিফিকেশন দেখায় — লুকানো ট্র্যাকিং না।
