package br.com.checkout.frete;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CorreiosPacStrategy extends TabelaCorreios {

    @Override
    public String codigo() {
        return "PAC";
    }

    @Override
    protected String servico() {
        return "Correios PAC";
    }

    @Override
    protected BigDecimal valorBase() {
        return new BigDecimal("18.00");
    }

    @Override
    protected BigDecimal valorPorKg() {
        return new BigDecimal("4.00");
    }

    @Override
    protected int prazoBaseDias() {
        return 8;
    }
}
