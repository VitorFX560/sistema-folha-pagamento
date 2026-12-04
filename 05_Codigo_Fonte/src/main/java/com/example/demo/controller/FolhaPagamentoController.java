package com.example.demo.controller;

import com.example.demo.dominio.Colaborador;
import com.example.demo.dto.RelatorioFolhaIndividual;
import com.example.demo.dto.RelatorioResumoFolha;
import com.example.demo.service.FolhaPagamentoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/folha")
@CrossOrigin(origins = "*")
public class FolhaPagamentoController {

    @Autowired
    private FolhaPagamentoService service;

    @PostMapping("/colaboradores")
    public ResponseEntity<Colaborador> salvarColaborador(@Valid @RequestBody Colaborador colaborador) {
        return ResponseEntity.ok(service.salvarColaborador(colaborador));
    }

    @GetMapping("/colaboradores")
    public ResponseEntity<List<Colaborador>> listarColaboradores() {
        return ResponseEntity.ok(service.listarColaboradores());
    }

    // Rota para Atualizar os dados de um colaborador (PUT)
    @PutMapping("/colaboradores/{matricula}")
    public ResponseEntity<Colaborador> atualizarColaborador(
            @PathVariable String matricula,
            @Valid @RequestBody Colaborador colaboradorAtualizado) {
        return ResponseEntity.ok(service.atualizarColaborador(matricula, colaboradorAtualizado));
    }

    // Rota para Excluir um colaborador (DELETE)
    @DeleteMapping("/colaboradores/{matricula}")
    public ResponseEntity<Void> excluirColaborador(@PathVariable String matricula) {
        service.excluirColaborador(matricula);
        return ResponseEntity.noContent().build();
    }

    // PROCESSAMENTO DA FOLHA COM PERÍODO

    @GetMapping("/detalhada")
    public ResponseEntity<List<RelatorioFolhaIndividual>> gerarFolha(
            @RequestParam(name = "periodo") String periodoReferencia) {
        return ResponseEntity.ok(service.gerarFolhaDePagamento(periodoReferencia));
    }

    @GetMapping("/resumo")
    public ResponseEntity<RelatorioResumoFolha> emitirResumo(
            @RequestParam(name = "periodo") String periodoReferencia) {
        return ResponseEntity.ok(service.emitirResumoDaFolha(periodoReferencia));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity tratarErrosDeValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro ->
                erros.put(erro.getField(), erro.getDefaultMessage())
        );
        return ResponseEntity.badRequest().body(erros);
    }
}