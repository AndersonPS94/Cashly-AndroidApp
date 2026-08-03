# Refatoração para Remoção de Hardcoded e Adaptatividade

Este plano descreve as etapas para remover valores fixos (hardcoded) do código e adaptar a aplicação para diferentes tipos de tela de celular (compactas, dobráveis, etc.).

## Mudanças Propostas

### 1. Limpeza e Organização do Tema
*   Remover o pacote `ui/theme` (duplicado e sem uso).
*   Centralizar todas as definições em `presentation/theme`.

### 2. Remoção de Valores Hardcoded
#### [NEW] [Dimensions.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/theme/Dimensions.kt)
*   Criar um arquivo para gerenciar espaçamentos (`Spacing`), tamanhos de ícones e elevações, acessíveis via `MaterialTheme`.

#### [MODIFY] [Theme.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/theme/Theme.kt)
*   Integrar `LocalSpacing` e `LocalDimensions` para que os componentes usem valores padronizados em vez de `16.dp` fixos.

#### [MODIFY] [strings.xml](file:///D:/Projetos Android/Cashly/app/src/main/res/values/strings.xml)
*   Extrair todas as strings da interface para recursos de sistema, facilitando a manutenção e futura tradução.

### 3. Adaptatividade (UI Adaptativa)
*   Integrar a biblioteca `androidx.compose.material3-adaptive`.
*   Implementar detecção de `WindowSizeClass` para ajustar o layout:
    *   **Celulares Compactos**: Manter a barra inferior (`NavigationBar`).
    *   **Celulares Maiores/Dobráveis**: Considerar o uso de `NavigationRail` ou layouts em colunas/grades adaptativas.
*   Ajustar `DashboardScreen` e outros componentes para usar `Modifier.weight` e layouts flexíveis em vez de tamanhos fixos.

## Plano de Verificação

### Verificação Manual
*   Executar o app em diferentes emuladores (Phone, Foldable) para validar o layout.
*   Verificar se o Modo Escuro e Dinâmico continuam funcionando corretamente.
*   Garantir que todas as strings e cores estão vindo do tema/recursos.

## Perguntas Abertas
*   Você tem preferência por algum breakpoint específico para telas dobráveis? (Seguiremos o padrão do Material 3 por padrão).
