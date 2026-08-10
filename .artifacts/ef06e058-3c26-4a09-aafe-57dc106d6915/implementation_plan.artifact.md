# Plano de Evolução para Nível Sênior - Cashly

Este plano visa transformar a aplicação Cashly em um projeto de nível sênior, focando em **resiliência, testabilidade, modularização e qualidade de código**.

## Proposta de Mudanças

### 1. Refatoração para Resiliência (Result Pattern)
Atualmente, UseCases e Repositories não tratam erros de forma padronizada. Vamos implementar um wrapper para garantir que a UI sempre saiba lidar com estados de erro.

#### [NEW] [Resource.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/util/Resource.kt)
Uma classe selada para representar Success, Error e Loading.

#### [MODIFY] [CashlyRepository.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/repository/CashlyRepository.kt) e [UseCases](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/domain/usecase/)
Alterar as assinaturas para retornar `Flow<Resource<T>>` ou `Resource<T>`.

---

### 2. Estratégia de Testes (Unit & Integration)
Implementar a infraestrutura de testes e cobrir a feature de Categorias como modelo.

#### [NEW] [GetCategoriesUseCaseTest.kt](file:///D:/Projetos Android/Cashly/app/src/test/java/com/andersonps/cashly/domain/usecase/GetCategoriesUseCaseTest.kt)
#### [NEW] [CategoriesViewModelTest.kt](file:///D:/Projetos Android/Cashly/app/src/test/java/com/andersonps/cashly/presentation/screens/categories/CategoriesViewModelTest.kt)
#### [MODIFY] [build.gradle.kts (app)](file:///D:/Projetos Android/Cashly/app/build.gradle.kts)
Garantir que as dependências de teste (MockK, Turbine, Coroutines Test) estejam corretamente configuradas.

---

### 3. Modularização (Extração de Camadas)
Transformar o monólito em um projeto multi-módulo para melhorar build time e isolamento.

#### [NEW] Módulo `:domain`
Mover modelos e interfaces de repositório.
#### [NEW] Módulo `:core`
Utilitários, Temas e Mappers compartilhados.
#### [NEW] Módulo `:data`
Implementações de repositório, Room e Retrofit.

---

### 4. Qualidade de Código (Static Analysis)
Configurar ferramentas para garantir que o código siga padrões sênior automaticamente.

#### [MODIFY] [build.gradle.kts (root)](file:///D:/Projetos Android/Cashly/build.gradle.kts)
Adicionar plugins de `Detekt` e `Ktlint`.

---

### 5. Observabilidade e Logging
Substituir logs manuais por uma solução profissional.

#### [MODIFY] [CashlyApp.kt](file:///D:/Projetos Android/Cashly/app/src/main/java/com/andersonps/cashly/CashlyApp.kt)
Inicializar o **Timber** para logs centralizados.

## Plano de Verificação

### Testes Automatizados
- Executar `./gradlew test` para garantir 100% de cobertura nos novos testes.
- Executar `./gradlew detekt` e `./gradlew ktlintCheck`.

### Verificação Manual
- Validar se a navegação e o fluxo de dados (Categorias e Transações) continuam funcionando após a refatoração para `Resource`.
- Verificar se os logs aparecem corretamente no Logcat via Timber.
