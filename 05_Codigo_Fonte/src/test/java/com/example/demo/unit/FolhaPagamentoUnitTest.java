package com.example.demo.unit;

import com.example.demo.dominio.Colaborador;
import com.example.demo.dominio.ColaboradorComissionado;
import com.example.demo.dominio.ColaboradorPadrao;
import com.example.demo.dominio.ColaboradorProducao;
import com.example.demo.dominio.FolhaProcessada;
import com.example.demo.dto.RelatorioFolhaIndividual;
import com.example.demo.dto.RelatorioResumoFolha;
import com.example.demo.repositorio.ColaboradorRepositorio;
import com.example.demo.repositorio.FolhaProcessadaRepositorio;
import com.example.demo.service.FolhaPagamentoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FolhaPagamentoUnitTest {

    @Mock
    private ColaboradorRepositorio colaboradorRepositorio;

    @Mock
    private FolhaProcessadaRepositorio folhaProcessadaRepositorio;

    @InjectMocks
    private FolhaPagamentoService folhaPagamentoService;

    @Test
    @DisplayName("ColaboradorPadrao deve retornar exatamente o salarioBase")
    void deveCalcularSalarioColaboradorPadrao() {
        ColaboradorPadrao padrao = new ColaboradorPadrao();
        padrao.setMatricula("001");
        padrao.setNome("Ana");
        padrao.setSalarioBase(new BigDecimal("3000.00"));

        assertEquals(new BigDecimal("3000.00"), padrao.calcularSalarioFinal());
    }

    @Test
    @DisplayName("ColaboradorComissionado deve somar salarioBase e comissao com escala 2")
    void deveCalcularSalarioColaboradorComissionado() {
        ColaboradorComissionado comissionado = new ColaboradorComissionado();
        comissionado.setMatricula("002");
        comissionado.setNome("Bruno");
        comissionado.setSalarioBase(new BigDecimal("2000.00"));
        comissionado.setValorVendas(new BigDecimal("10000.00"));
        comissionado.setPercentualComissao(new BigDecimal("10"));

        assertEquals(new BigDecimal("3000.00"), comissionado.calcularSalarioFinal());
    }

    @Test
    @DisplayName("ColaboradorProducao deve somar salarioBase e produtividade com escala 2")
    void deveCalcularSalarioColaboradorProducao() {
        ColaboradorProducao producao = new ColaboradorProducao();
        producao.setMatricula("003");
        producao.setNome("Carla");
        producao.setSalarioBase(new BigDecimal("1500.00"));
        producao.setQuantidadeProduzida(50);
        producao.setValorPorUnidade(new BigDecimal("12.50"));

        assertEquals(new BigDecimal("2125.00"), producao.calcularSalarioFinal());
    }

    @Test
    @DisplayName("Service deve salvar, listar e excluir colaborador delegando ao repositorio")
    void deveGerenciarColaboradorNoService() {
        ColaboradorPadrao colab = new ColaboradorPadrao();
        colab.setMatricula("100");
        colab.setNome("Diego");
        colab.setSalarioBase(new BigDecimal("2500.00"));

        when(colaboradorRepositorio.save(colab)).thenReturn(colab);
        when(colaboradorRepositorio.findAll()).thenReturn(List.of(colab));

        Colaborador salvo = folhaPagamentoService.salvarColaborador(colab);
        List<Colaborador> lista = folhaPagamentoService.listarColaboradores();
        folhaPagamentoService.excluirColaborador("100");

        assertEquals("100", salvo.getMatricula());
        assertEquals(1, lista.size());
        verify(colaboradorRepositorio, times(1)).save(colab);
        verify(colaboradorRepositorio, times(1)).findAll();
        verify(colaboradorRepositorio, times(1)).deleteById("100");
    }

    @Test
    @DisplayName("Service deve gravar historico quando folha do periodo ainda nao existe")
    void deveGerarFolhaESalvarHistoricoQuandoNaoExiste() {
        ColaboradorPadrao colab = new ColaboradorPadrao();
        colab.setMatricula("200");
        colab.setNome("Elena");
        colab.setSalarioBase(new BigDecimal("4000.00"));

        when(colaboradorRepositorio.findAll()).thenReturn(List.of(colab));
        when(folhaProcessadaRepositorio.findByPeriodoReferencia("2026-11")).thenReturn(Collections.emptyList());

        List<RelatorioFolhaIndividual> relatorio = folhaPagamentoService.gerarFolhaDePagamento("2026-11");

        assertEquals(1, relatorio.size());
        assertEquals("200", relatorio.get(0).getMatricula());
        assertEquals(new BigDecimal("4000.00"), relatorio.get(0).getSalarioFinal());
        verify(folhaProcessadaRepositorio, times(1)).save(any(FolhaProcessada.class));
    }

    @Test
    @DisplayName("Service deve retornar snapshot e ignorar gravacao se folha do periodo ja existe")
    void deveNaoDuplicarFolhaQuandoJaExisteNoPeriodo() {
        FolhaProcessada snapshot = new FolhaProcessada();
        snapshot.setPeriodoReferencia("2026-11");
        snapshot.setMatriculaColaborador("201");
        snapshot.setNomeColaborador("Fabio");
        snapshot.setTipoColaborador("ColaboradorPadrao");
        snapshot.setSalarioBase(new BigDecimal("3500.00"));
        snapshot.setSalarioFinal(new BigDecimal("3500.00"));

        when(folhaProcessadaRepositorio.findByPeriodoReferencia("2026-11"))
                .thenReturn(List.of(snapshot));

        List<RelatorioFolhaIndividual> relatorio = folhaPagamentoService.gerarFolhaDePagamento("2026-11");

        assertEquals(1, relatorio.size());
        assertEquals("201", relatorio.get(0).getMatricula());
        assertEquals(new BigDecimal("3500.00"), relatorio.get(0).getSalarioFinal());
        verify(folhaProcessadaRepositorio, never()).save(any(FolhaProcessada.class));
        verify(colaboradorRepositorio, never()).findAll();
    }

    @Test
    @DisplayName("Service deve emitir resumo da folha para o periodo sem erro")
    void deveEmitirResumoDaFolha() {
        ColaboradorPadrao padrao = new ColaboradorPadrao();
        padrao.setSalarioBase(new BigDecimal("2000.00"));

        ColaboradorComissionado comissionado = new ColaboradorComissionado();
        comissionado.setSalarioBase(new BigDecimal("1000.00"));
        comissionado.setValorVendas(new BigDecimal("5000.00"));
        comissionado.setPercentualComissao(new BigDecimal("10"));

        when(colaboradorRepositorio.findAll()).thenReturn(List.of(padrao, comissionado));

        RelatorioResumoFolha resumo = folhaPagamentoService.emitirResumoDaFolha("2026-11");

        assertNotNull(resumo);
        assertEquals("2026-11", resumo.getPeriodoReferencia());
    }

    @Test
    @DisplayName("RelatorioFolhaIndividual deve suportar construtor padrao e acesso aos atributos")
    void deveInstanciarRelatorioFolhaIndividualComConstrutorPadrao() {
        RelatorioFolhaIndividual dto = new RelatorioFolhaIndividual();
        dto.setMatricula("300");
        dto.setNome("Gabi");
        dto.setTipoColaborador("ColaboradorPadrao");
        dto.setSalarioBase(new BigDecimal("2200.00"));
        dto.setSalarioFinal(new BigDecimal("2200.00"));

        assertEquals("300", dto.getMatricula());
        assertEquals("Gabi", dto.getNome());
        assertEquals("ColaboradorPadrao", dto.getTipoColaborador());
        assertEquals(new BigDecimal("2200.00"), dto.getSalarioBase());
        assertEquals(new BigDecimal("2200.00"), dto.getSalarioFinal());
    }
}