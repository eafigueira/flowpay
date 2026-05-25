package com.flowpay.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI flowpayOpenApi(@Value("${server.port:8080}") int serverPort) {
        return new OpenAPI()
                .info(new Info()
                        .title("FlowPay — API de Atendimentos")
                        .description("""
                                Distribuição e monitoramento de atendimentos da FlowPay.
                                Regras: assunto → time → atendentes (máx. 3 simultâneos por atendente, fila por time).
                                Dashboard em tempo real via WebSocket em `/ws`.
                                """)
                        .version("1.0.0")
                        .contact(new Contact().name("FlowPay").email("taynan@ubots.com.br")))
                .servers(List.of(new Server().url("http://localhost:" + serverPort).description("Local")));
    }
}
