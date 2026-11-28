## 6.4 Testes de Integração

**Responsável:** Júlia  
**Ambiente:** Spring Boot (`http://localhost:8080`), Banco H2 em memória, MockMvc (JUnit 5) e Frontend React (Jest + React Testing Library)

| Cenário testado | Resultado esperado | Resultado obtido | Situação final |
| :--- | :--- | :--- | :--- |
| **TI-01:** Carregar contexto da aplicação Spring Boot e conectar ao banco H2 | O contexto sobe sem erros de configuração ou injeção de dependência | Contexto Spring Boot inicializado e tabelas geradas em memória no H2 sem falhas (`BUILD SUCCESS` em `FolhaPagamentoIntegrationTest`) | Aprovado |
| **TI-02:** Enviar requisições HTTP (`POST`, `GET`, `PUT`, `DELETE`) para endpoints da API e validar persistência, cálculo polimórfico e relatórios no H2 | A API responde com o status HTTP esperado e persiste/consulta no H2 sem erro 500 | Status `200`/`204` retornados, CRUD persistido para os 3 tipos de colaboradores, histórico sem duplicidade e resumo consolidado validado (`Tests run: 1, Failures: 0`) | Aprovado |
| **TI-03:** Validar integração entre componentes React (`App.tsx`, formulário dinâmico, listagem e relatórios) com Jest e React Testing Library | Componentes navegam entre rotas, submetem cadastro e atualizam tabelas e cards de resumo | Fluxo de cadastro comissionado, redirecionamento para listagem e consolidação na tela de relatórios aprovados (`Test Suites: 2 passed, 2 total`) | Aprovado |