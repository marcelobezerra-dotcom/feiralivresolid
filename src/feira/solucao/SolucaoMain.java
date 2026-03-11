package feira.solucao;

import feira.solucao.domain.Produto;
import feira.solucao.domain.Pedido;
import feira.solucao.desconto.*;
import feira.solucao.pagamento.*;
import feira.solucao.repository.*;
import feira.solucao.cupom.*;
import feira.solucao.notificacao.*;
import feira.solucao.relatorio.*;
import feira.solucao.entrega.*;
import feira.solucao.service.*;

import java.util.Arrays;

public class SolucaoMain {
    public static void main(String[] args) {
        // Exemplo de uso da solução refatorada
        Produto tomate = new Produto("Tomate", 8.0);
        Produto cenoura = new Produto("Cenoura", 6.5);

        Pedido pedido = new Pedido("Maria da Feira");
        pedido.adicionarItem(tomate, 2);
        pedido.adicionarItem(cenoura, 3);

        CalculadoraTotalService calculadoraTotal = new CalculadoraTotalService();
        double totalBruto = calculadoraTotal.calcularTotal(pedido);

        CalculadoraDesconto calculadoraDesconto = new CalculadoraDesconto(Arrays.asList(
                new SemDesconto(),
                new DescontoClienteFiel(),
                new DescontoQueimaEstoque(),
                new DescontoDomingo()
        ));
        double totalLiquido = calculadoraDesconto.aplicar("CLIENTE_FIEL", totalBruto);

        ServicoPagamento servicoPagamento = new ServicoPagamento(Arrays.asList(
                new PagamentoPix(),
                new PagamentoCartao(),
                new PagamentoBoleto()
        ));
        servicoPagamento.pagar("PIX", totalLiquido);

        PedidoRepository repository = new PedidoRepositoryMemoria();
        repository.salvar(pedido);

        ImpressoraCupom impressora = new ImpressoraTermica();
        impressora.imprimir(pedido, totalLiquido);

        NotificadorPedido notificador = new NotificadorWhatsApp();
        notificador.notificarFinalizacao("85999990000", totalLiquido);

        ExportadorRelatorioPedido exportador = new ExportadorCsvPedido();
        String csv = exportador.exportar(pedido, totalLiquido);
        System.out.println(csv);

        CalculadoraPrazoEntrega entregaNormal = new EntregaNormal();
        CalculadoraPrazoEntrega entregaExpressa = new EntregaExpressa();
        System.out.println("Prazo normal (30km): " + entregaNormal.calcularPrazoDias(30) + " dia(s)");
        System.out.println("Prazo expresso (30km): " + entregaExpressa.calcularPrazoDias(30) + " dia(s)");
    }
}
