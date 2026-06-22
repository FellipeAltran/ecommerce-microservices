package br.edu.utfpr.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EmailListener {

    private static final Logger logger = LoggerFactory.getLogger(EmailListener.class);

    @RabbitListener(queues = RabbitMQConfig.FILA_EMAIL)
    public void processarEmail(Map<String, Object> evento) {
        String tipo = (String) evento.getOrDefault("tipoEvento", "desconhecido");
        logger.info("Recebido evento de e-mail. Tipo: {}", tipo);
    }
}
