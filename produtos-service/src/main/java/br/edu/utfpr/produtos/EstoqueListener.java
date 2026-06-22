package br.edu.utfpr.produtos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EstoqueListener {

    private static final Logger logger = LoggerFactory.getLogger(EstoqueListener.class);

    @RabbitListener(queues = RabbitMQConfig.FILA_ESTOQUE)
    public void baixarEstoque(Map<String, Object> evento) {
        logger.info("Recebido evento de baixa de estoque: {}", evento);
        logger.info("Baixando estoque dos produtos do pedido");
    }
}
