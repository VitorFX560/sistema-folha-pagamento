### 6.3 Testes Unitários

**Responsável:** Júlia  
**Ferramentas:** JUnit 5, Mockito e JaCoCo (Backend Spring Boot) | Jest e React Testing Library (Frontend React)

#### Cobertura Obtida (Meta: mínimo 80%, priorizando 100%)

| Camada / Arquivo | Cobertura de Linhas | Outras Métricas | Situação |
| :--- | :---: | :--- | :---: |
| Backend — Classes de negócio, DTOs, Service e Controller (`Colaborador*`, `FolhaPagamentoService`, `FolhaPagamentoController`, `RelatorioFolhaIndividual`, `RelatorioResumoFolha`) | 100% (90/90) | 100% instruções | Aprovado |
| Backend — Total (JaCoCo) (inclui `DemoApplication.main`) | 97,85% (91/93) | 98,40% instruções (10/10 testes passando) | Aprovado |
| Frontend — Camada de API (`src/api.ts`) | 92,85% | 93,33% statements, 91,89% branches, 92,30% funções | Aprovado |
| Frontend — Componentes React (`src/App.tsx`) | 94,93% | 93,79% statements, 91,33% branches, 92,72% funções | Aprovado |
| Frontend — Total (Jest) | 94,50% | 93,72% statements, 91,39% branches, 92,68% funções (17/17 testes passando) | Aprovado |

#### Cenários Validados

- Cálculo polimórfico de salário final para `ColaboradorPadrao`, `ColaboradorComissionado` e `ColaboradorProducao`.
- Regras de `FolhaPagamentoService` isoladas com Mockito (CRUD, idempotência do histórico por período e resumo consolidado) e DTOs de relatório.
- Camada HTTP do frontend (`src/api.ts`) cobrindo `GET`, `POST`, `PUT`, `DELETE` (`204 No Content`), envio de token JWT, tratamento de `ApiError`, timeout (`AbortError`), falha de rede e URL customizada.
- **Comandos executados:** `.\mvnw.cmd test` (relatório em `target/site/jacoco/index.html`) e `npx jest --coverage` (em `frontend/`).
