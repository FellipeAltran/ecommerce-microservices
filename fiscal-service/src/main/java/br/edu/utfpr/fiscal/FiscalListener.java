package br.edu.utfpr.fiscal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class FiscalListener {

    private static final Logger logger = LoggerFactory.getLogger(FiscalListener.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.FILA_FISCAL)
    public void processarFiscal(Map<String, Object> evento) {
        logger.info("Recebido evento fiscal");
        logger.info("Gerando nota fiscal para o pedido");

        logger.info("Publicando e-mail com nota fiscal em fila.email");
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_EMAIL, criarEvento("nota-fiscal"));
    }

    private Map<String, Object> criarEvento(String tipo) {
        Map<String, Object> evento = new HashMap<>();
        evento.put("tipoEvento", tipo);
        return evento;
    }
}
