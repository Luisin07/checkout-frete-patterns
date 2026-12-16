package br.com.checkout.domain;

import java.math.BigDecimal;

public record CotacaoFrete(String codigo, String servico, BigDecimal valor, int prazoDias) {
}
