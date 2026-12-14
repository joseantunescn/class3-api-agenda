---
name: dockerfile-dockercompose
description: Cria um Dockerfile para uma aplicacao Spring Boot e integra a API a um docker-compose existente.
---

# Dockerfile e Docker Compose para Spring Boot

## Objetivo

Empacotar uma aplicacao Spring Boot em uma imagem Docker e adicionar o servico da API a um arquivo `docker-compose.yml` existente, configurando as variaveis de ambiente necessarias para conectar a aplicacao aos demais servicos, especialmente ao banco de dados.

## Instrucoes

1. Antes de editar, examine o projeto e o `docker-compose.yml` existente. Identifique:
   - O sistema de build (Maven ou Gradle), o comando de empacotamento e o caminho/nome do JAR executavel.
   - A versao Java declarada no build. Use uma versao compativel de JDK para compilar e JRE para executar.
   - A porta configurada em `server.port` no `application.yaml` ou `application.properties`.
   - As propriedades de conexao com banco e outras configuracoes externas. Identifique os nomes dos servicos, redes, portas e healthchecks ja definidos no Compose.
2. Crie um `Dockerfile` na raiz do projeto. Para um projeto Spring Boot com Maven, use uma construcao em duas etapas: Maven/JDK para empacotar e uma imagem JRE para executar. Ajuste a versao Java, o nome do JAR e a porta conforme o projeto:

```dockerfile
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:25-jre

WORKDIR /app
COPY --from=build /app/target/api-agenda-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
```

   O exemplo corresponde a um projeto Maven que usa Java 25, gera `api-agenda-0.0.1-SNAPSHOT.jar` e escuta na porta 8083. Confirme esses valores no projeto; nao copie valores do exemplo sem verificar. Para Gradle ou projetos com estrutura de build diferente, use os comandos e caminhos de artefato correspondentes, mantendo a etapa de execucao com uma JRE compativel.
3. Adicione um servico para a API na secao `services` do `docker-compose.yml` existente. Preserve os servicos, volumes, redes e configuracoes ja existentes. Exemplo para uma API que usa Oracle:

```yaml
  api:
    build:
      context: .
      dockerfile: Dockerfile
    depends_on:
      oracle:
        condition: service_healthy
    environment:
      SPRING_DATASOURCE_URL: jdbc:oracle:thin:@//oracle:1521/FREEPDB1
      SPRING_DATASOURCE_USERNAME: ${DB_USERNAME:-coti}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD:?Defina DB_PASSWORD no ambiente ou no arquivo .env}
    ports:
      - "127.0.0.1:8083:8083"
    networks:
      - coti_net
```

   Ajuste `oracle`, `FREEPDB1`, as credenciais, `coti_net` e a porta para corresponder aos servicos existentes. Se o banco nao tiver healthcheck, use uma dependencia compativel com a configuracao existente e nao declare `service_healthy` sem healthcheck.
4. Configure as variaveis de ambiente a partir das propriedades realmente usadas pela aplicacao. No Spring Boot, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD` substituem as propriedades `spring.datasource.url`, `spring.datasource.username` e `spring.datasource.password`. Adicione outras variaveis somente quando necessarias, usando a convencao de nomes do Spring Boot.
5. Dentro da rede do Compose, a URL do banco deve usar o nome DNS do servico do banco e a porta interna do container; nao use `localhost`, pois isso apontaria para o proprio container da API. A porta publicada no host e destinada ao acesso externo e nao substitui a porta interna usada entre servicos.
6. Mantenha usuario e senha da API alinhados com as credenciais configuradas no servico do banco. Prefira interpolar variaveis de ambiente ou usar um arquivo `.env` local nao versionado. Nunca copie segredos do `application.yaml` para o Dockerfile, nem grave chaves ou senhas reais no Compose ou em arquivos versionados. Se outras propriedades, como chaves de APIs externas, forem necessarias em runtime, injete-as da mesma forma.
7. Mapeie a porta publicada no Compose para a mesma porta em que o Spring Boot escuta no container. Inclua a API na rede compartilhada com o banco e preserve o mapeamento de porta e a exposicao de rede consistentes com os servicos existentes.
8. Valide as alteracoes executando `docker compose config` para verificar a sintaxe e a interpolacao do Compose e `docker compose build api` (ou o nome definido para a API) para construir a imagem. Resolva erros antes de concluir. Nao altere arquivos fora do escopo solicitado e nao inicie ou recrie servicos em execucao sem necessidade.
