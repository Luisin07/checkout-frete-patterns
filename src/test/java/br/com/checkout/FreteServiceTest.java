package br.com.checkout;

import br.com.checkout.domain.CotacaoFrete;
import br.com.checkout.domain.Pedido;
import br.com.checkout.domain.RegraNegocioException;
import br.com.checkout.frete.CorreiosPacStrategy;
import br.com.checkout.frete.CorreiosSedexStrategy;
import br.com.checkout.frete.FreteService;
import br.com.checkout.frete.RetiradaLojaStrategy;
import br.com.checkout.frete.TransportadoraExpressaAdapter;
import br.com.checkout.frete.legado.TransportadoraExpressaClient;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FreteServiceTest {

    private final FreteService service = new FreteService(List.of(
            new CorreiosPacStrategy(),
            new CorreiosSedexStrategy(),
            new RetiradaLojaStrategy(),
            new TransportadoraExpressaAdapter(new TransportadoraExpressaClient())
    ));

    private Pedido pedidoPara(String cep) {
        return Pedido.builder()
                .cliente("Ana")
                .cep(cep)
                .item("CAM-01", "Camiseta", 2, new BigDecimal("79.90"), new BigDecimal("0.300"))
                .build();
    }

    @Test
    void capitalPaulistaRecebeTodasAsOpcoesOrdenadasPorPreco() {
        List<CotacaoFrete> cotacoes = service.cotarTodos(pedidoPara("01310-100"));

        assertThat(cotacoes).extracting(CotacaoFrete::codigo)
                .containsExactly("RETIRADA", "PAC", "EXPRESSA", "SEDEX");
        assertThat(cotacoes).extracting(CotacaoFrete::valor)
                .containsExactly(new BigDecimal("0.00"), new BigDecimal("20.40"),
                        new BigDecimal("22.00"), new BigDecimal("32.20"));
    }

    @Test
    void foraDeSaoPauloAplicaFatorRegionalESemRetirada() {
        List<CotacaoFrete> cotacoes = service.cotarTodos(pedidoPara("40000-000"));

        assertThat(cotacoes).extracting(CotacaoFrete::codigo).doesNotContain("RETIRADA");
        CotacaoFrete pac = service.cotar(pedidoPara("40000-000"), "pac");
        assertThat(pac.valor()).isEqualByComparingTo("28.56");
        assertThat(pac.prazoDias()).isEqualTo(10);
    }

    @Test
    void adapterConverteRespostaLegadaEmCotacao() {
        CotacaoFrete expressa = service.cotar(pedidoPara("40000-000"), "EXPRESSA");

        assertThat(expressa.valor()).isEqualByComparingTo("22.00");
        assertThat(expressa.prazoDias()).isEqualTo(5);
    }

    @Test
    void modalidadeSemCoberturaNaoApareceEFalhaSeEscolhida() {
        assertThat(service.cotarTodos(pedidoPara("69000-000")))
                .extracting(CotacaoFrete::codigo).doesNotContain("EXPRESSA");
        assertThatThrownBy(() -> service.cotar(pedidoPara("69000-000"), "EXPRESSA"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não atende");
    }

    @Test
    void modalidadeInexistenteGeraErroDeNegocio() {
        assertThatThrownBy(() -> service.cotar(pedidoPara("01310-100"), "DRONE"))
                .isInstanceOf(RegraNegocioException.class);
    }
}
