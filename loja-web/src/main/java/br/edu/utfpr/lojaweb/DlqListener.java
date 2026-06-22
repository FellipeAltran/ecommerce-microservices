package br.edu.utfpr.lojaweb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class DlqListener {

    private static final Logger logger = LoggerFactory.getLogger(DlqListener.class);
    private static final String LOG_FILE = "logs/pagamento-erros.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @RabbitListener(queues = RabbitMQConfig.FILA_PAGAMENTO_DLQ)
    public void processarErroPagamento(Map<String, Object> pedido) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String mensagem = String.format("[%s] ERRO DE PAGAMENTO - Pedido rejeitado: %s", timestamp, pedido);

        logger.error("Mensagem recebida na DLQ: {}", pedido);

        try {
            new java.io.File("logs").mkdirs();
            try (PrintWriter pw = new PrintWriter(new FileWriter(LOG_FILE, true))) {
                pw.println(mensagem);
            }
            logger.info("Erro de pagamento registrado em {}", LOG_FILE);
        } catch (IOException e) {
            logger.error("Falha ao gravar no arquivo de log da DLQ", e);
        }
    }
}
