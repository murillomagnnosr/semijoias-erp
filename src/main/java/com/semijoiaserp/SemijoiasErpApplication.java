package com.semijoiaserp;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SemijoiasErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(SemijoiasErpApplication.class, args);
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Semijoias ERP API")
                .version("1.0.0")
                .description("API REST para gestão de estoque e financeiro de loja de semijoias")
                .contact(new Contact()
                    .name("Semijoias ERP")
                    .email("contato@semijoiaserp.com.br"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
