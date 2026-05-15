# Efoy Money Manager

Efoy Money Manager is a modern, feature-rich personal finance tracking application built for Android. It helps users manage their daily transactions, set budgets, track savings goals, and analyze their financial health through an intuitive and premium user interface.

## 🚀 Features

- **Dashboard & Analytics:** View your total balance, monthly income/expenses, and get a quick glance at your financial health score.
- **Transaction Management:** Easily add income and expense transactions categorized for better tracking.
- **Budgeting:** Set spending limits for different categories and monitor your usage with visual progress bars.
- **Savings Goals:** Create custom savings goals and track your progress towards achieving them.
- **Detailed Reports:** Analyze your spending habits with interactive charts and yearly/monthly breakdowns.
- **Authentication:** Secure your data with Email/Password login, Google Sign-in, and Biometric fingerprint authentication.
- **Customization:** Full support for Dark/Light mode, multiple currencies, and language preferences.
- **Offline Support:** Local caching using Room Database ensures the app works seamlessly even without an internet connection, while syncing with Firebase Firestore.

## 🛠️ Technology Stack

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) for modern, declarative UI.
- **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture principles (Presentation, Domain, Data layers).
- **Dependency Injection:** [Dagger Hilt](https://dagger.dev/hilt/)
- **Local Database:** [Room](https://developer.android.com/training/data-storage/room)
- **Backend & Cloud:** [Firebase](https://firebase.google.com/) (Authentication, Firestore, Storage)
- **Image Loading:** [Coil](https://coil-kt.github.io/coil/)

## 📂 Project Structure

- `data`: Contains implementations for repositories, local Room database entities and DAOs, and remote Firebase integrations.
- `domain`: Houses the core business logic, including Use Cases, Repository interfaces, and Domain Models.
- `presentation`: Contains the UI layer built with Jetpack Compose, ViewModels, Navigation graph, and application themes.
- `di`: Dagger Hilt modules for providing dependencies across the application.
- `utils`: Utility classes and helpers (e.g., Biometric authenticator).

## 🚀 Getting Started

### Prerequisites
- Android Studio (Latest version recommended)
- Java Development Kit (JDK) 17+
- A Google Firebase project setup.

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/Abdurehman95/Expense-tracker.git
   ```

2. **Open the project**
   Open Android Studio and select `File > Open`, then navigate to the cloned directory.

3. **Configure Firebase**
   - Create a project in the [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app to the project and download the `google-services.json` file.
   - Place the `google-services.json` file in the `app/` directory of the project.
   - Enable Email/Password and Google Authentication in Firebase Authentication settings.

4. **Build and Run**
   Sync the project with Gradle files and run the application on an emulator or physical device.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.
