package br.edu.utfpr.entrega;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/entrega")
@CrossOrigin(origins = "*")
public class EntregaController {

    private static final Logger logger = LoggerFactory.getLogger(EntregaController.class);

    @PostMapping("/disponibilizar")
    public void disponibilizarEntrega(@RequestBody Map<String, Object> pedido) {
        logger.info("Disponibilizando produtos para entrega", pedido);
    }
}
