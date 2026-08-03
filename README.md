# 💰 Cashly - Smart Financial Control

<div align="center">
  <img src="app/src/main/res/drawable/appicon.png" width="128" height="128" alt="Cashly Logo">
  <h3>Future-proofed Personal Finance Management for Android</h3>

  [![Android CI](https://github.com/AndersonPS94/Cashly-AndroidApp/actions/workflows/android_ci.yml/badge.svg)](https://github.com/AndersonPS94/Cashly-AndroidApp/actions/workflows/android_ci.yml)
  [![Kotlin](https://img.shields.io/badge/Kotlin-2.3.10-blue.svg)](https://kotlinlang.org)
  [![Target SDK](https://img.shields.io/badge/Target%20SDK-37-green.svg)](https://developer.android.com/about/dashboards)
  [![Material 3](https://img.shields.io/badge/Material-3-purple.svg)](https://m3.material.io)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

  [English](#english) • [Português](#português)
</div>

---

<a name="english"></a>
## 🇺🇸 English

### 📑 Overview
**Cashly** is a high-performance personal finance manager built with a "Future-First" mindset. Leveraging the latest Android 16/17 standards, it combines **Clean Architecture** with **Jetpack Compose** to deliver an enterprise-grade experience. It is optimized for energy efficiency ($O(N)$ processing) and is fully prepared for AI-driven interactions via **AppFunctions**.

### 🚀 2026 Modern Features
- **🤖 AI-Agent Ready**: Fully compatible with Android 16 **AppFunctions**. Agents like Gemini can query summaries and log transactions via KDoc-mapped business logic.
- **⚡ Energy Optimized**: Core calculations refactored to $O(N)$ complexity, ensuring minimal battery impact even with years of transaction history.
- **💎 Compose Stability**: All domain models are `@Immutable` annotated for the Kotlin 2.3 compiler, ensuring 120Hz scrolling on ProMotion/LTPO displays.
- **📱 True Adaptive UI**: Uses Navigation3 and Material 3 Adaptive Suite to provide native experiences on Phones, Tablets, and Foldables.

### ✨ Key Capabilities
- **📊 Real-time Dashboard**: Interactive **Vico Charts** with dynamic budget tracking and balance evolution.
- **🔐 Biometric Security**: Native integration with Android BiometricPrompt for secure, encrypted access.
- **🌍 Global by Default**: Support for 30+ locales and dynamic currency formatting (BRL, USD, EUR, etc.).
- **🏗 Robust Architecture**: Strict adherence to Clean Architecture (Data, Domain, Presentation) with Unidirectional Data Flow (UDF).

### 🛠 Tech Stack
- **Language**: Kotlin 2.3+ (Coroutines, Serialization)
- **UI**: Jetpack Compose (Material 3, Adaptive Layouts, WindowSizeClass)
- **Dependency Injection**: Hilt (Dagger)
- **Persistence**: Room (SQL) + DataStore (Preferences)
- **Networking**: Retrofit 2.11 + OkHttp 4
- **Async**: Kotlin Coroutines & Flow
- **Charts**: Vico Compose M3

---

<a name="português"></a>
## 🇧🇷 Português

### 📑 Visão Geral
**Cashly** é um gerenciador de finanças pessoais de alta performance desenvolvido com foco no futuro. Utilizando os padrões mais recentes do Android 16/17, ele combina **Clean Architecture** com **Jetpack Compose** para entregar uma experiência de nível empresarial. É otimizado para eficiência energética (processamento $O(N)$) e está totalmente preparado para interações via IA através de **AppFunctions**.

### 🚀 Recursos Modernos (2026)
- **🤖 Pronto para IA**: Totalmente compatível com **AppFunctions** do Android 16. Agentes como o Gemini podem consultar resumos e registrar transações via lógica de negócio mapeada.
- **⚡ Otimização Energética**: Cálculos core refatorados para complexidade $O(N)$, garantindo impacto mínimo na bateria mesmo com anos de histórico.
- **💎 Estabilidade do Compose**: Modelos de domínio anotados com `@Immutable` para o compilador Kotlin 2.3, garantindo scroll fluido a 120Hz.
- **📱 UI Adaptativa Real**: Utiliza as suítes adaptativas do Material 3 para entregar experiências nativas em Celulares, Tablets e Dobráveis.

### ✨ Principais Funcionalidades
- **📊 Dashboard Interativo**: Gráficos **Vico** dinâmicos com acompanhamento de orçamento e evolução de saldo.
- **🔐 Segurança Biométrica**: Integração nativa com Android BiometricPrompt para acesso seguro e criptografado.
- **🌍 Global por Padrão**: Suporte a mais de 30 idiomas e formatação dinâmica de moedas (BRL, USD, EUR, etc.).
- **🏗 Arquitetura Robusta**: Adesão estrita à Clean Architecture (Data, Domain, Presentation) com Fluxo de Dados Unidirecional (UDF).

### 🛠 Stack Tecnológica
- **Linguagem**: Kotlin 2.3+ (Coroutines, Serialization)
- **UI**: Jetpack Compose (Material 3, Adaptive, WindowSizeClass)
- **Injeção de Dependência**: Hilt (Dagger)
- **Persistência**: Room (SQL) + DataStore (Preferences)
- **Rede**: Retrofit 2.11 + OkHttp 4
- **Async**: Kotlin Coroutines & Flow
- **Gráficos**: Vico Compose M3

---

## 🏗 Project Structure / Estrutura do Projeto

```text
app/src/main/java/com/andersonps/cashly/
├── data/               # Implementations: Room, Retrofit, DataStore
├── domain/             # Pure Business Logic: UseCases & Immutable Models
├── presentation/       # UI: Compose Screens, ViewModels, Theme M3
└── di/                 # Hilt Modules
```

## 🧪 Testing Strategy / Estratégia de Testes
- **Unit**: Lógica de negócio validada com **JUnit 4** & **MockK**.
- **Stream**: Testes de Flow reativos com **Turbine**.
- **UI**: Testes de componentes com **Compose Test Manifest**.

---

## 🚀 Getting Started / Começando

```bash
# Clone the repository
git clone https://github.com/AndersonPS94/Cashly-AndroidApp.git

# Open in Android Studio Ladybug (or newer)
# Sync Gradle and Run :app
```

---

## 📄 License / Licença
Distributed under the MIT License. See `LICENSE` for more information.

---
<div align="center">
  Developed with ❤️ by <a href="https://github.com/AndersonPS94">Anderson P. Santos</a>
</div>
