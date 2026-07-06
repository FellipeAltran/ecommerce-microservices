package br.edu.utfpr.gerenciador;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.Optional;

@Component
public class GerenciadorListener {

    private static final Logger logger = LoggerFactory.getLogger(GerenciadorListener.class);

    @Autowired
    private PedidoRepository pedidoRepository;

    @RabbitListener(queues = RabbitMQConfig.FILA_PAGAMENTO_DLQ)
    public void processarErroPagamento(Map<String, Object> pedido) {
        logger.error("Recebido erro de pagamento da DLQ");
        atualizarStatus(pedido, "ERRO");
    }

    @RabbitListener(queues = RabbitMQConfig.FILA_COMPRA_CONCLUIDA)
    public void processarCompraConcluida(Map<String, Object> pedido) {
        logger.info("Recebido evento de compra concluída");
        atualizarStatus(pedido, "CONCLUIDO");
    }

    private void atualizarStatus(Map<String, Object> pedido, String status) {
        String pedidoId = (String) pedido.get("pedidoId");
        if (pedidoId == null) {
            logger.warn("Pedido não encontrado.");
            return;
        }

        Optional<Pedido> optional = pedidoRepository.findById(pedidoId);
        if (optional.isPresent()) {
            Pedido p = optional.get();
            p.setStatus(status);
            pedidoRepository.save(p);
            logger.info("Status do pedido {} atualizado para {}", pedidoId, status);
        } else {
            logger.warn("Pedido {} não encontrado no MongoDB", pedidoId);
        }
    }
}
