package br.com.checkout.frete.legado;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TransportadoraExpressaClient {

    public Map<String, Object> calcularFrete(String cepDestinoSemHifen, int pesoGramas) {
        // ===== BLOCO 1: simula_resposta_api (centavos e prazo string) =====
        if (cepDestinoSemHifen.startsWith("6") || cepDestinoSemHifen.startsWith("7")) {
            return Map.of("status", "SEM_COBERTURA");
        }
        long valorCentavos = 2200 + (pesoGramas / 1000L) * 350;
        return Map.of(
                "status", "OK",
                "valor_centavos", valorCentavos,
                "prazo", "5 dias uteis"
        );
    }
}
