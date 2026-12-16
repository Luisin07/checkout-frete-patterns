package br.com.checkout.validacao;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class ValidacaoConfig {

    @Bean
    public ValidadorPedido cadeiaValidacao(@Value("${checkout.peso-maximo-kg:30}") BigDecimal pesoMaximoKg) {
        // ===== BLOCO 1: monta_corrente (ordem importa: barato primeiro) =====
        ValidadorPedido inicio = new CarrinhoNaoVazioValidador();
        inicio.entaoValidar(new CepValidador())
              .entaoValidar(new PesoMaximoValidador(pesoMaximoKg));
        return inicio;
    }
}
