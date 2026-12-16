package br.com.checkout.frete;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CorreiosSedexStrategy extends TabelaCorreios {

    @Override
    public String codigo() {
        return "SEDEX";
    }

    @Override
    protected String servico() {
        return "Correios SEDEX";
    }

    @Override
    protected BigDecimal valorBase() {
        return new BigDecimal("28.00");
    }

    @Override
    protected BigDecimal valorPorKg() {
        return new BigDecimal("7.00");
    }

    @Override
    protected int prazoBaseDias() {
        return 3;
    }
}
