package br.com.checkout.validacao;

import br.com.checkout.domain.Pedido;

public abstract class ValidadorPedido {

    private ValidadorPedido proximo;

    public ValidadorPedido entaoValidar(ValidadorPedido proximo) {
        this.proximo = proximo;
        return proximo;
    }

    public final void validar(Pedido pedido) {
        // ===== BLOCO 1: executa_elo_e_repassa (falha interrompe a corrente) =====
        verificar(pedido);
        if (proximo != null) {
            proximo.validar(pedido);
        }
    }

    protected abstract void verificar(Pedido pedido);
}
