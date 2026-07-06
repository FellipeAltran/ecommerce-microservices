package br.edu.utfpr.pagamento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PagamentoListener {

    private static final Logger logger = LoggerFactory.getLogger(PagamentoListener.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.FILA_PAGAMENTO)
    public void processarPagamento(Map<String, Object> pedido) {
        logger.info("Recebido pedido da fila.pagamento: {}", pedido);

        double total = calcularTotal(pedido);

        if (total < 0) {
            logger.error("Valor total negativo detectado: {}. Enviando para DLQ.", total);
            throw new AmqpRejectAndDontRequeueException("Valor de pagamento inválido: " + total);
        }

        logger.info("Pagamento processado com sucesso. Total: R$ {}", total);

        logger.info("Publicando resultado do pagamento em fila.email");
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_EMAIL, criarEvento("resultado-pagamento", pedido));

        logger.info("Publicando em fila.fiscal");
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_FISCAL, criarEvento("gerar-nota", pedido));

        logger.info("Publicando em fila.estoque para baixar estoque");
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_ESTOQUE, criarEvento("baixar-estoque", pedido));

        logger.info("Publicando em fila.entrega");
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_ENTREGA, criarEvento("disponibilizar", pedido));
    }

    private double calcularTotal(Map<String, Object> pedido) {
        List<?> itens = (List<?>) pedido.get("itens");
        double total = 0;
        if (itens != null) {
            for (Object item : itens) {
                if (item instanceof Map<?, ?> map) {
                    Object preco = map.get("preco");
                    if (preco instanceof Number n)
                        total += n.doubleValue();
                }
            }
        }
        return total;
    }

    private Map<String, Object> criarEvento(String tipo, Map<String, Object> pedido) {
        Map<String, Object> evento = new HashMap<>(pedido);
        evento.put("tipoEvento", tipo);
        return evento;
    }
}
