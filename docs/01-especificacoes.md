# Especificações do projeto

## Visão geral

O projeto `api-agenda` é uma API REST desenvolvida para um sistema de agenda. O código atual implementa operações de cadastro, consulta, edição e exclusão de contatos e tarefas, além de disponibilizar um endpoint de perguntas integrado a um modelo de IA compatível com OpenAI.

O CRUD HTTP de tarefas opera sem receber, criar ou alterar vínculo com contatos. A associação muitos-para-muitos existente no modelo JPA foi mantida.

## Requisitos funcionais

### Contatos

- **RF-01 — Criar contato:** aceitar nome e e-mail em `POST /api/v1/contato`, persistir o registro e responder com HTTP `201` e os campos `id`, `nome` e `email`.
- **RF-02 — Editar contato:** receber o identificador e os dados atualizados em `PUT /api/v1/contato/{id}` e responder com HTTP `200` e o contato atualizado. Se o contato não existir, o serviço lança `IllegalArgumentException`.
- **RF-03 — Excluir contato:** excluir o registro em `DELETE /api/v1/contato/{id}` e responder com HTTP `200` e os dados do contato removido. Se o contato não existir, o serviço lança `IllegalArgumentException`.
- **RF-04 — Consultar contatos com paginação:** disponibilizar `GET /api/v1/contato`, com os parâmetros `pagina` e `tamanho`; responder com HTTP `200` e uma página de contatos ordenada pelo nome em ordem crescente. Os valores padrão são página `0` e tamanho `20`, e o serviço limita tamanhos acima de `20` a `20`.
- **RF-05 — Consultar contato por identificador:** disponibilizar `GET /api/v1/contato/{id}` e responder com HTTP `200` e os campos `id`, `nome` e `email`. Se o contato não existir, o serviço lança `IllegalArgumentException`.
- **RF-06 — Perguntar à IA:** disponibilizar `GET /api/openai?pergunta={texto}`, encaminhar a pergunta ao `ChatClient` com a instrução de sistema “Responda de forma clara e objetiva.” e retornar o conteúdo textual produzido.

### Modelo de tarefas

- **RF-07 — Representar tarefas no domínio (implementado):** manter uma entidade de tarefa com nome, data, hora, categoria, prioridade e estado de conclusão.
- **RF-08 — Relacionar tarefas e contatos no modelo (implementado):** manter a associação muitos-para-muitos existente no mapeamento JPA.
- **RF-09 — Cadastrar tarefa (implementado):** aceitar nome, data, hora, categoria, prioridade e estado de conclusão em `POST /api/v1/tarefa`; persistir a tarefa sem exigir, receber ou atribuir contatos; responder `201 Created` com a representação da tarefa e seu id gerado.
- **RF-10 — Consultar tarefas (implementado):** disponibilizar `GET /api/v1/tarefa` com paginação por `pagina` (padrão `0`) e `tamanho` (padrão `20`, máximo `20`), ordenada pelo nome em ordem crescente. Retornar `200 OK` com uma página de tarefas.
- **RF-11 — Consultar tarefa por identificador (implementado):** disponibilizar `GET /api/v1/tarefa/{id}` e retornar `200 OK` com a tarefa. Se não existir, responder `404 Not Found`.
- **RF-12 — Editar tarefa (implementado):** aceitar em `PUT /api/v1/tarefa/{id}` os campos da tarefa, substituir os dados editáveis do registro e responder `200 OK` com a tarefa atualizada. Não criar nem alterar vínculo com contato. Se não existir, responder `404 Not Found`.
- **RF-13 — Excluir tarefa (implementado):** disponibilizar `DELETE /api/v1/tarefa/{id}`, excluir a tarefa e responder `200 OK` com os dados da tarefa excluída. Se não existir, responder `404 Not Found`.
- **RF-14 — Validar dados de tarefa (implementado):** exigir nome não vazio com até 100 caracteres, data, hora, categoria, prioridade e estado de conclusão. Aceitar somente valores definidos para as enumerações existentes. Requisição inválida deve responder `400 Bad Request`.

## Regras e dados

- O contato tem identificador inteiro gerado pela persistência, nome obrigatório com até 150 caracteres e e-mail obrigatório com até 100 caracteres no mapeamento da entidade.
- O DTO `ContatoRequest` declara nome não vazio, comprimento entre 6 e 150 caracteres, e-mail não vazio e formato de e-mail válido.
- O DTO de resposta de contato expõe somente `id`, `nome` e `email`.
- O controlador não anota os parâmetros de corpo com `@Valid`; assim, as restrições declaradas no DTO não são acionadas por validação automática nessas rotas.
- A tarefa tem identificador inteiro gerado, nome obrigatório com até 100 caracteres, data, hora, categoria, prioridade e indicador de conclusão obrigatórios.
- Categorias possíveis: `ESTUDO`, `TRABALHO`, `SAUDE`, `LAZER`, `FAMILIA` e `OUTROS`.
- Prioridades possíveis: `BAIXA`, `MEDIA` e `ALTA`.
- O DTO de requisição de tarefa contém `nome`, `data`, `hora`, `categoria`, `prioridade` e `finalizado`; a resposta contém esses campos e `id`. Nenhum DTO ou endpoint desse CRUD recebe ou retorna contatos.
- Datas e horas devem seguir formatos ISO (`yyyy-MM-dd` para data e formato de hora ISO para hora).
- Para contatos inexistentes, o serviço lança `IllegalArgumentException` e não há um mapeamento explícito para contrato HTTP de erro. Para tarefas inexistentes, o serviço retorna `404 Not Found`.

## Requisitos não funcionais observáveis

- **RNF-01 — Interface:** disponibilizar os recursos por controladores Spring MVC/REST.
- **RNF-02 — Persistência:** usar JPA/Hibernate e banco Oracle na configuração padrão.
- **RNF-03 — Paginação:** limitar o tamanho de página de contatos a 20 itens e ordenar os resultados pelo nome.
- **RNF-04 — Documentação da API:** incluir Springdoc OpenAPI e metadados de título, versão e descrição.
- **RNF-05 — Configuração de execução:** nome da aplicação `api-agenda` e porta configurada como `8083`.
- **RNF-06 — Testabilidade:** disponibilizar perfil `test` com banco H2 em memória e estratégia `create-drop`.
- **RNF-07 — Plataforma:** compilar com Java 25 e Maven, conforme o manifesto do projeto.
- **RNF-08 — Isolamento do CRUD de tarefas:** permitir cadastrar, consultar, editar e excluir tarefas sem exigir ou modificar associação com contatos.
- **RNF-09 — Contratos do CRUD de tarefas:** expor os contratos HTTP e responder com os status definidos para sucesso, validação inválida (`400`) e recurso inexistente (`404`).

## Fora do escopo implementado

- Associação de contatos pelo CRUD de tarefas; cada operação HTTP de tarefa é independente.
- Autenticação, autorização e controle de acesso.
- Testes automatizados do endpoint de IA.
