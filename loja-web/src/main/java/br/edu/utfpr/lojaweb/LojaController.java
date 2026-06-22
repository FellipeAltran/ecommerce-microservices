package br.edu.utfpr.lojaweb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/loja")
@CrossOrigin(origins = "*")
public class LojaController {

    private static final Logger logger = LoggerFactory.getLogger(LojaController.class);

    private static final String PRODUTOS_URL = "http://localhost:8081/produtos";
    private static final String CEP_URL = "http://localhost:8082/cep";

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping("/catalogo")
    public Object catalogo() {
        logger.info("Solicitando catálogo de produtos");
        Object resposta = restTemplate.getForObject(PRODUTOS_URL + "/catalogo", Object.class);
        logger.info("Catálogo recebido");
        return resposta;
    }

    @GetMapping("/endereco/{cep}")
    public Object buscarEndereco(@PathVariable String cep) {
        logger.info("Buscando endereço para o CEP {}", cep);
        Object resposta = restTemplate.getForObject(CEP_URL + "/" + cep, Object.class);
        logger.info("Endereço recebido para o CEP {}", cep);
        return resposta;
    }

    @PostMapping("/comprar")
    public String comprar(@RequestBody Map<String, Object> pedido) {
        logger.info("Compra confirmada pelo usuário");

        Map<String, Object> emailConfirmacao = new HashMap<>(pedido);
        emailConfirmacao.put("tipoEvento", "confirmacao-compra");
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_EMAIL, emailConfirmacao);
        logger.info("Email de confirmação de compra publicado na fila.email");

        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_PAGAMENTO, pedido);
        logger.info("Pedido publicado na fila.pagamento");
        return "Compra recebida! Processando pagamento";
    }
}
