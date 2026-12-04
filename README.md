# Sistema de Gestão de Folha de Pagamento (Folha Pay) — Grupo 08

## Visão Geral
Aplicação web para processamento e gestão de folhas de pagamento de colaboradores (Padrão, Comissionado e Produção), com histórico por competência (*snapshot*) e controle de acesso autenticado.

* **Backend:** API REST em Java com Spring Boot e Spring Data JPA.
* **Frontend:** Single Page Application (SPA) em React + TypeScript + Vite.
* **Banco de Dados:** PostgreSQL (`folha_pagamento`).

> **Nota:** Toda a documentação acadêmica do Trabalho Integrador (A1 e A3) — requisitos, arquitetura, testes, manuais, homologação, qualidade e apresentação — está organizada nas 11 pastas oficiais deste repositório.

---

## Estrutura do Repositório

* `01_Requisitos/` — Especificação de requisitos e documentos iniciais.
* `02_Analise/` — Modelagem e análise do sistema.
* `03_Projeto/` — Arquitetura e projeto técnico.
* `04_Testes/` — Plano de testes, casos de teste, relatório e testes de aceitação.
* `05_Codigo_Fonte/` — Código-fonte completo do backend (Spring Boot) e frontend (React/Vite).
* `06_Banco_Dados/` — Scripts SQL PostgreSQL (`01_schema.sql` e `02_seed.sql`).
* `07_Executavel/` — Pacote compilado do backend (`demo-0.0.1-SNAPSHOT.jar`) e build de produção do frontend (`frontend_dist/`).
* `08_Manuais/` — Manual do Usuário e Manual Técnico.
* `09_Homologacao/` — Termo de Homologação e Checklist Final de Entrega.
* `10_Qualidade/` — Plano de Garantia da Qualidade, métricas, defeitos e rastreabilidade.
* `11_Apresentacao/` — Entregável A3 completo e material de apresentação.
* `docs/evidencias/backend/` — Evidências brutas de execução dos testes (JaCoCo, Surefire e logs).

---

## Como Executar o Projeto

### 1. Banco de Dados (PostgreSQL)
1. Certifique-se de que o serviço do PostgreSQL está ativo na porta `5432`.
2. Crie o banco de dados `folha_pagamento`.
3. Execute os scripts localizados em `06_Banco_Dados/` nesta ordem:
   * `01_schema.sql`
   * `02_seed.sql`

### 2. Backend (Spring Boot)
```bash
cd 05_Codigo_Fonte
./mvnw spring-boot:run
```
*(No Windows, utilize `mvnw.cmd spring-boot:run`.)*

A API ficará disponível em `http://localhost:8080`.

### 3. Frontend (React + Vite)
Em outro terminal:
```bash
cd 05_Codigo_Fonte/frontend
npm install
npm run dev
```
Acesse a interface web em `http://localhost:5173`.

### 4. Execução via Pacote Compilado (Opcional)
Para rodar o backend diretamente pelo `.jar` gerado na pasta `07_Executavel/`:
```bash
java -jar 07_Executavel/demo-0.0.1-SNAPSHOT.jar
```
