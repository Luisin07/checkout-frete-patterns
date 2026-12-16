package br.com.checkout.frete;

import br.com.checkout.domain.CotacaoFrete;
import br.com.checkout.domain.Pedido;
import br.com.checkout.domain.RegraNegocioException;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FreteService {

    private final Map<String, FreteStrategy> estrategias;

    public FreteService(List<FreteStrategy> estrategias) {
        // ===== BLOCO 1: indexa_estrategias_por_codigo (Spring injeta todas) =====
        this.estrategias = estrategias.stream()
                .collect(Collectors.toMap(FreteStrategy::codigo, Function.identity()));
    }

    public List<CotacaoFrete> cotarTodos(Pedido pedido) {
        return estrategias.values().stream()
                .filter(estrategia -> estrategia.atende(pedido))
                .map(estrategia -> estrategia.cotar(pedido))
                .sorted(Comparator.comparing(CotacaoFrete::valor))
                .toList();
    }

    public CotacaoFrete cotar(Pedido pedido, String codigo) {
        // ===== BLOCO 2: resolve_estrategia_escolhida =====
        FreteStrategy estrategia = estrategias.get(codigo == null ? "" : codigo.toUpperCase());
        if (estrategia == null) {
            throw new RegraNegocioException("Modalidade de frete inexistente: " + codigo);
        }
        if (!estrategia.atende(pedido)) {
            throw new RegraNegocioException("Modalidade " + estrategia.codigo() + " não atende o CEP " + pedido.getCep());
        }
        return estrategia.cotar(pedido);
    }
}
