package br.edu.utfpr.lojaweb;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class LojaWebConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}