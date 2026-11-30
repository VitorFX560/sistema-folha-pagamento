## 6.5 Testes de Aceitação

**Responsável:** Júlia  
**Ambiente:** Spring Boot (`http://localhost:8080`), Banco de Dados PostgreSQL (`folha_pagamento`) e Frontend React (`http://localhost:5173`)

| Cenário testado | Resultado esperado | Resultado obtido | Situação final |
| :--- | :--- | :--- | :--- |
| **TA-01:** Acessar a interface web do sistema de folha de pagamento no navegador com o backend ativo e realizar login com autenticação JWT | A aplicação carrega sem erros, autentica o usuário e exibe a tela inicial do sistema | Interface web carregada em `http://localhost:5173`, login realizado e conectada à API sem erros | Aprovado |
| **TA-02:** Cadastrar um novo colaborador com dados válidos (`POST /api/folha/colaboradores` ou via interface) e verificar persistência | O registro é criado, aparece na aplicação e pode ser consultado no banco PostgreSQL (`folha_pagamento`) | Colaborador cadastrado via interface, exibido imediatamente na listagem e persistido no PostgreSQL | Aprovado |
| **TA-03:** Tentar cadastrar colaborador com dados obrigatórios ausentes ou inválidos | O sistema impede o cadastro e retorna mensagem/resposta de validação sem erro 500 | Submissão bloqueada pelo formulário com mensagens de validação claras nos campos obrigatórios | Aprovado |
| **TA-04:** Processar/calcular folha de pagamento para colaborador cadastrado | O sistema calcula e exibe os valores conforme a regra de negócio da folha | Folha detalhada e resumo consolidado exibidos com os salários finais calculados conforme o tipo | Aprovado |
