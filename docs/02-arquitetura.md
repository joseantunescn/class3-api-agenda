# Arquitetura e aspectos técnicos

## Visão arquitetural

A aplicação segue uma separação simples entre entrada HTTP, serviços de aplicação, domínio e persistência. Os controladores delegam as operações de contatos e tarefas aos respectivos serviços; os serviços convertem DTOs em entidades e usam os repositórios Spring Data JPA.

```mermaid
flowchart LR
    Cliente --> Controllers
    subgraph Aplicacao["Aplicação Spring Boot"]
        Controllers["infrastructure.controllers"]
        Services["application.services"]
        DTOs["application.dtos"]
        Entities["domain.entities"]
        Enums["domain.enums"]
        Repositories["infrastructure.repositories"]
        Config["infrastructure.configurations"]
        Controllers --> Services
        Controllers --> DTOs
        Services --> DTOs
        Services --> Entities
        Services --> Repositories
        Entities --> Enums
        Config --> Controllers
    end
    Repositories --> Database["Oracle (configuração padrão)"]
    Controllers --> OpenAI["Modelo OpenAI via Spring AI"]
```

O CRUD HTTP de tarefas segue o mesmo fluxo controlador → serviço → repositório que o recurso de contatos.

## Organização de pacotes

Raiz do código: `br.com.cotiinformatica.api_agenda`.

| Pacote | Responsabilidade e componentes |
|---|---|
| raiz | Inicialização da aplicação em `ApiAgendaApplication`. |
| `application.dtos` | Contratos de contato (`ContatoRequest`, `ContatoResponse`) e tarefa (`TarefaRequest`, `TarefaResponse`). |
| `application.services` | Regras de negócio de contatos em `ContatoService` e tarefas em `TarefaService`. |
| `domain.entities` | Entidades JPA `Contato` e `Tarefa`. |
| `domain.enums` | Enumerações `Categoria` e `Prioridade` usadas por `Tarefa`. |
| `infrastructure.controllers` | Endpoints HTTP de contatos, tarefas e perguntas à IA. |
| `infrastructure.repositories` | Interfaces atuais `ContatoRepository` e `TarefaRepository`, baseadas em `JpaRepository`. |
| `infrastructure.configurations` | Configuração do `ChatClient` e metadados OpenAPI. |

## Modelo de dados

### Contato

Tabela `CONTATOS`:

| Campo | Tipo/limite | Regras |
|---|---|---|
| `id` | `Integer` | Chave primária, gerada pela estratégia `IDENTITY`. |
| `nome` | texto, até 150 caracteres | Não nulo. |
| `email` | texto, até 100 caracteres | Não nulo. |
| `tarefas` | relação com `Tarefa` | Lado inverso da associação muitos-para-muitos, mapeado pelo campo `contatos`. |

### Tarefa

Tabela `TAREFAS`:

| Campo | Tipo/limite | Regras |
|---|---|---|
| `id` | `Integer` | Chave primária, gerada pela estratégia `IDENTITY`. |
| `nome` | texto, até 100 caracteres | Não nulo. |
| `data` | `LocalDate` | Não nulo. |
| `hora` | `LocalTime` | Não nulo. |
| `categoria` | `Categoria` | Enum persistida como texto, não nulo, até 15 caracteres. |
| `prioridade` | `Prioridade` | Enum persistida como texto, não nulo, até 10 caracteres. |
| `finalizado` | `Boolean` | Não nulo. |
| `contatos` | relação com `Contato` | Associação muitos-para-muitos. |

A tabela de junção é `TAREFAS_CONTATOS`, com as colunas `tarefa_id` e `contato_id`.

O mapeamento muitos-para-muitos faz parte do modelo JPA existente, mas o CRUD de tarefas não expõe, recebe, consulta, inclui ou altera essa associação. Cada operação HTTP trabalha somente com os campos próprios da tarefa. O relacionamento existente no modelo foi mantido.

## Contratos de API

### Contatos — `/api/v1/contato`

Todas as rotas JSON usam `ContatoRequest` como corpo de criação/edição:

```json
{
  "nome": "Nome do contato",
  "email": "contato@exemplo.com"
}
```

O formato de resposta individual é:

```json
{
  "id": 1,
  "nome": "Nome do contato",
  "email": "contato@exemplo.com"
}
```

