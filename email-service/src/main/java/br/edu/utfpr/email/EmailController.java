package br.edu.utfpr.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/email")
@CrossOrigin(origins = "*")
public class EmailController {

    private static final Logger logger = LoggerFactory.getLogger(EmailController.class);

    @PostMapping("/confirmacao")
    public void enviarConfirmacao(@RequestBody Map<String, Object> pedido) {
        logger.info("Enviando e-mail de confirmação de compra", pedido);
    }

    @PostMapping("/resultado-pagamento")
    public void enviarResultadoPagamento(@RequestBody Map<String, Object> pedido) {
        logger.info("Enviando e-mail com resultado do pagamento", pedido);
    }

    @PostMapping("/nota-fiscal")
    public void enviarNotaFiscal(@RequestBody Map<String, Object> pedido) {
        logger.info("Enviando e-mail com nota fiscal", pedido);
    }

    @PostMapping("/dados-entrega")
    public void enviarDadosEntrega(@RequestBody Map<String, Object> pedido) {
        logger.info("Enviando e-mail com dados da entrega", pedido);
    }
}
