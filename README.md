# 🔐 Mind Vault

**Mind Vault** is a native Android application designed to provide a secure, offline-first personal space that combines **AI-powered chat**, **personal journaling**, and **finance tracking** in a single app.  
The application focuses on **privacy**, **local data storage**, and **intelligent user interaction**.

---

## ✨ Features

- 🧠 **AI Chat**
  - Offline AI using rule-based logic
  - Online AI integration via OpenRouter
  - Automatic fallback to offline mode when internet is unavailable

- 📓 **Personal Journal**
  - Create and store private journal entries
  - Persistent local storage
  - Offline access

- 💰 **Finance Tracker**
  - Track income and expenses
  - Store transactions locally
  - View financial history anytime

- 🔐 **Privacy-Focused**
  - All user data stored locally on the device
  - No cloud storage
  - Android sandbox protection

---

## 🏗️ Architecture Overview

- **Language:** Kotlin
- **UI:** XML + ViewBinding
- **Architecture:** Activity + Fragment based
- **Database:** Room (SQLite abstraction)
- **AI Layer:**
  - LocalAIEngine (offline, rule-based)
  - OpenRouterAIEngine (online AI)
- **Networking:** Cleanly separated API client and service layers

---

## 🧠 AI Design

- **Offline Mode**
  - Keyword-based and rule-driven responses
  - Ensures uninterrupted chat functionality

- **Online Mode**
  - Uses OpenRouter API for intelligent AI responses
  - Secure API key handling through a centralized manager

---

## 🗄️ Local Storage

- Uses **Room Database** for:
  - Chat history
  - Journal entries
  - Finance transactions
- Data stored in app’s private internal storage
- Fully functional without internet

---

## 🛠️ Tech Stack

- Android SDK
- Kotlin
- Android Jetpack (Room, ViewBinding)
- RecyclerView
- Material Design
- OpenRouter API

---

## 👥 Contributors

- **Asif Shaik**  
  GitHub: https://github.com/AsifAlthaf

- **Rohini Sai**  
  GitHub: https://github.com/Rohinisai04

---

## 📌 Note

This project is developed for learning and academic purposes.  
Security features like encrypted databases and backend proxy services can be added for production use.

---

## 📷 Screenshots

*(Add screenshots here if needed)*

---

## 📄 License

This project is open for educational use.