| Método e rota | Parâmetros | Resposta implementada |
|---|---|---|
| `POST /api/v1/contato` | Corpo `ContatoRequest` | `201 Created`, corpo `ContatoResponse`. |
| `PUT /api/v1/contato/{id}` | `id` no caminho e corpo `ContatoRequest` | `200 OK`, corpo `ContatoResponse`. |
| `DELETE /api/v1/contato/{id}` | `id` no caminho | `200 OK`, corpo com os dados do contato excluído. |
| `GET /api/v1/contato` | `pagina` (padrão `0`), `tamanho` (padrão `20`) | `200 OK`, objeto de página Spring Data com conteúdo `ContatoResponse`, ordenado por nome ascendente; tamanho máximo aplicado pelo serviço: `20`. |
| `GET /api/v1/contato/{id}` | `id` no caminho | `200 OK`, corpo `ContatoResponse`. |

As exceções para contato inexistente são lançadas como `IllegalArgumentException`. O projeto não define um handler específico para convertê-las em uma resposta de erro própria.

### Tarefas — `/api/v1/tarefa`

O recurso está implementado. O CRUD opera apenas sobre os campos da tarefa; não recebe, cria nem altera vínculos com contatos.

Corpo de criação e edição (`TarefaRequest`):

```json
{
  "nome": "Revisar conteúdo",
  "data": "2026-11-25",
  "hora": "19:30:00",
  "categoria": "ESTUDO",
  "prioridade": "MEDIA",
  "finalizado": false
}
```

Resposta individual (`TarefaResponse`):

```json
{
  "id": 1,
  "nome": "Revisar conteúdo",
  "data": "2026-11-25",
  "hora": "19:30:00",
  "categoria": "ESTUDO",
  "prioridade": "MEDIA",
  "finalizado": false
}
```

| Método e rota | Parâmetros | Resposta implementada |
|---|---|---|
| `POST /api/v1/tarefa` | Corpo `TarefaRequest` | `201 Created`, corpo `TarefaResponse`. |
| `GET /api/v1/tarefa` | `pagina` (padrão `0`), `tamanho` (padrão `20`, máximo `20`) | `200 OK`, página Spring Data de tarefas ordenada por nome ascendente. |
| `GET /api/v1/tarefa/{id}` | `id` no caminho | `200 OK`, corpo `TarefaResponse`; `404 Not Found` se não existir. |
| `PUT /api/v1/tarefa/{id}` | `id` no caminho e corpo `TarefaRequest` | `200 OK`, corpo com tarefa atualizada; `404 Not Found` se não existir. |
| `DELETE /api/v1/tarefa/{id}` | `id` no caminho | `200 OK`, corpo com tarefa excluída; `404 Not Found` se não existir. |

O DTO de requisição valida nome obrigatório com até 100 caracteres, data/hora obrigatórias, categoria e prioridade entre os valores das enumerações atuais e `finalizado` obrigatório. Dados inválidos resultam em `400 Bad Request`. As rotas não aceitam id de contato ou uma lista de contatos.

### Perguntas à IA — `/api/openai`

| Método e rota | Parâmetros | Resposta implementada |
|---|---|---|
| `GET /api/openai` | Query parameter obrigatório `pergunta` | Texto retornado pelo `ChatClient`, com orientação de resposta clara e objetiva. |

## Tecnologias e dependências

- Java 25 e Maven.
- Spring Boot 4.1.2 e Spring MVC.
- Spring Data JPA / Hibernate para persistência.
- Driver Oracle JDBC (`ojdbc17`) na execução padrão.
- Spring AI 2.0.2 com starter de modelo OpenAI.
- Springdoc OpenAPI 3.2.0 para documentação interativa.
- Jakarta Validation para anotações declaradas no DTO de contato.
- Lombok para reduzir código repetitivo nas entidades.
- JUnit/Spring Boot Test e MockMvc para testes de integração.
- H2 como banco de dados do perfil de testes.

## Configuração de execução e testes

- `application.yaml`: porta `8083`, datasource Oracle local e `spring.jpa.hibernate.ddl-auto: update`.
- `application-test.yaml`: datasource H2 em memória (`agenda_test`) e `ddl-auto: create-drop`.
- Os testes ativam o perfil `test`, inicializam o contexto Spring e usam `MockMvc`.
- Os testes de integração dos endpoints de tarefa usam o mesmo perfil H2 e `MockMvc`.
- A configuração da integração de IA depende da chave do provedor. Credenciais não são reproduzidas nesta documentação; em ambientes compartilhados, devem ser fornecidas por mecanismo seguro de configuração.
