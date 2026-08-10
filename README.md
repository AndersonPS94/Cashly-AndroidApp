# 💰 Cashly - Smart Financial Control

<div align="center">
  <img src="app/src/main/res/drawable/appicon.png" width="128" height="128" alt="Cashly Logo">
  <h3>Future-proofed Personal Finance Management for Android</h3>

  [![Android CI](https://github.com/AndersonPS94/Cashly-AndroidApp/actions/workflows/android_ci.yml/badge.svg)](https://github.com/AndersonPS94/Cashly-AndroidApp/actions/workflows/android_ci.yml)
  [![Kotlin](https://img.shields.io/badge/Kotlin-2.3.10-blue.svg)](https://kotlinlang.org)
  [![Target SDK](https://img.shields.io/badge/Target%20SDK-37-green.svg)](https://developer.android.com/about/dashboards)
  [![Material 3](https://img.shields.io/badge/Material-3-purple.svg)](https://m3.material.io)
  [![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
  [![Version](https://img.shields.io/badge/Version-1.4-blue.svg)](https://github.com/AndersonPS94/Cashly-AndroidApp/releases)

  [English](#english) • [Português](#português)
</div>

---

<a name="english"></a>
## 🇺🇸 English

### 📑 Overview
**Cashly** is a high-performance personal finance manager built with a "Future-First" mindset. Leveraging the latest Android 16/17 standards, it combines **Clean Architecture** with **Jetpack Compose** to deliver an enterprise-grade experience. It is optimized for energy efficiency ($O(N)$ processing) and is fully prepared for AI-driven interactions via **AppFunctions**.

### 🚀 2026 Modern Features
- **📂 Custom Categories & Subcategories**: Create, edit, and delete your own categories. Each category now supports an optional subcategory for granular control.
- **🤖 AI-Agent Ready**: Fully compatible with Android 16 **AppFunctions**. Agents like Gemini can query summaries and log transactions via KDoc-mapped business logic.
- **⚡ Energy Optimized**: Core calculations refactored to $O(N)$ complexity, ensuring minimal battery impact even with years of transaction history.
- **💎 Compose Stability**: All domain models are `@Immutable` annotated for the Kotlin 2.3 compiler, ensuring 120Hz scrolling on ProMotion/LTPO displays.
- **📱 True Adaptive UI**: Uses Navigation3 and Material 3 Adaptive Suite to provide native experiences on Phones, Tablets, and Foldables.

### ✨ Key Capabilities
- **🔄 Recurring Transactions**: Automate logs for monthly bills, subscriptions, and regular income.
- **📊 Real-time Dashboard**: Interactive **Vico Charts** with dynamic budget tracking and balance evolution.
- **🔐 Biometric Security**: Native integration with Android BiometricPrompt for secure, encrypted access.
- **🌍 Global by Default**: Support for 30+ locales and dynamic currency formatting (BRL, USD, EUR, etc.).
- **🏗 Robust Architecture**: Strict adherence to Clean Architecture (Data, Domain, Presentation) with Unidirectional Data Flow (UDF).

### 🛠 Tech Stack
- **Language**: Kotlin 2.3+ (Coroutines, Serialization)
- **UI**: Jetpack Compose (Material 3, Adaptive Layouts, WindowSizeClass)
- **Dependency Injection**: Hilt (Dagger)
- **Persistence**: Room (SQL) + DataStore (Preferences)
- **Networking**: Retrofit 3.0.0 + OkHttp 5.4.0
- **Async**: Kotlin Coroutines & Flow
- **Charts**: Vico Compose M3

---

<a name="português"></a>
## 🇧🇷 Português

### 📑 Visão Geral
**Cashly** é um gerenciador de finanças pessoais de alta performance desenvolvido com foco no futuro. Utilizando os padrões mais recentes do Android 16/17, ele combina **Clean Architecture** com **Jetpack Compose** para entregar uma experiência de nível empresarial. É otimizado para eficiência energética (processamento $O(N)$) e está totalmente preparado para interações via IA através de **AppFunctions**.

### 🚀 Recursos Modernos (2026)
- **📂 Categorias e Subcategorias Personalizadas**: Crie, edite e exclua suas próprias categorias. Cada categoria agora suporta uma subcategoria opcional para controle granular.
- **🤖 Pronto para IA**: Totalmente compatível com **AppFunctions** do Android 16. Agentes como o Gemini podem consultar resumos e registrar transações via lógica de negócio mapeada.
- **⚡ Otimização Energética**: Cálculos core refatorados para complexidade $O(N)$, garantindo impacto mínimo na bateria mesmo com anos de histórico.
- **💎 Estabilidade do Compose**: Modelos de domínio anotados com `@Immutable` para o compilador Kotlin 2.3, garantindo scroll fluido a 120Hz.
- **📱 UI Adaptativa Real**: Utiliza as suítes adaptativas do Material 3 para entregar experiências nativas em Celulares, Tablets e Dobráveis.

### ✨ Principais Funcionalidades
- **🔄 Transações Recorrentes**: Automatize registros de contas mensais, assinaturas e rendas fixas.
- **📊 Dashboard Interativo**: Gráficos **Vico** dinâmicos com acompanhamento de orçamento e evolução de saldo.
- **🔐 Segurança Biométrica**: Integração nativa com Android BiometricPrompt para acesso seguro e criptografado.
- **🌍 Global por Padrão**: Suporte a mais de 30 idiomas e formatação dinâmica de moedas (BRL, USD, EUR, etc.).
- **🏗 Arquitetura Robusta**: Adesão estrita à Clean Architecture (Data, Domain, Presentation) com Fluxo de Dados Unidirecional (UDF).

### 🛠 Stack Tecnológica
- **Linguagem**: Kotlin 2.3+ (Coroutines, Serialization)
- **UI**: Jetpack Compose (Material 3, Adaptive, WindowSizeClass)
- **Injeção de Dependência**: Hilt (Dagger)
- **Persistência**: Room (SQL) + DataStore (Preferences)
- **Rede**: Retrofit 3.0.0 + OkHttp 5.4.0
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

---

## 🔒 Privacy Policy / Política de Privacidade

### 🇺🇸 English

Your privacy is a priority for **Cashly**.

#### Data Collection
Cashly **does not collect, transmit, or store any personal or financial information on external servers**.

All information entered into the application, including:

- Transactions
- Categories
- Budgets
- Financial goals
- Preferences
- Settings

is stored **locally on your device** using Android's secure storage mechanisms (Room Database and DataStore).

#### Internet Connection
The application **does not require an internet connection** to manage your financial data.

If future versions introduce optional online services (such as cloud backup or synchronization), they will require your explicit consent.

#### Data Sharing
Cashly:

- ❌ Does not sell your data.
- ❌ Does not share your data with third parties.
- ❌ Does not upload your financial information to external servers.

#### Security
Your data remains under your control on your device.

When biometric authentication is enabled, Android's native **BiometricPrompt** API is used to protect access to the application.

#### Contact
If you have any questions regarding privacy, please open an Issue on this repository.

---

### 🇧🇷 Português

A sua privacidade é uma prioridade para o **Cashly**.

#### Coleta de Dados

O Cashly **não coleta, transmite ou armazena informações pessoais ou financeiras em servidores externos**.

Todas as informações inseridas no aplicativo, incluindo:

- Transações
- Categorias
- Orçamentos
- Metas financeiras
- Preferências
- Configurações

são armazenadas **exclusivamente no próprio dispositivo do usuário**, utilizando os mecanismos seguros de armazenamento do Android (Room Database e DataStore).

#### Conexão com a Internet

O aplicativo **não depende de conexão com a internet** para gerenciar seus dados financeiros.

Caso versões futuras ofereçam recursos opcionais de sincronização ou backup em nuvem, esses recursos serão totalmente opcionais e dependerão do consentimento explícito do usuário.

#### Compartilhamento de Dados

O Cashly:

- ❌ Não vende informações dos usuários.
- ❌ Não compartilha dados com terceiros.
- ❌ Não envia informações financeiras para servidores externos.

#### Segurança

Todos os dados permanecem sob o controle do usuário em seu próprio dispositivo.

Quando a autenticação biométrica está habilitada, o aplicativo utiliza a API nativa **Android BiometricPrompt** para proteger o acesso às informações.

#### Contato

Em caso de dúvidas sobre esta Política de Privacidade, abra uma **Issue** neste repositório do GitHub.

---

## 📄 License / Licença
Distributed under the MIT License. See `LICENSE` for more information.

---
<div align="center">
  Developed with ❤️ by <a href="https://github.com/AndersonPS94">Anderson P. Santos</a>
</div>
