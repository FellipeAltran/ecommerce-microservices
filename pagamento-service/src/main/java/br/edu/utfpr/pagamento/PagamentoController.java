package br.edu.utfpr.pagamento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/pagamento")
@CrossOrigin(origins = "*")
public class PagamentoController {

    private static final Logger logger = LoggerFactory.getLogger(PagamentoController.class);

    @PostMapping("/processar")
    public void processarPagamento(@RequestBody Map<String, Object> pedido) {
        logger.info("Efetuando transação de pagamento", pedido);
    }
}
