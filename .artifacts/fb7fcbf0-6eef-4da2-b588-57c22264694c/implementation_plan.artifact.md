# Plano de Implementação - Melhorias e Correções no Cashly

Este plano detalha as alterações necessárias para completar as funcionalidades do aplicativo Cashly, corrigindo comportamentos incompletos e adicionando campos essenciais aos modelos de dados.

## Alterações Propostas

### 1. Camada de Domínio e Dados (Modelos e Banco de Dados)

#### [MODIFY] [Category.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/model/Category.kt)
- Adicionar o campo `type: TransactionType` para distinguir categorias de Receita e Despesa.

#### [MODIFY] [Transaction.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/model/Transaction.kt)
- Adicionar o campo `note: String = ""` opcional.

#### [MODIFY] [CategoryEntity.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/data/local/entity/CategoryEntity.kt)
- Adicionar o campo `type: TransactionType`.

#### [MODIFY] [TransactionEntity.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/data/local/entity/TransactionEntity.kt)
- Adicionar o campo `note: String`.

#### [MODIFY] [CategoryMapper.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/data/mapper/CategoryMapper.kt) e [TransactionMapper.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/data/mapper/TransactionMapper.kt)
- Atualizar os mappers para incluir os novos campos.

#### [MODIFY] [CashlyDatabase.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/data/local/CashlyDatabase.kt)
- Incrementar a versão do banco de dados.
- Atualizar o `Callback` de pré-população para incluir o `type` nas categorias iniciais.

---

### 2. Tela de Dashboard (Incompleta)

#### [MODIFY] [DashboardViewModel.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/dashboard/DashboardViewModel.kt)
- Adicionar lógica para navegar entre meses (`onPreviousMonth`, `onNextMonth`).
- Adicionar o estado do mês selecionado ao `DashboardUiState`.

#### [MODIFY] [DashboardScreen.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/dashboard/DashboardScreen.kt)
- Conectar o `MonthSelector` ao ViewModel.
- Exibir o mês dinamicamente.

---

### 3. Tela de Adicionar Transação (Incompleta)

#### [MODIFY] [AddTransactionViewModel.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/add_transaction/AddTransactionViewModel.kt)
- Adicionar lógica para filtrar categorias com base no `TransactionType` selecionado.
- Adicionar suporte ao campo `note`.
- Adicionar validação de campos (Título e Valor) antes de salvar.

#### [MODIFY] [AddTransactionScreen.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/add_transaction/AddTransactionScreen.kt)
- Implementar a seleção de data usando um `DatePicker`.
- Conectar o campo de nota ao ViewModel.
- Exibir mensagens de erro ou desabilitar o botão de salvar se os campos forem inválidos.

---

### 4. Tela de Categorias e Adicionar Categoria

#### [MODIFY] [CategoriesViewModel.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/categories/CategoriesViewModel.kt)
- Atualizar `addCategory` para aceitar e salvar o `type`.

#### [MODIFY] [AddCategoryScreen.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/screens/categories/AddCategoryScreen.kt)
- Garantir que o `TransactionType` selecionado seja enviado ao ViewModel.

---

### 5. Navegação

#### [MODIFY] [NavGraph.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/presentation/navigation/NavGraph.kt)
- Corrigir a rota de "add_category" para usar uma constante ou o `Screen` object se disponível.

## Plano de Verificação

### Testes Manuais
1. **Adicionar Transação**: Verificar se o filtro de categorias funciona ao trocar entre Receita e Despesa.
2. **Dashboard**: Verificar se a navegação de meses atualiza os valores de saldo e a lista de transações recentes.
3. **Adicionar Categoria**: Criar uma nova categoria e verificar se ela aparece na lista de categorias ao adicionar uma transação do tipo correspondente.
4. **Banco de Dados**: Verificar se os dados persistem corretamente após o incremento da versão da DB.
