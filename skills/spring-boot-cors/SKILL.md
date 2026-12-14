---
name: spring-boot-cors
description: Configura e implementa CORS no projeto Spring Boot Api
---

# Configurar e implementar o CORS no Spring Boot

## Instruções:

1. Crie no pacote config ou configurations uma classe chamada CorsConfiguration.java
2. Mapeie a classe com @Configuration
3. Crie no application.yaml uma seção como abaixo e adicione as origens de dominios solicitadas
```yaml
    cors:
    allowed-origins:
      - http://localhost:...
      - http://localhost:...
```
4. Crie uma classe CorsProperties.java no mesmo pacote onde está a classe CorsConfiguration.java e adicione o seguinte código (ajuste o endereço do package do projeto):
```java
    package br.com.cotiinformatica.api.configurations;

    import java.util.List;
    import org.springframework.boot.context.properties.ConfigurationProperties;
    
    @ConfigurationProperties(prefix = "cors")
    public record CorsProperties(
            List<String> allowedOrigins
    ) {
    }
```
5. Modifique a classe CorsConfiguration.java conforme o exemplo abaixo (ajuste o endereço do package do projeto):
```java
    package br.com.cotiinformatica.api.configurations;

    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.context.annotation.Configuration;
    import org.springframework.boot.context.properties.EnableConfigurationProperties;
    import org.springframework.web.servlet.config.annotation.CorsRegistry;
    import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
    
    @Configuration
    @EnableConfigurationProperties(CorsProperties.class)
    public class CorsConfiguration implements WebMvcConfigurer {
    
        @Autowired
        private CorsProperties properties;
    
        @Override
        public void addCorsMappings(CorsRegistry registry) {
    
            registry
                    .addMapping("/**")
                    .allowedOrigins(
                            properties.allowedOrigins().toArray(new String[0])
                    )
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*");
        }
    }
```
6. Ao final, compile o código e verifique se as configurações estão corretas.