# FlowPay — Distribuição e Monitoramento de Atendimentos

Monorepo **Spring Boot + React**: API REST, filas por time, limite de 3 atendimentos por atendente e dashboard em tempo real (WebSocket). O Maven compila o front e o Spring serve tudo na **mesma porta** (estilo Vaadin).

## Pré-requisito

- [JDK 21](https://adoptium.net/) instalado (`java -version`)

Maven e Node **não** precisam ser instalados — o projeto baixa automaticamente.

---

## Como rodar

Na **raiz** do projeto:

| Sistema | Comando |
|---------|---------|
| **Windows** | `run.bat` |
| **Linux / macOS** | `chmod +x run.sh mvnw && ./run.sh` |

Depois abra:

- **Dashboard:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html

Na primeira execução o build pode levar alguns minutos (Node + React). Nas seguintes, bem mais rápido.

Para parar: `Ctrl+C` no terminal.

### Só build do frontend (IDE / Spring Boot manual)

Se você roda `FlowpayApplication` pela IDE, compile o React antes:

| Sistema | Comando |
|---------|---------|
| **Windows** | `build-front.bat` |
| **Linux / macOS** | `chmod +x build-front.sh && ./build-front.sh` |

Equivalente Maven (na raiz ou no módulo `backend`):

```bash
mvnw -pl backend -Pbuild-front
```

Isso executa `npm ci` + `npm run build` e copia `frontend/dist` para `backend/target/classes/static` (sem subir o servidor).

### Banco de dados (SQLite)

Os atendimentos são gravados em um arquivo SQLite chamado **`db`** (sem extensão), na pasta de onde você executou o comando (ou o jar).

Para usar outro caminho:

```bash
# Windows
set FLOWPAY_DB_PATH=C:\dados\meu-flowpay.db
run.bat

# Linux / macOS
export FLOWPAY_DB_PATH=/var/lib/flowpay/db
./run.sh
```

Limite de atendimentos simultâneos por atendente (padrão **3**), via propriedade `flowpay.max-concurrent-per-agent`:

```bash
# Windows
set FLOWPAY_MAX_CONCURRENT_PER_AGENT=5
run.bat

# Linux / macOS
export FLOWPAY_MAX_CONCURRENT_PER_AGENT=5
./run.sh
```

Ao subir, o log mostra o caminho JDBC resolvido.

---

## Testes

| Sistema | Comando |
|---------|---------|
| **Windows** | `test.bat` |
| **Linux / macOS** | `chmod +x test.sh && ./test.sh` |

---

## O que o sistema faz

### Amarração assunto → time → atendentes

A regra está centralizada em `backend/src/main/java/com/flowpay/domain/TeamRoutingPolicy.java`.

| Assunto (tipo de serviço) | Time | Atendentes |
|---------------------------|------|------------|
| Problemas com cartão | Time Cartões | Ana Silva, Bruno Costa, Carla Mendes |
| Contratação de empréstimo | Time Empréstimos | Diego Souza, Elena Rocha |
| Qualquer outro assunto | Time Outros Assuntos | Felipe Lima, Gabriela Nunes |

Fluxo no código:

1. `TeamRoutingPolicy.resolveTeam(assunto)` → define o `Team` do atendimento
2. `SeedData` / tabela `agents` → cada atendente tem um `team` fixo
3. `DistributionService.findAvailableAgent(team)` → só busca atendentes **daquele time**

Não há vínculo direto atendente↔assunto; o elo é sempre o **time**.

- Até **N** clientes simultâneos por atendente (`FLOWPAY_MAX_CONCURRENT_PER_AGENT`, padrão 3)
- Se o time estiver cheio, entra na **fila** e é distribuído ao **finalizar** um atendimento

---

## API (referência)

Documentação interativa: **http://localhost:8080/swagger-ui.html**  
OpenAPI JSON: **http://localhost:8080/v3/api-docs**

| Método | Rota | Descrição |
|--------|------|-----------|
| `GET` | `/health` | Status da aplicação |
| `GET` | `/api/dashboard` | Dados do monitoramento |
| `GET` | `/api/attendances` | Lista paginada (`?page=0&size=20`, ordem `createdAt` desc) |
| `GET` | `/api/attendances/subjects` | Assuntos pré-definidos |
| `POST` | `/api/attendances` | Cria e distribui |
| `POST` | `/api/attendances/{id}/complete` | Finaliza |

WebSocket em tempo real: `ws://localhost:8080/ws`

---

## Estrutura do projeto

```
├── run.bat / run.sh      # Subir aplicação
├── test.bat / test.sh    # Rodar testes
├── backend/              # Spring Boot
└── frontend/             # React (build via Maven)
```

---

## Docker (opcional)

```bash
docker compose up --build
```

Acesse **http://localhost:8080**.
