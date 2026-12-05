<div align="center">

<a href="https://androai.io/webinar/register">
  <img src="https://img.shields.io/badge/🚀%20FREE%20WEBINAR-Build%20Your%20Own%20Android%20Apps%20Like%20This-FF4E7A?style=for-the-badge&labelColor=5B21B6" alt="Register for the AndroAI Webinar" />
</a>

### 🎓 Want to build Android apps like this one?

**Join the free live webinar by [AndroAI](https://androai.io) and learn how to build, design and publish your own Android apps, step by step.**

<a href="https://androai.io/webinar/register"><b>👉 Register for the Webinar Now: androai.io/webinar/register 👈</b></a>

[🌐 Website](https://androai.io) &nbsp;•&nbsp; [📚 Courses](https://androai.io/courses) &nbsp;•&nbsp; [🛒 Source Code Market](https://androai.io/market)

---

# ❌ ⭕ Tic Tac Toe

**A neon-styled Tic Tac Toe game for Android with an unbeatable AI, built with Kotlin and Jetpack Compose.**

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-orange?style=flat-square)
![Material 3](https://img.shields.io/badge/Design-Material%203-EA4C89?style=flat-square)

</div>

---

## 📸 Screenshots

<div align="center">

| Home | CPU Thinking | Draw vs Hard CPU | You Win! | 2 Players |
|:---:|:---:|:---:|:---:|:---:|
| <img src="screenshots/01_home.png" width="160" alt="Home screen" /> | <img src="screenshots/02_thinking.png" width="160" alt="CPU is thinking" /> | <img src="screenshots/03_draw.png" width="160" alt="Draw against the Hard CPU" /> | <img src="screenshots/04_win.png" width="160" alt="Winning line and confetti" /> | <img src="screenshots/05_two_players.png" width="160" alt="Two player mode" /> |

</div>

---

## ✨ Features

- 🧠 **Unbeatable Hard CPU** powered by the **minimax** algorithm
- 🤖 **Easy CPU** that makes mistakes, so beginners can win too
- 👥 **2 Players** mode on one phone
- ✍️ **Hand-drawn animations**: X is drawn stroke by stroke, O sweeps in a circle
- ✨ **Animated winning line** with a neon glow, and the other marks fade out
- 🎉 **Confetti** when you win
- 🏆 **Scoreboard** for X, O and draws, with the active player's tile glowing
- 🔁 **Players take turns starting** each round, so it stays fair
- 💬 Live status: *Your turn*, *CPU is thinking…*, *You win!*, *Draw!*
- 📳 Small vibration on every move
- 🎨 Animated gradient background with a glassmorphism UI
- 📱 Edge-to-edge layout, fits any phone size and keeps the game on screen rotation
- ♿ TalkBack labels on every square
- ✅ Unit tests, including one that plays **every possible game** to prove the Hard CPU never loses

---

## 📥 How to Download This Source Code

### Option 1: Download ZIP (easiest, no Git needed)

1. Click the green **`<> Code`** button at the top of this page.
2. Click **Download ZIP**.
3. Extract (unzip) the downloaded file.

Or download directly: **[⬇️ tic_tac_toe_game-main.zip](https://github.com/vvsdevs/tic_tac_toe_game/archive/refs/heads/main.zip)**

### Option 2: Clone with Git

```bash
git clone https://github.com/vvsdevs/tic_tac_toe_game.git
cd tic_tac_toe_game
```

---

## ▶️ How to Run the App

1. Install the latest **[Android Studio](https://developer.android.com/studio)**.
2. Open Android Studio → **File → Open** → select the downloaded project folder.
3. Wait for **Gradle Sync** to finish (the first time can take a few minutes).
4. Connect an Android phone (with **USB debugging** turned on) or start an **emulator**.
5. Press the green **▶ Run** button.

Build an APK from the command line:

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Run the unit tests:

```bash
./gradlew testDebugUnitTest
```

---

## 🎮 How to Play

1. Pick a mode: **🤖 Easy**, **🧠 Hard** or **👥 2 Players**.
2. Against the CPU you are **❌ X** and the CPU is **⭕ O**.
3. Tap an empty square to place your mark.
4. Get **three in a row** (across, down or diagonal) to win the round!
5. Tap **Next Round** to play again. The other player starts this time.
6. Tip: the Hard CPU never loses. A draw against it is a great result! 😉

---

## 🧠 How the Hard CPU Works

The Hard CPU uses **minimax**: it tries every possible move, then every possible reply, all the way to the end of the game, and picks the move with the best result.
Quick wins score higher than slow wins, so it finishes you off fast, and it blocks every threat. When several moves are equally good it picks one at random, so games don't repeat.

---

## 🛠️ Tech Stack

| | |
|---|---|
| **Language** | Kotlin |
| **UI** | Jetpack Compose + Material 3 |
| **State** | ViewModel + Compose state |
| **AI** | Minimax algorithm |
| **Animations** | Compose Animation APIs + Canvas |
| **Min / Target SDK** | 24 / 37 |
| **Build** | Gradle Kotlin DSL + Version Catalog |

## 📂 Project Structure

```
app/src/main/java/com/game/tictactoe/
├── MainActivity.kt        # Game screen, board, mark animations, confetti
├── GameViewModel.kt       # Turns, CPU moves, scores, rounds
├── TicTacToe.kt           # Pure game rules + minimax AI
└── ui/theme/              # Colors, typography, theme
app/src/test/java/com/game/tictactoe/
└── TicTacToeTest.kt       # Unit tests for the rules and the AI
```

---

<div align="center">

## 🚀 Learn to Build Apps Like This!

This project was built at an **[AndroAI](https://androai.io)** live session.
Want to build your **own Android apps and games** from scratch, even as a beginner?

<a href="https://androai.io/webinar/register">
  <img src="https://img.shields.io/badge/👉%20Register%20for%20the%20Free%20Webinar-androai.io-7C3AED?style=for-the-badge" alt="Register for the Webinar" />
</a>

⭐ **If you liked this project, please give it a star!** ⭐

Made with ❤️ by **[AndroAI](https://androai.io)**

</div>
