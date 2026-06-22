package br.edu.utfpr.produtos;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/produtos")
@CrossOrigin(origins = "*")
public class ProdutosController {

    private static final Logger logger = LoggerFactory.getLogger(ProdutosController.class);

    private final List<Map<String, Object>> produtos;

    public ProdutosController() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = new ClassPathResource("produtos.json").getInputStream();
        this.produtos = mapper.readValue(is, new TypeReference<>() {});
        logger.info("produtos.json carregado com {} produtos", produtos.size());
    }

    @GetMapping("/catalogo")
    public List<Map<String, Object>> catalogo() {
        logger.info("Retornando catálogo de produtos");
        return produtos;
    }
}
