package feira.solucao.service;

import feira.solucao.domain.Pedido;

public class CalculadoraTotalService {
    public double calcularTotal(Pedido pedido) {
        if (pedido == null || pedido.vazio()) {
            throw new IllegalArgumentException("Pedido vazio ou nulo");
        }
        return pedido.totalBruto();
    }
}
