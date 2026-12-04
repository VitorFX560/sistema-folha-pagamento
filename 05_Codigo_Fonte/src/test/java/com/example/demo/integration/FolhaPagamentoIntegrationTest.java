package com.example.demo.integration;

import com.example.demo.repositorio.ColaboradorRepositorio;
import com.example.demo.repositorio.FolhaProcessadaRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
class FolhaPagamentoIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private ColaboradorRepositorio colaboradorRepositorio;

    @Autowired
    private FolhaProcessadaRepositorio folhaProcessadaRepositorio;

    @BeforeEach
    void prepararAmbiente() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        folhaProcessadaRepositorio.deleteAll();
        colaboradorRepositorio.deleteAll();
    }

    @Test
    @DisplayName("Deve validar persistencia (CRUD), calculo polimorfico, idempotencia e relatorios no PostgreSQL isolado")
    void deveExecutarFluxoCompletoDeIntegracaoComPostgreSQL() throws Exception {
        String padraoJson = "{\"tipo\":\"Padrao\",\"matricula\":\"501\",\"nome\":\"Carla\",\"salarioBase\":3000.00}";
        String comissionadoJson = "{\"tipo\":\"Comissionado\",\"matricula\":\"502\",\"nome\":\"Bruno\",\"salarioBase\":2000.00,\"valorVendas\":10000.00,\"percentualComissao\":5.00}";
        String producaoJson = "{\"tipo\":\"Producao\",\"matricula\":\"503\",\"nome\":\"Ana\",\"salarioBase\":1500.00,\"quantidadeProduzida\":100,\"valorPorUnidade\":8.50}";

        mockMvc.perform(post("/api/folha/colaboradores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(padraoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("501"));

        mockMvc.perform(post("/api/folha/colaboradores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comissionadoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("502"));

        mockMvc.perform(post("/api/folha/colaboradores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricula").value("503"));

        mockMvc.perform(get("/api/folha/colaboradores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // Carla: 3000.00 | Bruno: 2000 + (10000 * 5%) = 2500.00 | Ana: 1500 + (100 * 8.50) = 2350.00
        mockMvc.perform(get("/api/folha/detalhada").param("periodo", "11/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[?(@.matricula == '501')].salarioFinal").value(hasItem(3000.0)))
                .andExpect(jsonPath("$[?(@.matricula == '502')].salarioFinal").value(hasItem(2500.0)))
                .andExpect(jsonPath("$[?(@.matricula == '503')].salarioFinal").value(hasItem(2350.0)));

        assertEquals(3, folhaProcessadaRepositorio.findByPeriodoReferencia("11/2026").size());

        // Idempotencia: reprocessar nao duplica registros
        mockMvc.perform(get("/api/folha/detalhada").param("periodo", "11/2026"))
                .andExpect(status().isOk());
        assertEquals(3, folhaProcessadaRepositorio.findByPeriodoReferencia("11/2026").size());

        // Resumo consolidado: 3000 + 2500 + 2350 = 7850.00
        mockMvc.perform(get("/api/folha/resumo").param("periodo", "11/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalColaboradores").value(3))
                .andExpect(jsonPath("$.valorTotal").value(7850.00));

        // Atualiza salario de 501 e remove 502
        String padraoAtualizadoJson = "{\"tipo\":\"Padrao\",\"matricula\":\"501\",\"nome\":\"Carla Silva\",\"salarioBase\":3500.00}";
        mockMvc.perform(put("/api/folha/colaboradores/501")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(padraoAtualizadoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carla Silva"))
                .andExpect(jsonPath("$.salarioBase").value(3500.00));

        mockMvc.perform(delete("/api/folha/colaboradores/502"))
                .andExpect(status().isNoContent());

        assertEquals(2, colaboradorRepositorio.count());

        // REGRESSAO HISTORICA: folha e resumo de 11/2026 devem permanecer identicos ao snapshot original
        mockMvc.perform(get("/api/folha/detalhada").param("periodo", "11/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[?(@.matricula == '501')].nome").value(hasItem("Carla")))
                .andExpect(jsonPath("$[?(@.matricula == '501')].salarioBase").value(hasItem(3000.0)))
                .andExpect(jsonPath("$[?(@.matricula == '501')].salarioFinal").value(hasItem(3000.0)))
                .andExpect(jsonPath("$[?(@.matricula == '502')].salarioFinal").value(hasItem(2500.0)));

        mockMvc.perform(get("/api/folha/resumo").param("periodo", "11/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalColaboradores").value(3))
                .andExpect(jsonPath("$.valorTotal").value(7850.00));
    }

    @Test
    @DisplayName("Deve rejeitar payloads invalidos diretamente na API com HTTP 400")
    void deveRejeitarPayloadsInvalidosNaApi() throws Exception {
        String nomeVazioJson = "{\"tipo\":\"Padrao\",\"matricula\":\"601\",\"nome\":\"   \",\"salarioBase\":2000.00}";
        mockMvc.perform(post("/api/folha/colaboradores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nomeVazioJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nome").exists());

        String salarioNegativoJson = "{\"tipo\":\"Padrao\",\"matricula\":\"602\",\"nome\":\"Carlos\",\"salarioBase\":-150.00}";
        mockMvc.perform(post("/api/folha/colaboradores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(salarioNegativoJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.salarioBase").exists());

        String comissaoNegativaJson = "{\"tipo\":\"Comissionado\",\"matricula\":\"603\",\"nome\":\"Lia\",\"salarioBase\":1500.00,\"valorVendas\":1000.00,\"percentualComissao\":-5.00}";
        mockMvc.perform(post("/api/folha/colaboradores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(comissaoNegativaJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.percentualComissao").exists());

        String producaoNegativaJson = "{\"tipo\":\"Producao\",\"matricula\":\"604\",\"nome\":\"Rui\",\"salarioBase\":1500.00,\"quantidadeProduzida\":-10,\"valorPorUnidade\":5.00}";
        mockMvc.perform(put("/api/folha/colaboradores/604")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoNegativaJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.quantidadeProduzida").exists());
    }
}