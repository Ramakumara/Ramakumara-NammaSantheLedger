# Namma-Santhe Ledger 📒
**Digital Khata App for Village Market (Santhe) Vendors**
MindMatrix VTU Internship — Project 56

---

## 🚀 How to Run in Android Studio

### Step 1 – Open the Project
1. Extract the ZIP file
2. Open **Android Studio** (Hedgehog 2023.1.1 or newer)
3. Click **File → Open** → select the `NammaSantheLedger` folder
4. Wait for Gradle sync to finish (it downloads all dependencies automatically)

### Step 2 – Set Your SDK Path
Open `local.properties` and update to your Android SDK path:

**Windows:**
```
sdk.dir=C\:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
```
**Mac/Linux:**
```
sdk.dir=/home/yourname/Android/Sdk
```

### Step 3 – Build & Run
- Press **Shift+F10** or click the green ▶ Run button
- Select an emulator (API 24+) or connect a physical device

---

## 📁 Project Structure

```
NammaSantheLedger/
├── app/src/main/
│   ├── java/com/namma/santhe/ledger/
│   │   ├── NammaSantheApp.kt               ← Hilt Application
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── entities/
│   │   │   │   │   ├── CustomerEntity.kt   ← Room table: customers
│   │   │   │   │   └── TransactionEntity.kt← Room table: transactions
│   │   │   │   ├── dao/
│   │   │   │   │   ├── CustomerDao.kt      ← SQL queries for customers
│   │   │   │   │   └── TransactionDao.kt   ← SQL queries for transactions
│   │   │   │   └── database/
│   │   │   │       └── AppDatabase.kt      ← Room database definition
│   │   │   └── repository/
│   │   │       ├── CustomerRepository.kt
│   │   │       └── TransactionRepository.kt
│   │   ├── di/
│   │   │   └── DatabaseModule.kt           ← Hilt dependency injection
│   │   ├── ui/
│   │   │   ├── MainActivity.kt             ← Bottom nav host
│   │   │   ├── splash/SplashActivity.kt
│   │   │   ├── onboarding/OnboardingActivity.kt
│   │   │   ├── home/HomeFragment.kt        ← Dashboard
│   │   │   ├── customers/
│   │   │   │   ├── CustomerListFragment.kt ← Searchable list
│   │   │   │   ├── AddCustomerFragment.kt
│   │   │   │   └── CustomerDetailFragment.kt
│   │   │   ├── transaction/
│   │   │   │   ├── AddCreditFragment.kt    ← Large numpad
│   │   │   │   ├── AddPaymentFragment.kt   ← Full/partial payment
│   │   │   │   └── TransactionHistoryFragment.kt
│   │   │   ├── reports/ReportsFragment.kt
│   │   │   └── settings/SettingsFragment.kt
│   │   ├── adapters/
│   │   │   ├── CustomerAdapter.kt
│   │   │   └── TransactionAdapter.kt
│   │   ├── viewmodel/
│   │   │   ├── HomeViewModel.kt
│   │   │   ├── CustomerViewModel.kt
│   │   │   └── TransactionViewModel.kt
│   │   └── utils/
│   │       ├── DateUtils.kt
│   │       ├── CurrencyUtils.kt
│   │       ├── WhatsAppUtils.kt
│   │       └── PreferenceManager.kt
│   └── res/
│       ├── layout/         ← All XML screens (12 layouts)
│       ├── navigation/     ← Nav graph with safe-args
│       ├── menu/           ← Bottom nav + toolbar menus
│       ├── drawable/       ← Icons & backgrounds
│       └── values/         ← Colors, strings, themes, dimens
└── build.gradle            ← Dependencies
```

---

## 🏗️ Architecture: Clean MVVM

```
UI (Fragment) → ViewModel → Repository → Room DAO → SQLite DB
                    ↑
              LiveData / Flow (reactive)
```

---

## ✅ Features Implemented

| Feature | Description |
|---|---|
| **Splash Screen** | Auto-navigate using Jetpack SplashScreen API |
| **Onboarding** | First-launch welcome screen |
| **Dashboard** | Today's credit, collection, total dues, customer count |
| **Customer List** | Searchable by name/phone with WhatsApp shortcut |
| **Add Customer** | Name, phone (+91 prefix), address |
| **Customer Detail** | Balance, history, Udari/Payment/WhatsApp buttons, Delete |
| **Add Credit (Udari)** | Large numpad, 2-step process, note field |
| **Record Payment** | Full Pay shortcut, partial support |
| **Transaction History** | All transactions sorted by date |
| **Reports** | Today's summary + totals + daily insight |
| **Settings** | Shop name, owner name, dark mode toggle |
| **WhatsApp Reminder** | Auto-generated bilingual message |
| **Dark Mode** | Full Material3 night theme |
| **Offline-first** | All data in Room SQLite database |
| **Delete Customer** | With AlertDialog confirmation |

---

## 🛠️ Tech Stack

| Technology | Usage |
|---|---|
| **Kotlin** | Primary language |
| **MVVM** | Architecture pattern |
| **Room 2.6.1** | Local SQLite ORM |
| **Hilt 2.48.1** | Dependency Injection |
| **Navigation Component 2.7.5** | Screen navigation + safe-args |
| **LiveData + Flow** | Reactive data streams |
| **Coroutines** | Async operations |
| **Material Design 3** | UI components |
| **ViewBinding** | Type-safe view access |
| **SplashScreen API** | Modern splash |

---

## 🎨 Design

- **Color**: Green (`#1B8A4E`) — finance/money theme
- **Typography**: Bold headers, readable body text
- **Cards**: Rounded (16dp radius), elevated
- **Numpad**: Large 64dp buttons for fast entry
- **Status badges**: Yellow (PENDING), Green (CLEAR)
- **Dark Mode**: Full Material3 night theme support
