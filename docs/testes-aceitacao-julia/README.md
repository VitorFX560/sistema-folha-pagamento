## 6.5 Testes de Aceitação

**Responsável:** Júlia  
**Ambiente:** Spring Boot (`http://localhost:8080`), Banco H2 em memória e Frontend React (`http://localhost:5173`)[cite: 6]

| Cenário testado | Resultado esperado | Resultado obtido | Situação final |
| :--- | :--- | :--- | :--- |
| **TA-01:** Acessar a interface web do sistema de folha de pagamento no navegador com o backend ativo | A aplicação carrega sem erros e exibe a tela inicial do sistema | *(preencher após testar)* | Aprovado / Reprovado |
| **TA-02:** Cadastrar um novo colaborador com dados válidos (`POST /colaboradores` ou via interface) e verificar persistência | O registro é criado, aparece na aplicação e pode ser consultado no banco H2 (`/h2-console`) | *(preencher após testar)* | Aprovado / Reprovado |
| **TA-03:** Tentar cadastrar colaborador com dados obrigatórios ausentes ou inválidos | O sistema impede o cadastro e retorna mensagem/resposta de validação sem erro 500 | *(preencher após testar)* | Aprovado / Reprovado |
| **TA-04:** Processar/calcular folha de pagamento para colaborador cadastrado | O sistema calcula e exibe os valores conforme a regra de negócio da folha | *(preencher após testar)* | Aprovado / Reprovado |