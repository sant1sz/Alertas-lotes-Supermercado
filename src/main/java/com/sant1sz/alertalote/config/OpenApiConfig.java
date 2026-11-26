package com.sant1sz.alertalote.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Datos que muestra Swagger UI (http://localhost:8080/swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacionApi() {
        return new OpenAPI().info(new Info()
                .title("AlertaLote API")
                .version("1.0")
                .description("Control de inventario por lotes y alertas de vencimiento para minimercados y tiendas de barrio.")
                .contact(new Contact().name("Santiago Sánchez Ramírez").url("https://github.com/sant1sz"))
                .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")));
    }
}
