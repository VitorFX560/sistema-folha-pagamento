## 6.3 Testes Unitários

**Responsável:** Júlia  
**Ambiente:** Java 19 (JUnit 5 + Mockito) / Frontend React + TypeScript (Jest)

| Cenário testado | Resultado esperado | Resultado obtido | Situação final |
| :--- | :--- | :--- | :--- |
| **TU-01:** Calcular salário final de ColaboradorPadrao, ColaboradorComissionado e ColaboradorProducao | Retorna `salarioBase` no padrão e soma comissão/produtividade com escala 2 nos demais | `BUILD SUCCESS` na execução do `FolhaPagamentoUnitTest` com JUnit 5 | Aprovado |
| **TU-02:** Validar operações do `FolhaPagamentoService` e controle de duplicação da folha por período | Delega ao repositório, grava histórico quando vazio e não duplica quando já existe | `BUILD SUCCESS` na execução com Mockito (`@Mock` / `@InjectMocks`) | Aprovado |
| **TU-03:** Validar camada de API do frontend (`src/api.ts`) em cenários de sucesso, `204 No Content`, erro HTTP com/sem JSON e falha de rede | Retorna dados/vazio no sucesso e lança `ApiError` com mensagem adequada nos erros | 6/6 testes aprovados (`Test Suites: 1 passed, 1 total`) no Jest | Aprovado |
