package cl.duoc.captacion.prospectos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("ms-prospectos")
                .description("Prospectos captados con el cupón digital en ferias y colegios - Duoc UC")
                .version("1.0.0"));
    }
}
