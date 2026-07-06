package br.edu.utfpr.lojaweb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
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
    private MongoTemplate mongoTemplate;

    @Autowired
    private RestTemplate restTemplate;

    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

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
        logger.info("Compra confirmada pelo usuário. Salvando pedido no MongoDB...");

        Map<String, Object> documento = new HashMap<>();
        documento.put("status", "PENDENTE");
        documento.put("dados", pedido);

        mongoTemplate.save(documento, "pedidos");
        logger.info("Pedido salvo no MongoDB com status PENDENTE");

        return "Compra recebida! Processando pagamento...";
    }
}