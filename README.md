<div align="center">

# 📍 GeoPulse

### নিজের ফোন কোথায় গেল, কতদূর ঘুরলো, কোথায় কতক্ষণ থামলো — লাইভ ম্যাপে দেখো।

[![Live Site](https://img.shields.io/badge/🌐_Live_Site-geopulse--nayoncodex.vercel.app-00e68a?style=for-the-badge)](https://geopulse-nayoncodex.vercel.app/)
[![GitHub](https://img.shields.io/badge/GitHub-NayonCodeX-181717?style=for-the-badge&logo=github)](https://github.com/NayonCodeX/geopulse)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](https://opensource.org/licenses/MIT)
[![PWA](https://img.shields.io/badge/PWA-Installable-00c8ff?style=for-the-badge)](https://geopulse-nayoncodex.vercel.app/)
[![Android APK](https://img.shields.io/badge/Android_APK-GitHub_Actions-3DDC84?style=for-the-badge&logo=android)](https://github.com/NayonCodeX/geopulse/actions)

**[🌐 লাইভ ড্যাশবোর্ড খুলো](https://geopulse-nayoncodex.vercel.app/)** &nbsp;·&nbsp; **[⬇️ Download (ZIP)](https://github.com/NayonCodeX/geopulse/archive/refs/heads/main.zip)**

</div>

---

## 📥 Download

**পুরো প্রজেক্ট ZIP হিসেবে নামাও:**
[⬇️ Download GeoPulse (ZIP)](https://github.com/NayonCodeX/geopulse/archive/refs/heads/main.zip)

**📱 ফোনে ইনস্টল — দুইভাবে:**
1. **ড্যাশবোর্ড (PWA):** সাইট খুলে Chrome মেনু → **Add to Home screen** — অফলাইনেও শেষ জানা লোকেশন দেখাবে।
2. **Android অ্যাপ (APK):** [Releases](https://github.com/NayonCodeX/geopulse/releases) থেকে `app-debug.apk` নামাও — সরাসরি ইনস্টল হয়, কোনো keystore লাগে না। APK-টা GitHub Actions-এ ক্লাউডে বানানো হয় (এই VM-এ Gradle চলে না বলে)।

---

## ✨ কী আছে

- **লাইভ ম্যাপ (Leaflet + OpenStreetMap)** — ফোনের এখনকার জায়গা, আজকের পুরো রুট (সবুজ লাইন)
- **আজকের মোট দূরত্ব** — কিলোমিটারে, আসল GPS পয়েন্ট থেকে হিসাব
- **থামার জায়গা** — কোথায়, কখন এসেছে, কতক্ষণ থেকেছে (৫ মিনিটের বেশি থামলেই ধরা হয়)
- **দিনের হিস্ট্রি** — তারিখ বেছে আগের যেকোনো দিনের রুট দেখো
- **ব্যাটারি + অনলাইন/অফলাইন** — ফোনের ব্যাটারি %, শেষ আপডেট কত সেকেন্ড আগে
- **লাইভ নাকি ডেমো — স্পষ্ট করে দেখায়** — লাইভ ডেটা আসছে কিনা সবুজ ডট + সেকেন্ড কাউন্টার দিয়ে বোঝা যায়
- **PIN লক** — ড্যাশবোর্ড খুলতে ৪ সংখ্যার PIN লাগে (ডিফল্ট `1234`)
- **GPX ডাউনলোড** — দিনের রুট GPX ফাইল হিসেবে নামাও
- **🏠 হোম জোন (Geofence)** — বাসার এলাকা সেট করো (ম্যাপে ক্লিক বা ফোনের এখনকার জায়গা) — ম্যাপে নীল বৃত্ত দেখাবে, আর ফোন ঢুকলে/বেরোলে সময়সহ (ঢাকা সময়) লিস্ট দেখাবে। ফোনের অ্যাপও নিজে জোন চেক করে ঢোকা/বেরোনোর খবর Firebase-এ পাঠায়।
- **🚀 গতি (Speed)** — ফোনের বর্তমান গতি (কিমি/ঘণ্টা) + দিনের সর্বোচ্চ গতি
- **▶️ রুট প্লেব্যাক** — দিনের রুটটা ম্যাপে অ্যানিমেশন করে চালাও (প্লে/পজ, স্লাইডার, 1×/4×/10×/30× গতি)
- **🧭 দিনের ট্রিপের হিসাব** — মোট দূরত্ব, চলন্ত সময়, সর্বোচ্চ গতি, থামার সংখ্যা
- **🔋 কম ব্যাটারি সতর্কতা** — ফোনের ব্যাটারি ২০%-এর নিচে নামলে লাল ব্যানারে জানাবে
- **📶 অফলাইন সাপোর্ট (PWA)** — ড্যাশবোর্ডটা PWA: ইন্টারনেট ছাড়া খুললেও শেষ জানা লোকেশন/রুট দেখাবে ("অফলাইন — শেষ জানা লোকেশন" লেখাসহ)। নেট ফিরলেই লাইভ আপডেট আসবে। (সত্যি কথা: ম্যাপের টাইল ছবিগুলো লোড হতে ইন্টারনেট লাগে — অফলাইনে ম্যাপের ব্যাকগ্রাউন্ড খালি থাকতে পারে, কিন্তু দূরত্ব/গতি/থামার জায়গা/সব তথ্য দেখাবে।)

---

## ⚠️ আসল ডেটা বনাম ডেমো — খুব জরুরি

- **ডেমো মোড = আসল ডেটা না।** Firebase কনফিগ না বসানো থাকলে ড্যাশবোর্ড একটা নমুনা রুট দেখায় — শুধু লেআউট দেখার জন্য। ডেমো হলে পেজের ওপরে হলুদ ব্যানারে বড় করে লেখা থাকে **"ডেমো — আসল ডেটা না"**, ম্যাপের কোনাতেও লেখা থাকে।
- **লাইভ মোড = আসল GPS।** ফোনের GeoPulse অ্যাপ থেকে আসা আসল লোকেশনই শুধু দেখায়। লাইভ মোডে কোনো ডেটা না এলে ড্যাশবোর্ড লেখে **"এখনো কোনো লোকেশন আসেনি"** — কোনো নকল লোকেশন বানিয়ে দেখানো হয় না, কখনো না।
- **লাইভ/অফলাইন বোঝার উপায়:** সবুজ ডট + "শেষ আপডেট: X সেকেন্ড আগে" — ডেটা আসা বন্ধ হলে লাল হয়ে "অফলাইন" দেখাবে।

---

## 🔥 Firebase সেটআপ (৫ মিনিট) — লাইভ মোড চালু করতে

ফোনের লোকেশন ড্যাশবোর্ডে পাঠাতে ফ্রি Firebase Realtime Database লাগে। ধাপ:

1. **প্রজেক্ট বানাও:** https://console.firebase.google.com/ খুলে **Add project** → নাম দাও (যেমন `geopulse`) → Google Analytics ছাড়াই Continue → Create project।
2. **Realtime Database চালু করো:** বাম মেনুতে **Build → Realtime Database** → **Create Database** → লোকেশন **asia-southeast1 (Singapore)** বেছে নাও → **Start in test mode** → Enable।
3. **Rules বসাও:** Database পেজে **Rules** ট্যাবে গিয়ে নিচেরটা পেস্ট করে **Publish** করো:
   ```json
   {
     "rules": {
       "devices": {
         ".read": true,
         ".write": true
       }
     }
   }
   ```
   ⚠️ এটা ব্যক্তিগত টুলের সহজ সেটআপ — ডেটাবেজের URL জানা ছাড়া কেউ ঢুকতে পারবে না, আর ড্যাশবোর্ডে PIN লক আছে। পরে চাইলে Firebase Authentication যোগ করে আরও শক্ত করা যায়।
4. **Database URL কপি করো:** Realtime Database পেজের ওপরে যে URL দেখাবে (যেমন `https://geopulse-xxxx-default-rtdb.asia-southeast1.firebasedatabase.app`) — সেটা কপি করো।
5. **ড্যাশবোর্ডে বসাও:** ড্যাশবোর্ড খুলে ⚙️ সেটিংস → **Firebase Database URL**-এ পেস্ট করে **"সেভ করো — লাইভ মোডে যাও"** চাপো। ব্যাস — এখন থেকে আসল লাইভ ডেটা দেখাবে।
   - অথবা `index.html`-এর ওপরে `FIREBASE_CONFIG` অংশে `databaseURL` বসিয়ে আবার deploy করো।

## 📲 ফোনের অ্যাপ

`android-app/` ফোল্ডারে GeoPulse Android অ্যাপের পুরো সোর্স আছে (Capacitor 6)।

- অ্যাপ খুলে **ট্র্যাকিং চালু** করো → ফোনের GPS থেকে প্রতি ৩০ সেকেন্ডে (অথবা ২০ মিটার নড়লে) লোকেশন Firebase-এ যাবে → ড্যাশবোর্ডে লাইভ দেখাবে।
- অ্যাপটা সবসময় **দৃশ্যমান** থাকে (অ্যাপ ড্রয়ারে আইকন + চালু থাকলে স্থায়ী নোটিফিকেশন "লোকেশন শেয়ার চালু আছে") — এটা লুকানো/গোপন ট্র্যাকিং টুল না, Android-ও ব্যাকগ্রাউন্ড লোকেশনের জন্য এটা বাধ্যতামূলক করে।
- শুধু লোকেশন পাঠায় — SMS, কল, ছবি বা অন্য কোনো ডেটা পড়ে না।
- **অফলাইনেও কাজ করে:** ইন্টারনেট না থাকলে GPS পয়েন্ট ফোনে জমা থাকে (লোকাল কিউ), নেট ফিরলেই অটো Firebase-এ চলে যায় — একটা পয়েন্টও হারায় না। অ্যাপে "অফলাইনে জমা: N পয়েন্ট" দেখাবে।
- **হোম জোন:** অ্যাপে বাসার এলাকা সেট করলে (এখনকার জায়গা + radius) ফোন নিজে ঢোকা/বেরোনো চেক করে Firebase-এ খবর পাঠায়।
- **গতি:** GPS-এর গতিবেগ (কিমি/ঘণ্টা) পয়েন্টের সাথে যায় — ড্যাশবোর্ডে বর্তমান + সর্বোচ্চ গতি দেখায়।
- APK বানানোর ধাপ: `android-app/BUILD.md` দেখো।

### অ্যাপ যেভাবে ডেটা লেখে (Firebase REST — আসল ফরম্যাট)

প্রতি লোকেশন পয়েন্ট (POST — Firebase নিজে push-id বানায়):
```
POST {databaseURL}/devices/main/locations/2026-12-07.json
{"lat": 23.7803, "lng": 90.4145, "accuracy": 12, "battery": 78, "timestamp": 1796500000000, "speed": 42.4}
```
(`speed` কিমি/ঘণ্টায়, শুধু GPS গতিবেগ দিলেই থাকে — না থাকলে ড্যাশবোর্ড দুই পয়েন্টের দূরত্ব/সময় থেকে হিসাব করে।)
সবশেষ স্ট্যাটাস (PUT):
```
PUT {databaseURL}/devices/main/status.json
{"lat": 23.7803, "lng": 90.4145, "accuracy": 12, "battery": 78, "timestamp": 1796500000000, "speed": 42.4}
```
হোম জোনের ঘটনা (POST — অ্যাপ নিজে ঢোকা/বেরোনো চেক করে):
```
POST {databaseURL}/devices/main/geofence-events.json
{"type": "in", "timestamp": 1796500000000, "lat": 23.75, "lng": 90.375}
```
ড্যাশবোর্ড ঠিক এই পাথগুলোই পড়ে — `locations/{YYYY-MM-DD}` আর `status` (জোনের ঘটনা ড্যাশবোর্ড দিনের পয়েন্ট থেকে নিজে হিসাব করে দেখায়)।

---

## 🔐 PIN

- ডিফল্ট PIN: **`1234`**
- বদলাতে: ড্যাশবোর্ডের ⚙️ সেটিংস → "PIN বদলাও" → সেভ করো।
- PIN শুধু ড্যাশবোর্ডের UI লক — সার্ভার-সাইড সিকিউরিটি না।

## 🛠️ টেকনোলজি

- ড্যাশবোর্ড: একটাই `index.html` — Leaflet 1.9.4 + OpenStreetMap (ফ্রি, কোনো API key লাগে না)
- ডেটা: Firebase Realtime Database (ফ্রি Spark প্ল্যান), REST API
- অ্যাপ: Capacitor 6 + Android Foreground Service + Fused Location Provider

---

Made by Nayon Ahamed · NayonCodeX ·
[GitHub](https://github.com/NayonCodeX) ·
[Facebook](https://www.facebook.com/NayonAhamedOfficial)

> নিজের ফোনের লোকেশন দেখার ব্যক্তিগত টুল — অন্য কারো ফোন ট্র্যাক করার জন্য নয়।

---

## 📦 Release — APK কীভাবে আসে

- **v1.0.0** ট্যাগে Release বানালে GitHub Actions (`.github/workflows/build-apk.yml`) অটো APK বানায় — `app-debug.apk` সরাসরি Release-এ লেগে যায়।
- এটা **DEBUG build** — ফোনে সরাসরি ইনস্টল হয়, কোনো keystore বা সাইনিং লাগে না। keystore কখনো বানানো/ছোঁয়া হয় না।
- Workflow চালাতে: repo-র **Actions** ট্যাব → **Build GeoPulse APK (debug)** → **Run workflow**, অথবা Release publish করো।
