package com.example.demo.service;

import com.example.demo.dominio.Colaborador;
import com.example.demo.dominio.ColaboradorComissionado;
import com.example.demo.dominio.ColaboradorProducao;
import com.example.demo.dominio.FolhaProcessada;
import com.example.demo.dto.RelatorioFolhaIndividual;
import com.example.demo.dto.RelatorioResumoFolha;
import com.example.demo.repositorio.ColaboradorRepositorio;
import com.example.demo.repositorio.FolhaProcessadaRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FolhaPagamentoService {

    @Autowired
    private ColaboradorRepositorio repositorio;

    @Autowired
    private FolhaProcessadaRepositorio folhaRepositorio;

    public Colaborador salvarColaborador(Colaborador colaborador) {
        return repositorio.save(colaborador);
    }

    @Transactional
    public Colaborador atualizarColaborador(String matricula, Colaborador colaboradorAtualizado) {
        colaboradorAtualizado.setMatricula(matricula);

        repositorio.findById(matricula).ifPresent(existente -> {
            if (!existente.getClass().equals(colaboradorAtualizado.getClass())) {
                repositorio.deleteById(matricula);
                repositorio.flush();
            }
        });

        return repositorio.save(colaboradorAtualizado);
    }

    public List<Colaborador> listarColaboradores() {
        return repositorio.findAll();
    }

    public void excluirColaborador(String matricula) {
        repositorio.deleteById(matricula);
    }

    public List<RelatorioFolhaIndividual> gerarFolhaDePagamento(String periodoReferencia) {
        List<FolhaProcessada> folhaExistente = folhaRepositorio.findByPeriodoReferencia(periodoReferencia);

        if (folhaExistente.isEmpty()) {
            List<Colaborador> colaboradores = repositorio.findAll();
            List<FolhaProcessada> novosRegistros = new ArrayList<>();

            for (Colaborador c : colaboradores) {
                FolhaProcessada registro = new FolhaProcessada();
                registro.setPeriodoReferencia(periodoReferencia);
                registro.setMatriculaColaborador(c.getMatricula());
                registro.setNomeColaborador(c.getNome());
                registro.setTipoColaborador(c.getClass().getSimpleName());
                registro.setSalarioBase(c.getSalarioBase());
                registro.setSalarioFinal(c.calcularSalarioFinal());
                registro.setDataProcessamento(LocalDateTime.now());

                if (c instanceof ColaboradorComissionado comissionado) {
                    registro.setValorVendas(comissionado.getValorVendas());
                    registro.setPercentualComissao(comissionado.getPercentualComissao());
                } else if (c instanceof ColaboradorProducao producao) {
                    registro.setQuantidadeProduzida(producao.getQuantidadeProduzida());
                    registro.setValorPorUnidade(producao.getValorPorUnidade());
                }

                folhaRepositorio.save(registro);
                novosRegistros.add(registro);
            }

            folhaExistente = novosRegistros;
        }

        return folhaExistente.stream()
                .map(reg -> new RelatorioFolhaIndividual(
                        reg.getMatriculaColaborador(),
                        reg.getNomeColaborador(),
                        reg.getTipoColaborador(),
                        reg.getSalarioBase(),
                        reg.getSalarioFinal()
                ))
                .collect(Collectors.toList());
    }

    public RelatorioResumoFolha emitirResumoDaFolha(String periodoReferencia) {
        List<FolhaProcessada> folhaExistente = folhaRepositorio.findByPeriodoReferencia(periodoReferencia);

        int totalColaboradores;
        BigDecimal totalFolha;

        if (!folhaExistente.isEmpty()) {
            totalColaboradores = folhaExistente.size();
            totalFolha = folhaExistente.stream()
                    .map(FolhaProcessada::getSalarioFinal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            List<Colaborador> colaboradores = repositorio.findAll();
            totalColaboradores = colaboradores.size();
            totalFolha = colaboradores.stream()
                    .map(Colaborador::calcularSalarioFinal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        RelatorioResumoFolha resumo = new RelatorioResumoFolha(totalColaboradores, totalFolha);
        resumo.setPeriodoReferencia(periodoReferencia);
        return resumo;
    }
}