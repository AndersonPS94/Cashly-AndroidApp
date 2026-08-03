# 💰 Cashly - Smart Financial Control

[![Android CI](https://github.com/AndersonPS94/Cashly-AndroidApp/actions/workflows/android_ci.yml/badge.svg)](https://github.com/AndersonPS94/Cashly-AndroidApp/actions/workflows/android_ci.yml)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.10-blue.svg)](https://kotlinlang.org)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26-orange.svg)](https://developer.android.com/about/dashboards)
[![Material 3](https://img.shields.io/badge/Material-3-green.svg)](https://m3.material.io)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

[English](#english) | [Português](#português)

---

<a name="english"></a>
## English

**Cashly** is a high-performance, modern Android personal finance manager. Built from the ground up with the latest Jetpack libraries and Clean Architecture principles, it offers a secure, intuitive, and highly adaptive experience for managing your financial life.

### ✨ Key Features
- **📊 Advanced Dashboard**: Real-time balance tracking, interactive charts (Vico Charts), and category spending distribution.
- **🔐 Enterprise-Grade Security**: Native **Biometric Authentication**, encrypted data persistence, and automatic session locking.
- **📱 Adaptive Design**: **Material 3** with Dynamic Color. Responsive layouts for Phones, Tablets, and Foldables.
- **🌍 Global Accessibility**: Support for 30+ languages and custom currency configuration.
- **🔔 Smart Reminders**: Notification system via **WorkManager** to ensure you never miss a transaction log.

### 🛠 Tech Stack
- **UI**: Jetpack Compose (Material 3, Adaptive Layouts)
- **DI**: Hilt (Dagger)
- **Database**: Room Persistence
- **Storage**: DataStore (Preferences)
- **Networking**: Retrofit + OkHttp
- **Architecture**: Clean Architecture + MVVM + UDF

---

<a name="português"></a>
## Português

**Cashly** é um gerenciador de finanças pessoais moderno e de alta performance para Android. Desenvolvido do zero com as bibliotecas Jetpack mais recentes e princípios de Clean Architecture, oferece uma experiência segura, intuitiva e altamente adaptável para gerenciar sua vida financeira.

### ✨ Recursos Principais
- **📊 Dashboard Avançado**: Acompanhamento de saldo em tempo real, gráficos interativos (Vico Charts) e distribuição de gastos por categoria.
- **🔐 Segurança de Nível Empresarial**: Suporte nativo a **Autenticação Biométrica**, persistência de dados criptografada e bloqueio automático de sessão.
- **📱 Design Adaptativo**: Implementação completa de **Material 3** com cores dinâmicas. Layouts responsivos para Celulares, Tablets e Dobráveis.
- **🌍 Acessibilidade Global**: Localização para mais de 30 idiomas e configuração de moedas customizadas.
- **🔔 Lembretes Inteligentes**: Sistema de notificações via **WorkManager** para garantir que você nunca esqueça de registrar uma transação.

### 🛠 Stack Tecnológica
- **UI**: Jetpack Compose (Material 3, Adaptive Layouts)
- **DI**: Hilt (Dagger)
- **Banco de Dados**: Room Persistence
- **Armazenamento**: DataStore (Preferences)
- **Rede**: Retrofit + OkHttp
- **Arquitetura**: Clean Architecture + MVVM + UDF

---

## 🏗 Architecture & Project Structure / Estrutura

```text
app/src/main/java/com/andersonps/cashly/
├── data/               # Data Layer (Room, DataStore, Retrofit)
├── domain/             # Business Logic (Pure Kotlin - Use Cases & Models)
├── presentation/       # UI Layer (Jetpack Compose, ViewModels, Theme)
└── di/                 # Dependency Injection modules
```

## 🧪 Testing / Testes
- **Unit Tests**: JUnit 4, MockK, Turbine.
- **UI Tests**: Compose UI Test.
- **Assertions**: Google Truth.

Run tests: `./gradlew test`

---

## 🚀 Getting Started / Começando

1. Clone: `git clone https://github.com/AndersonPS94/Cashly-AndroidApp.git`
2. Open in Android Studio (Ladybug or newer).
3. Sync Gradle and Run.

---

## 🤝 Contribution / Contribuição
Contributions are welcome! / Contribuições são bem-vindas!
1. Fork. 2. Branch. 3. Commit. 4. Push. 5. Pull Request.

---

## 📄 License / Licença
Distributed under the MIT License. See `LICENSE` for more information.

---
Developed with ❤️ by [Anderson P. Santos](https://github.com/AndersonPS94) 🚀
