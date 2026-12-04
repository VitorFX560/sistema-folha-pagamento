package com.example.demo.dominio;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonSubTypes;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipo")
@JsonSubTypes({
    @JsonSubTypes.Type(value = ColaboradorPadrao.class, name = "Padrao"),
    @JsonSubTypes.Type(value = ColaboradorComissionado.class, name = "Comissionado"),
    @JsonSubTypes.Type(value = ColaboradorProducao.class, name = "Producao")
})
public abstract class Colaborador {

    @Id
    @NotBlank(message = "A matrícula é obrigatória.")
    @Column(unique = true, nullable = false)
    private String matricula;

    @NotBlank(message = "O nome é obrigatório.")
    @Column(nullable = false)
    private String nome;

    @NotNull(message = "O salário base é obrigatório.")
    @PositiveOrZero(message = "O salário base não pode ser negativo.")
    @Column(nullable = false)
    private BigDecimal salarioBase;

    // GETTERS E SETTERS

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getSalarioBase() {
        return salarioBase;
    }

    public void setSalarioBase(BigDecimal salarioBase) {
        this.salarioBase = salarioBase;
    }

    // MÉTODO ABSTRATO DE CÁLCULO

    public abstract BigDecimal calcularSalarioFinal();
}