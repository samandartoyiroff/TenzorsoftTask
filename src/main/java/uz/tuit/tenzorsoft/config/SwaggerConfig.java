package uz.tuit.tenzorsoft.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {


    @Bean
    public OpenAPI openAPI() {


        return new OpenAPI()
                .info(new Info()
                        .title("Test project for TenzorSoft")
                        .description("This is a test project for TenzorSoft")
                        .version("1.0")
                        .contact(
                                new Contact()
                                        .name("Samandar Toyirov")
                                        .email("samandartoyirov020@gmail.com")
                                        .url("tuit.uz")
                        )
                        .license(
                                new License()
                                        .name("Apache 2.0")
                                        .url("https://www.apache.org/licenses/LICENSE-2.0")

                        )
                        .termsOfService("https://www.apache.org/licenses/LICENSE-2.0")


                )
                .externalDocs(
                        new ExternalDocumentation()
                                .description("TenzorSoft")
                                .url("https://www.tenzorsoft.com")
                )
                .servers(
                        List.of(
                                new Server()
                                        .url("http://localhost:8080")
                                        .description("TenzorSoft")

                        )
                );

    }

}
