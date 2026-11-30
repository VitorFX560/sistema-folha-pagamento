## 6.4 Testes de Integração

**Responsável:** Júlia  
**Ambiente:** Spring Boot (`MockMvc` + Banco de Dados PostgreSQL `folha_pagamento` + JUnit 5) e Frontend React (Jest + React Testing Library)

| Pilar da Issue #23 | Cenário testado | Resultado obtido | Situação final |
| :--- | :--- | :--- | :--- |
| **Persistência** | Subida do contexto Spring Boot conectado ao PostgreSQL (`folha_pagamento`) e CRUD completo (`POST`, `GET`, `PUT`, `DELETE`) em `/api/folha/colaboradores` | Contexto inicializado sem erros; registros persistidos, atualizados e removidos no PostgreSQL com status HTTP `200`/`204` (`FolhaPagamentoIntegrationTest`) | Aprovado |
| **Fluxos de Negócio** | Cálculo polimórfico dos 3 tipos de colaborador e processamento idempotente da folha (`/detalhada?periodo=...`) sem duplicação de histórico | Cálculos validados ponta a ponta e histórico gravado uma única vez por período de referência | Aprovado |
| **Relatórios** | Emissão do relatório detalhado (`/detalhada`) e do resumo consolidado (`/resumo`) integrados ao banco PostgreSQL (`folha_pagamento`) | Quantidade de colaboradores e valor total da folha consistentes com os registros persistidos | Aprovado |
| **Integração entre componentes** | Navegação e fluxos integrados em `App.tsx` (autenticação JWT, `Dashboard`, `Colaboradores`, `DetailsModal`, `Cadastro`, `Folha` e `Relatórios`) via `App.integration.test.tsx` | Cadastro dinâmico, validações, busca/filtro, edição, exclusão, troca de período, estados vazio/erro e relatórios aprovados (`17/17` testes no Jest, `0` erros no `tsc -b`) | Aprovado |
