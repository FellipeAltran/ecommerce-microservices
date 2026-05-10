package br.edu.utfpr.fiscal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/fiscal")
@CrossOrigin(origins = "*")
public class FiscalController {

    private static final Logger logger = LoggerFactory.getLogger(FiscalController.class);

    @PostMapping("/gerar")
    public void gerarNotaFiscal(@RequestBody Map<String, Object> pedido) {
        logger.info("Gerando nota fiscal", pedido);
    }
}
