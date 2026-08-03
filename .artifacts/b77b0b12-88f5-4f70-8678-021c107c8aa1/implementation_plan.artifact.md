# Melhoria da Tela de Categorias: Ícones e Cores

Este plano detalha as alterações para resolver os problemas de ícones repetidos e falta de opções de cores na tela de criação de categorias.

## Problemas Identificados
1. **Ícones Repetidos**: O `IconMapper` mapeia diferentes chaves para o mesmo ícone (ex: `localcafe` e `restaurant` mapeiam para o ícone de restaurante). Além disso, vários ícones solicitados na tela não possuem mapeamento e retornam o ícone padrão "Category".
2. **Opções de Cores Limitadas**: Apenas 6 cores estão disponíveis, o que é insuficiente para organizar diversas categorias.

## Mudanças Propostas

### 1. Componentes de UI

#### [MODIFY] [IconMapper.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/components/IconMapper.kt)
- Expandir o mapeamento de ícones para incluir mais opções e evitar duplicatas visuais.
- Adicionar ícones para: fitness, lazer, saúde, educação, animais, entretenimento, etc.
- Garantir que `localcafe` mapeie para um ícone de café e `restaurant` para um de restaurante.

### 2. Telas

#### [MODIFY] [AddCategoryScreen.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/categories/AddCategoryScreen.kt)
- Atualizar a lista `icons` com nomes que agora possuem mapeamento exclusivo no `IconMapper`.
- Expandir a lista `colors` para incluir uma paleta mais rica (aproximadamente 15-20 cores variadas).
- Ajustar o layout da seleção de ícones para acomodar mais opções se necessário.

## Plano de Verificação

### Verificação Manual
- Abrir a tela de "Nova Categoria".
- Verificar se a grade de ícones mostra ícones distintos e variados.
- Verificar se a lista de cores oferece uma ampla gama de opções.
- Salvar uma nova categoria com um ícone e cor específicos e verificar se são exibidos corretamente na lista de categorias.
