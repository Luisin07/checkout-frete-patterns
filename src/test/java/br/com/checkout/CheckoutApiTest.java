package br.com.checkout;

import br.com.checkout.evento.PedidoFinalizadoEvent;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@RecordApplicationEvents
class CheckoutApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ApplicationEvents eventos;

    private static final String PEDIDO = """
            {
              "cliente": "ana@email.com",
              "cep": "01310-100",
              "frete": "%s",
              "itens": [
                {"sku": "CAM-01", "descricao": "Camiseta", "quantidade": 2, "precoUnitario": 79.90, "pesoKg": 0.3}
              ]
            }
            """;

    @Test
    void simulaFreteRetornandoOpcoesOrdenadas() throws Exception {
        mvc.perform(post("/api/fretes/simulacao").contentType(MediaType.APPLICATION_JSON).content(PEDIDO.formatted("")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].codigo").value("RETIRADA"));
    }

    @Test
    void finalizaPedidoCalculaTotalEPublicaEvento() throws Exception {
        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO.formatted("SEDEX")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(159.80))
                .andExpect(jsonPath("$.frete.valor").value(32.20))
                .andExpect(jsonPath("$.total").value(192.00));

        assertThat(eventos.stream(PedidoFinalizadoEvent.class)).hasSize(1);
    }

    @Test
    void consultaPedidoFinalizado() throws Exception {
        String resposta = mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO.formatted("PAC")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(resposta, "$.id");

        mvc.perform(get("/api/pedidos/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.frete.codigo").value("PAC"));
    }

    @Test
    void freteInexistenteRetorna422() throws Exception {
        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content(PEDIDO.formatted("DRONE")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Modalidade de frete inexistente: DRONE"));
    }

    @Test
    void payloadInvalidoRetorna400() throws Exception {
        mvc.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON).content("{\"cliente\": \"\", \"cep\": \"01310-100\", \"itens\": []}"))
                .andExpect(status().isBadRequest());
    }
}
