package br.edu.utfpr.entrega;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EntregaListener {

    private static final Logger logger = LoggerFactory.getLogger(EntregaListener.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.FILA_ENTREGA)
    public void processarEntrega(Map<String, Object> evento) {
        logger.info("Recebido evento de entrega");
        logger.info("Disponibilizando produtos para entrega");

        logger.info("Publicando e-mail com dados da entrega em fila.email");
        Map<String, Object> eventoEmail = new HashMap<>(evento);
        eventoEmail.put("tipoEvento", "dados-entrega");
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_EMAIL, eventoEmail);
    }
}
