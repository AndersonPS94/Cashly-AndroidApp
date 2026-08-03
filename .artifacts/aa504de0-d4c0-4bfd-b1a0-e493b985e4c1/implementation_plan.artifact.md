# Implementação de Onboarding e Preferências de Usuário

Este plano detalha a criação de uma tela de "Boas-vindas" (Onboarding) que permite ao usuário escolher a moeda e o tema (claro/escuro) na primeira inicialização, além de disponibilizar essas opções na tela de Configurações.

## Mudanças Propostas

### 1. Camada de Dados e Domínio (DataStore & Repository)

#### [MODIFY] [UserPreferencesRepository.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/repository/UserPreferencesRepository.kt)
- Adicionar métodos para gerenciar o modo do tema e o status do onboarding.

#### [MODIFY] [UserPreferencesRepositoryImpl.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/data/repository/UserPreferencesRepositoryImpl.kt)
- Implementar a persistência do tema (Light, Dark, System) e do flag `isOnboardingCompleted`.

#### [NEW] Casos de Uso
- `GetThemeModeUseCase.kt`
- `SetThemeModeUseCase.kt`
- `IsOnboardingCompletedUseCase.kt`
- `SetOnboardingCompletedUseCase.kt`

### 2. ViewModel Global e Configurações

#### [MODIFY] [MainViewModel.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/MainViewModel.kt)
- Expor o estado do tema para o `MainActivity`.

#### [MODIFY] [SettingsViewModel.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/settings/SettingsViewModel.kt)
- Adicionar lógica para alterar o tema.

### 3. Navegação e Telas

#### [MODIFY] [Screen.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/navigation/Screen.kt)
- Adicionar a rota `Onboarding`.

#### [NEW] [OnboardingScreen.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/onboarding/OnboardingScreen.kt)
- Tela com seleção de moeda e tema.

#### [MODIFY] [SplashScreen.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/splash/SplashScreen.kt)
- Alterar a lógica de navegação final para verificar `isOnboardingCompleted`.

#### [MODIFY] [NavGraph.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/navigation/NavGraph.kt)
- Adicionar `OnboardingScreen` ao grafo.

#### [MODIFY] [SettingsScreen.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/settings/SettingsScreen.kt)
- Incluir seção de seleção de tema.

### 4. Integração do Tema

#### [MODIFY] [MainActivity.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/MainActivity.kt)
- Observar a preferência de tema do `MainViewModel` e passar para `CashlyTheme`.

#### [MODIFY] [Theme.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/theme/Theme.kt)
- Garantir que o tema aceite o parâmetro de preferência corretamente.

## Plano de Verificação

### Testes Manuais
- Limpar dados do app e verificar se a tela de Onboarding aparece.
- Escolher uma moeda e um tema no Onboarding e verificar se são aplicados no Dashboard.
- Reiniciar o app e verificar se ele vai direto para o Dashboard.
- Alterar a moeda e o tema nas Configurações e verificar se refletem em todo o app.
