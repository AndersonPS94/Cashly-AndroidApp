# Implementar Ocultação de Saldo (Olhinho)

Este plano descreve as alterações necessárias para adicionar a funcionalidade de mostrar/esconder o saldo no Cashly, incluindo a persistência da preferência do usuário.

## Alterações Propostas

### Camada de Dados e Preferências

#### [MODIFY] [UserPreferencesRepository](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/repository/UserPreferencesRepository.kt)
Adicionar métodos para obter e definir a visibilidade do saldo.

#### [MODIFY] [UserPreferencesRepositoryImpl](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/data/repository/UserPreferencesRepositoryImpl.kt)
Implementar os novos métodos usando DataStore.

### Casos de Uso

#### [NEW] [GetBalanceVisibilityUseCase](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/usecase/GetBalanceVisibilityUseCase.kt)
#### [NEW] [SetBalanceVisibilityUseCase](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/usecase/SetBalanceVisibilityUseCase.kt)

### Apresentação

#### [MODIFY] [DashboardViewModel](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/dashboard/DashboardViewModel.kt)
Adicionar `isBalanceVisible` ao `DashboardUiState.Success` e criar uma função para alternar a visibilidade.

#### [MODIFY] [BalanceCard](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/components/BalanceCard.kt)
- Adicionar o ícone de olho (aberto/fechado).
- Lógica para mostrar o valor real ou mascarado (ex: `R$ •••••`).
- Adicionar callback `onToggleVisibility`.

#### [MODIFY] [DashboardScreen](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/dashboard/DashboardScreen.kt)
Passar o estado de visibilidade e o callback para o `BalanceCard`.

## Plano de Verificação

### Testes Manuais
1. Abrir o Dashboard.
2. Clicar no ícone de olho no `BalanceCard`.
3. Verificar se o saldo, receitas e despesas são mascarados.
4. Fechar e abrir o app para garantir que a preferência foi salva.
