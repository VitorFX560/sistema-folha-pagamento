package com.example.demo.dominio;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@DiscriminatorValue("COMISSIONADO")
public class ColaboradorComissionado extends Colaborador {

    @NotNull(message = "O valor de vendas é obrigatório.")
    @PositiveOrZero(message = "O valor de vendas não pode ser negativo.")
    private BigDecimal valorVendas = BigDecimal.ZERO;

    @NotNull(message = "O percentual de comissão é obrigatório.")
    @PositiveOrZero(message = "O percentual de comissão não pode ser negativo.")
    private BigDecimal percentualComissao = BigDecimal.ZERO;

    // GETTERS E SETTERS MANUAIS
    public BigDecimal getValorVendas() {
        return valorVendas;
    }

    public void setValorVendas(BigDecimal valorVendas) {
        this.valorVendas = valorVendas;
    }

    public BigDecimal getPercentualComissao() {
        return percentualComissao;
    }

    public void setPercentualComissao(BigDecimal percentualComissao) {
        this.percentualComissao = percentualComissao;
    }

    @Override
    public BigDecimal calcularSalarioFinal() {
        BigDecimal valorComissao = valorVendas
                .multiply(percentualComissao)
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
        return getSalarioBase().add(valorComissao).setScale(2, RoundingMode.HALF_UP);
    }
}