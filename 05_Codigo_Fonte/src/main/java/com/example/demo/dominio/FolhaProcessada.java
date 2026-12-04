package com.example.demo.dominio;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
public class FolhaProcessada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String periodoReferencia;

    @Column(nullable = false)
    private String matriculaColaborador;

    @Column(nullable = false)
    private String nomeColaborador;

    @Column(nullable = false)
    private String tipoColaborador;

    @Column(nullable = false)
    private BigDecimal salarioBase;

    private BigDecimal valorVendas;

    private BigDecimal percentualComissao;

    private Integer quantidadeProduzida;

    private BigDecimal valorPorUnidade;

    @Column(nullable = false)
    private BigDecimal salarioFinal;

    private LocalDateTime dataProcessamento = LocalDateTime.now();
}