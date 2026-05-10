package br.edu.utfpr.lojaweb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/loja")
@CrossOrigin(origins = "*")
public class LojaController {

    private static final Logger logger = LoggerFactory.getLogger(LojaController.class);

    private static final String PRODUTOS_URL  = "http://localhost:8081/produtos";
    private static final String CEP_URL       = "http://localhost:8082/cep";
    private static final String EMAIL_URL     = "http://localhost:8083/email";
    private static final String PAGAMENTO_URL = "http://localhost:8084/pagamento";
    private static final String ENTREGA_URL   = "http://localhost:8085/entrega";
    private static final String FISCAL_URL    = "http://localhost:8086/fiscal";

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
        logger.info("Buscando endereço para o CEP", cep);
        Object resposta = restTemplate.getForObject(CEP_URL + "/" + cep, Object.class);
        logger.info("Endereço recebido", cep);
        return resposta;
    }

    @PostMapping("/comprar")
    public String comprar(@RequestBody Map<String, Object> pedido) {
        logger.info("Compra confirmada pelo usuário");

        logger.info("Enviando e-mail de confirmação da compra");
        restTemplate.postForObject(EMAIL_URL + "/confirmacao", pedido, String.class);
        logger.info("E-mail de confirmação enviado");

        logger.info("Realizando transação de pagamento");
        restTemplate.postForObject(PAGAMENTO_URL + "/processar", pedido, String.class);
        logger.info("Transação de pagamento processada");

        logger.info("Enviando e-mail com resultado do pagamento");
        restTemplate.postForObject(EMAIL_URL + "/resultado-pagamento", pedido, String.class);
        logger.info("E-mail de resultado de pagamento enviado");

        logger.info("Gerando nota fiscal e baixando estoque");
        restTemplate.postForObject(FISCAL_URL + "/gerar", pedido, String.class);
        restTemplate.postForObject(PRODUTOS_URL + "/baixar-estoque", pedido, String.class);
        logger.info("Nota fiscal gerada e estoque baixado");

        logger.info("Enviando e-mail com nota fiscal");
        restTemplate.postForObject(EMAIL_URL + "/nota-fiscal", pedido, String.class);
        logger.info("E-mail com nota fiscal enviado");

        logger.info("Disponibilizando produtos para entrega");
        restTemplate.postForObject(ENTREGA_URL + "/disponibilizar", pedido, String.class);
        logger.info("Produtos disponibilizados para entrega");

        logger.info("Enviando e-mail com dados da entrega");
        restTemplate.postForObject(EMAIL_URL + "/dados-entrega", pedido, String.class);
        logger.info("E-mail com dados de entrega enviado");

        logger.info("Concluído com sucesso.");
        return "Compra realizada com sucesso!";
    }
}
