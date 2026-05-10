package br.edu.utfpr.cep;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/cep")
@CrossOrigin(origins = "*")
public class CepController {

    private static final Logger logger = LoggerFactory.getLogger(CepController.class);

    @GetMapping("/{cep}")
    public Map<String, String> buscarCep(@PathVariable String cep) {
        logger.info("Retornando endereço", cep);
        return Map.of(
            "cep",         cep,
            "logradouro",  "Rua das Flores",
            "bairro",      "Centro",
            "cidade",      "Toledo",
            "uf",          "PR"
        );
    }
}
