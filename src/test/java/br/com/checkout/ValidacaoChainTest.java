package br.com.checkout;

import br.com.checkout.domain.Pedido;
import br.com.checkout.domain.RegraNegocioException;
import br.com.checkout.validacao.ValidacaoConfig;
import br.com.checkout.validacao.ValidadorPedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidacaoChainTest {

    private final ValidadorPedido cadeia = new ValidacaoConfig().cadeiaValidacao(new BigDecimal("30"));

    @Test
    void pedidoValidoPassaPorTodaACorrente() {
        Pedido pedido = Pedido.builder().cliente("Ana").cep("01310-100")
                .item("CAM-01", "Camiseta", 1, new BigDecimal("79.90"), new BigDecimal("0.3"))
                .build();

        assertThatCode(() -> cadeia.validar(pedido)).doesNotThrowAnyException();
    }

    @Test
    void carrinhoVazioParaNoPrimeiroElo() {
        Pedido pedido = Pedido.builder().cliente("Ana").cep("cep-invalido").build();

        assertThatThrownBy(() -> cadeia.validar(pedido)).hasMessageContaining("vazio");
    }

    @Test
    void cepInvalidoParaNoSegundoElo() {
        Pedido pedido = Pedido.builder().cliente("Ana").cep("123")
                .item("CAM-01", "Camiseta", 1, new BigDecimal("79.90"), new BigDecimal("0.3"))
                .build();

        assertThatThrownBy(() -> cadeia.validar(pedido))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("CEP inválido");
    }

    @Test
    void pesoAcimaDoLimiteParaNoTerceiroElo() {
        Pedido pedido = Pedido.builder().cliente("Ana").cep("01310-100")
                .item("GEL-01", "Geladeira", 1, new BigDecimal("3500.00"), new BigDecimal("65"))
                .build();

        assertThatThrownBy(() -> cadeia.validar(pedido)).hasMessageContaining("excede o limite");
    }
}
