package br.edu.utfpr.cep;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/cep")
@CrossOrigin(origins = "*")
public class CepController {

    private static final Logger logger = LoggerFactory.getLogger(CepController.class);

    private final List<Map<String, Object>> enderecos;

    public CepController() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = new ClassPathResource("enderecos.json").getInputStream();
        this.enderecos = mapper.readValue(is, new TypeReference<>() {});
        logger.info("enderecos.json carregado com {} endereços", enderecos.size());
    }

    @GetMapping("/{cep}")
    public ResponseEntity<Map<String, Object>> buscarCep(@PathVariable String cep) {
        logger.info("Buscando endereço para o CEP {}", cep);

        String cepLimpo = cep.replaceAll("[^0-9]", "");

        Optional<Map<String, Object>> encontrado = enderecos.stream()
                .filter(e -> {
                    String cepJson = String.valueOf(e.get("cep")).replaceAll("[^0-9]", "");
                    return cepJson.equals(cepLimpo);
                })
                .findFirst();

        if (encontrado.isPresent()) {
            logger.info("Endereço encontrado para CEP {}", cep);
            return ResponseEntity.ok(encontrado.get());
        }

        logger.warn("CEP {} não encontrado. Retornando primeiro endereço da lista.", cep);
        return ResponseEntity.ok(enderecos.get(0));
    }
}
