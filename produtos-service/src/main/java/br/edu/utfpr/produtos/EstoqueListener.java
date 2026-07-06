package br.edu.utfpr.produtos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EstoqueListener {

    private static final Logger logger = LoggerFactory.getLogger(EstoqueListener.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.FILA_ESTOQUE)
    public void baixarEstoque(Map<String, Object> evento) {
        logger.info("Baixando estoque dos produtos do pedido");
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_COMPRA_CONCLUIDA, evento);
        logger.info("Publicado na fila.compra.concluida");
    }
}
