package br.edu.utfpr.produtos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/produtos")
@CrossOrigin(origins = "*")
public class ProdutosController {

    private static final Logger logger = LoggerFactory.getLogger(ProdutosController.class);

    @GetMapping("/catalogo")
    public List<Map<String, Object>> catalogo() {
        logger.info("Retornando catálogo de produtos");
        return List.of(
            Map.of("id", 1, "nome", "Notebook", "preco", 3500.00),
            Map.of("id", 2, "nome", "Mouse",    "preco",   89.90),
            Map.of("id", 3, "nome", "Teclado",  "preco",  149.90)
        );
    }

    @PostMapping("/baixar-estoque")
    public void baixarEstoque(@RequestBody Map<String, Object> pedido) {
        logger.info("Baixando estoque para o pedido", pedido);
    }
}
