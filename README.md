# API Inteligente de Orçamento com Reconhecimento de Fala e Spring AI

Projeto desenvolvido para o desafio **Desenvolvendo sua API Inteligente com Reconhecimento de Fala e Spring Boot** da DIO (trilha Itaú Java com Inteligência Artificial), evoluindo o módulo [`05-spring-ai`](https://github.com/digitalinnovationone/dio-spring-boot-learning-track/tree/main/05-spring-ai) com novas ferramentas de **Tool Calling**, suporte a receitas/despesas, consultas por período, resumo financeiro e testes automatizados.

---

## O que o projeto faz

A aplicação é uma API REST de controle financeiro pessoal integrada ao **Spring AI** e aos modelos da **OpenAI**, capaz de processar comandos de voz enviados pelo cliente e executar operações reais de negócio:

```mermaid
flowchart LR
    A["Áudio do Cliente (Multipart)"] --> B["Speech-to-Text (Whisper / TranscriptionModel)"]
    B --> C["LLM + ChatClient (gpt-4o-mini)"]
    C --> D["Tool Calling (@Tool Use Cases)"]
    D --> E["Persistência (JPA / MySQL)"]
    D --> C
    C --> F["Text-to-Speech (gpt-4o-mini-tts)"]
    F --> G["Resposta em Áudio (MP3)"]
```

1. Recebe um arquivo de áudio no endpoint `POST /transactions/ai`.
2. Transcreve a fala para texto em português brasileiro via `TranscriptionModel`.
3. Interpreta a intenção do comando usando `ChatClient` com prompt de sistema dedicado.
4. Aciona automaticamente uma ou mais ferramentas (`@Tool`) da camada de aplicação para criar, consultar, resumir, editar ou excluir transações.
5. Converte a resposta final em voz (`audio/mp3`) via `TextToSpeechModel`.

---

## Melhorias implementadas sobre o projeto base

A partir da base da DIO (`persist-transaction` e `list-transactions-by-category`), o projeto foi evoluído mantendo a separação em camadas (**Domain**, **Application** e **Infrastructure**):

### 1. Novas ferramentas de Tool Calling (`@Tool`)
| Ferramenta (`@Tool`) | Caso de Uso | O que faz |
| :--- | :--- | :--- |
| `persist-transaction` | `PersistTransactionUseCase` | Registra despesas (`EXPENSE`) ou receitas (`INCOME`), com data opcional (`occurredAt`). |
| `list-transactions-by-category` | `ListTransactionsByCategoryUseCase` | Lista transações filtradas por categoria. |
| `get-financial-summary` *(novo)* | `GetFinancialSummaryUseCase` | Calcula total de receitas, total de despesas, **saldo atual** e gastos agrupados por categoria (geral ou por período). |
| `list-transactions-by-period` *(novo)* | `ListTransactionsByPeriodUseCase` | Lista transações em um intervalo de datas (`startDate` a `endDate`), com filtro opcional por categoria e totais do período. |
| `update-transaction` *(novo)* | `UpdateTransactionUseCase` | Atualiza descrição, valor, categoria, tipo ou data de uma transação existente pelo UUID. |
| `delete-transaction` *(novo)* | `DeleteTransactionUseCase` | Remove uma transação existente pelo UUID e retorna o status da operação. |

### 2. Evolução do domínio e correção de cálculo monetário
- Adição do enum `TransactionType` (`EXPENSE` e `INCOME`) para permitir o cálculo real de saldo.
- Adição do campo `occurredAt` (`LocalDate`) em `Transaction` e `TransactionEntity` para consultas por período.
- Expansão do enum `Category` (`GROCERIES`, `PHARMA`, `AUTO`, `FOOD`, `TRANSPORT`, `HEALTH`, `LEISURE`, `HOUSING`, `SALARY`, `OTHER`).
- Correção na conversão de centavos para reais em `TransactionOutput` (`BigDecimal.valueOf(amount, 2)`), garantindo que `15075` centavos sejam exibidos como `150.75` reais.
- Prompt de sistema (`src/main/resources/prompts/system-message.st`) aprimorado para orientar a IA no uso coordenado das novas ferramentas.

### 3. Novos endpoints REST e testes automatizados
- Endpoints REST espelhando os novos casos de uso: `GET /transactions/summary`, `GET /transactions/period`, `PUT /transactions/{id}` e `DELETE /transactions/{id}`.
- Suíte de testes automatizados (`FinancialToolsUseCasesTest`) executada em memória com **H2** (sem depender de Docker ou créditos de API externa para validar as regras de negócio e persistência).

---

## Estrutura do Projeto

```text
src/main/java/dio/budgeting
├── domain
│   ├── Category.java
│   ├── Transaction.java
│   ├── TransactionId.java
│   ├── TransactionRepository.java
│   └── TransactionType.java
├── application
│   ├── DeleteTransactionUseCase.java
│   ├── GetFinancialSummaryUseCase.java
│   ├── ListTransactionsByCategoryUseCase.java
│   ├── ListTransactionsByPeriodUseCase.java
│   ├── PersistTransactionUseCase.java
│   ├── UpdateTransactionUseCase.java
│   ├── input/
│   └── output/
└── infrastructure
    ├── http/
    │   ├── TransactionController.java
    │   ├── request/
    │   └── response/
    └── persistence/
        ├── entity/
        └── repository/
```

---

## Tecnologias Utilizadas

- **Java 21+** (compatível com JDK 21, 22+)
- **Spring Boot 4.0.5** (Web, Data JPA, Docker Compose Support)
- **Spring AI 2.0.0-M4** (OpenAI `ChatClient`, `@Tool`, `TranscriptionModel` / Whisper, `TextToSpeechModel`)
- **MySQL 9.6** (via Docker Compose em desenvolvimento) e **H2** (em testes automatizados)
- **Lombok** e **Gradle**
- **JUnit 5** e **AssertJ**

---

## Como Executar a Aplicação

### Pré-requisitos
- JDK 21 ou superior instalado
- Docker (para subir o MySQL automaticamente via `compose.yml`)
- Chave de API da OpenAI (`OPENAI_API_KEY`)

### Passo a passo

1. Configure a variável de ambiente com sua chave da OpenAI:

**PowerShell (Windows):**
```powershell
$env:OPENAI_API_KEY="sua_chave_aqui"
```

**Bash (Linux/macOS):**
```bash
export OPENAI_API_KEY="sua_chave_aqui"
```

2. Execute a aplicação com o Gradle Wrapper:

```bash
./gradlew bootRun
```

> No Windows, utilize `.\gradlew.bat bootRun`. O Spring Boot Docker Compose subirá automaticamente o container MySQL configurado em `compose.yml`.

---

## Como Testar o Fluxo Principal

### 1. Executar os testes automatizados (sem precisar de Docker ou `OPENAI_API_KEY`)
```bash
./gradlew test
```

> Os testes de integração com a OpenAI (`*IT.java`) são executados automaticamente quando a variável `OPENAI_API_KEY` está definida no ambiente.

### 2. Testar o fluxo de voz (`POST /transactions/ai`)
Envie um áudio (por exemplo, um dos arquivos em `src/test/resources/audio/recording-1.m4a` ou um áudio próprio dizendo *"Recebi meu salário de 5000 reais hoje"* ou *"Qual é o meu saldo atual e quanto gastei em mercado?"*):

```bash
curl -X POST http://localhost:8080/transactions/ai \
  -F "file=@src/test/resources/audio/recording-1.m4a" \
  --output resposta.mp3
```

### 3. Testar os endpoints REST diretamente

**Criar uma transação (receita ou despesa):**
```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Compra no supermercado",
    "category": "GROCERIES",
    "amount": 15075,
    "type": "EXPENSE",
    "occurredAt": "2026-05-10"
  }'
```

**Consultar resumo financeiro e saldo atual:**
```bash
curl "http://localhost:8080/transactions/summary"
```

**Consultar transações por período (com categoria opcional):**
```bash
curl "http://localhost:8080/transactions/period?startDate=2026-05-01&endDate=2026-05-31&category=GROCERIES"
```

**Atualizar uma transação:**
```bash
curl -X PUT http://localhost:8080/transactions/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Compra no supermercado (ajustada)",
    "category": "GROCERIES",
    "amount": 16500,
    "type": "EXPENSE",
    "occurredAt": "2026-05-10"
  }'
```

**Excluir uma transação:**
```bash
curl -X DELETE http://localhost:8080/transactions/{id}
```

---

## O que aprendi durante o desafio

- **Arquitetura desacoplada com IA:** expor casos de uso diretamente como ferramentas (`@Tool`) permite que tanto endpoints REST quanto comandos em linguagem natural/voz reutilizem exatamente as mesmas regras de negócio e persistência.
- **Orquestração multimodal no Spring AI:** conectar `TranscriptionModel` (STT) → `ChatClient` com Tool Calling → `TextToSpeechModel` (TTS) cria uma experiência conversacional ponta a ponta com pouca complexidade de infraestrutura.
- **Modelagem de parâmetros para LLMs:** descrições claras em `@Tool`, `@ToolParam` e no prompt de sistema (`system-message.st`) são decisivas para o modelo preencher corretamente valores em centavos, enums de categoria/tipo e datas ISO.
- **Testabilidade:** isolar o domínio e os casos de uso permite validar toda a lógica das ferramentas rapidamente com banco H2 em memória, sem depender de chamadas pagas à API externa.
