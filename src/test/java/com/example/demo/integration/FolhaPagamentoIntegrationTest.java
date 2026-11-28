package com.example.demo.integration;

import com.example.demo.repositorio.ColaboradorRepositorio;
import com.example.demo.repositorio.FolhaProcessadaRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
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
    @DisplayName("Deve validar persistencia (CRUD), calculo polimorfico, idempotencia e relatorios no H2")
    void deveExecutarFluxoCompletoDeIntegracaoComH2() throws Exception {
        // 1. PERSISTENCIA (POST): Cadastra os 3 tipos de colaboradores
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

        // Confirma persistencia dos 3 registros via GET
        mockMvc.perform(get("/api/folha/colaboradores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        // 2. FLUXO DE NEGOCIO & RELATORIO DETALHADO: Valida calculo polimorfico
        // Carla: 3000.00 | Bruno: 2000 + (10000 * 5%) = 2500.00 | Ana: 1500 + (100 * 8.50) = 2350.00
        mockMvc.perform(get("/api/folha/detalhada").param("periodo", "11/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].matricula").value("501"))
                .andExpect(jsonPath("$[0].salarioFinal").value(3000.00))
                .andExpect(jsonPath("$[1].matricula").value("502"))
                .andExpect(jsonPath("$[1].salarioFinal").value(2500.00))
                .andExpect(jsonPath("$[2].matricula").value("503"))
                .andExpect(jsonPath("$[2].salarioFinal").value(2350.00));

        assertEquals(3, folhaProcessadaRepositorio.findByPeriodoReferencia("11/2026").size());

        // Reprocessa o mesmo periodo para garantir que o historico nao seja duplicado
        mockMvc.perform(get("/api/folha/detalhada").param("periodo", "11/2026"))
                .andExpect(status().isOk());
        assertEquals(3, folhaProcessadaRepositorio.findByPeriodoReferencia("11/2026").size());

        // 3. RELATORIO RESUMO CONSOLIDADO: Soma total = 3000 + 2500 + 2350 = 7850.00
        mockMvc.perform(get("/api/folha/resumo").param("periodo", "11/2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalColaboradores").value(3))
                .andExpect(jsonPath("$.valorTotal").value(7850.00));

        // 4. PERSISTENCIA (PUT e DELETE): Atualiza salario e depois remove colaborador
        String padraoAtualizadoJson = "{\"tipo\":\"Padrao\",\"matricula\":\"501\",\"nome\":\"Carla Silva\",\"salarioBase\":3500.00}";
        mockMvc.perform(put("/api/folha/colaboradores/501")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(padraoAtualizadoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carla Silva"))
                .andExpect(jsonPath("$.salarioBase").value(3500.00));

        mockMvc.perform(delete("/api/folha/colaboradores/501"))
                .andExpect(status().isNoContent());

        assertEquals(2, colaboradorRepositorio.count());
    }
}