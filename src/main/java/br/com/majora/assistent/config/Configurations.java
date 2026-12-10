package br.com.majora.assistent.config;

import br.com.majora.assistent.service.CommandService;
import br.com.majora.assistent.service.majoraClient.MajoraDecision;
import br.com.majora.assistent.service.majoraClient.MajoraHttp;
import br.com.majora.assistent.service.majoraClient.MajoraService;
import org.jline.keymap.BindingReader;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.NonBlockingReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class Configurations {

    @Bean
    RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    Terminal terminal() throws Exception {
        return TerminalBuilder.builder().system(true).build();
    }
}
