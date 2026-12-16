package br.com.checkout.frete;

import br.com.checkout.domain.CotacaoFrete;
import br.com.checkout.domain.Pedido;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class TabelaCorreios implements FreteStrategy {

    private static final BigDecimal FATOR_FORA_SP = new BigDecimal("1.40");

    protected abstract String servico();

    protected abstract BigDecimal valorBase();

    protected abstract BigDecimal valorPorKg();

    protected abstract int prazoBaseDias();

    @Override
    public boolean atende(Pedido pedido) {
        return true;
    }

    @Override
    public CotacaoFrete cotar(Pedido pedido) {
        // ===== BLOCO 1: calcula_valor_tabela (base + peso) =====
        BigDecimal valor = valorBase().add(valorPorKg().multiply(pedido.getPesoTotalKg()));
        int prazo = prazoBaseDias();

        // ===== BLOCO 2: aplica_regiao (fora de SP custa mais) =====
        if (!RegiaoCep.isEstadoSaoPaulo(pedido.getCepNumerico())) {
            valor = valor.multiply(FATOR_FORA_SP);
            prazo += 2;
        }

        return new CotacaoFrete(codigo(), servico(), valor.setScale(2, RoundingMode.HALF_UP), prazo);
    }
}
