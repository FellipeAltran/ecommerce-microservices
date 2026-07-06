package br.edu.utfpr.gerenciador;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    public static final String FILA_PAGAMENTO = "fila.pagamento";
    public static final String FILA_EMAIL = "fila.email";
    public static final String FILA_PAGAMENTO_DLQ = "fila.pagamento.dlq";
    public static final String FILA_COMPRA_CONCLUIDA = "fila.compra.concluida";
    public static final String EXCHANGE_DLQ = "exchange.dlq";

    @Bean
    public Queue filaPagamento() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", EXCHANGE_DLQ);
        args.put("x-dead-letter-routing-key", FILA_PAGAMENTO_DLQ);
        return new Queue(FILA_PAGAMENTO, true, false, false, args);
    }

    @Bean
    public DirectExchange exchangeDlq() {
        return new DirectExchange(EXCHANGE_DLQ);
    }

    @Bean
    public Queue filaPagamentoDlq() {
        return new Queue(FILA_PAGAMENTO_DLQ, true);
    }

    @Bean
    public Queue filaEmail() {
        return new Queue(FILA_EMAIL, true);
    }

    @Bean
    public Binding bindingDlq(Queue filaPagamentoDlq, DirectExchange exchangeDlq) {
        return BindingBuilder.bind(filaPagamentoDlq).to(exchangeDlq).with(FILA_PAGAMENTO_DLQ);
    }

    @Bean
    public Queue filaCompraConcluida() {
        return new Queue(FILA_COMPRA_CONCLUIDA, true);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
