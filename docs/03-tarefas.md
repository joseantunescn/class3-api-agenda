# Tarefas implementadas

Checklist do estado implementado no código-fonte:

## Inicialização e infraestrutura

- [x] Criar a aplicação Spring Boot com ponto de entrada `ApiAgendaApplication`.
- [x] Configurar Spring MVC e a porta padrão `8083`.
- [x] Configurar persistência JPA/Hibernate com Oracle na execução padrão.
- [x] Configurar perfil de testes com banco H2 em memória e ciclo `create-drop`.
- [x] Configurar documentação OpenAPI com título, versão e descrição da API.
- [x] Configurar `ChatClient` por meio de bean Spring e Spring AI.

## Contatos

- [x] Definir entidade JPA `Contato` com id, nome, e-mail e relação com tarefas.
- [x] Definir `ContatoRequest` e `ContatoResponse`.
- [x] Declarar restrições de validação no DTO de requisição.
- [x] Criar `ContatoRepository` com operações Spring Data JPA.
- [x] Implementar serviço de criação de contato.
- [x] Implementar serviço de edição de contato existente.
- [x] Implementar serviço de exclusão de contato existente.
- [x] Implementar consulta paginada, ordenada por nome e limitada a 20 itens.
- [x] Implementar consulta de contato por id.
- [x] Expor endpoints HTTP de criação, edição, exclusão e consulta de contatos.

## Tarefas (domínio)

- [x] Definir entidade JPA `Tarefa` com nome, data, hora, categoria, prioridade e estado de conclusão.
- [x] Definir enumerações de categoria e prioridade.
- [x] Mapear associação muitos-para-muitos entre tarefas e contatos usando `TAREFAS_CONTATOS`.
- [x] Criar `TarefaRepository` baseado em `JpaRepository`.
- [x] Criar DTO de requisição para tarefa com nome, data, hora, categoria, prioridade e estado de conclusão.
- [x] Criar DTO de resposta de tarefa com id e os campos de tarefa.
- [x] Aplicar validação dos campos obrigatórios, enumerações e limite de 100 caracteres para nome.
- [x] Implementar serviço de cadastro, consulta paginada, consulta por id, edição e exclusão de tarefa.
- [x] Expor `POST /api/v1/tarefa` para cadastrar tarefa independente de contato.
- [x] Expor `GET /api/v1/tarefa` com página padrão `0`, tamanho padrão `20` e máximo `20`, ordenando por nome.
- [x] Expor `GET /api/v1/tarefa/{id}`.
- [x] Expor `PUT /api/v1/tarefa/{id}` para substituir os dados da tarefa.
- [x] Expor `DELETE /api/v1/tarefa/{id}`.
- [x] Retornar `400 Bad Request` para requisição inválida e `404 Not Found` quando o id de tarefa não existir.
- [x] Manter os endpoints e DTOs de tarefa sem receber, criar ou alterar vínculo com contato.
- [x] Expor os contratos de tarefa pela documentação OpenAPI gerada a partir dos endpoints e DTOs.

## Integração com IA

- [x] Expor endpoint GET `/api/openai` com parâmetro `pergunta`.
- [x] Encaminhar a pergunta ao cliente de chat e definir instrução para resposta clara e objetiva.
- [ ] Criar testes automatizados para a integração com o provedor de IA — não presentes no código atual.

## Testes automatizados

- [x] Testar criação de contato e validar status HTTP e campos retornados.
- [x] Testar edição de contato e validar status HTTP e dados atualizados.
- [x] Testar exclusão de contato e validar status HTTP e dados retornados.
- [x] Testar consulta paginada e validar status, número da página, tamanho e quantidade de itens.
- [x] Testar consulta de contato por id e validar status e campos retornados.
- [x] Testar cadastro de tarefa e validar status `201`, id e todos os campos enviados.
- [x] Testar consulta paginada de tarefas, incluindo parâmetros padrão, limite de tamanho e ordenação.
- [x] Testar consulta de tarefa por id e o comportamento para id inexistente (`404`).
- [x] Testar edição de tarefa e validar resposta atualizada e id preservado.
- [x] Testar exclusão de tarefa e validar os dados retornados e o comportamento para id inexistente (`404`).
- [x] Testar validação de dados inválidos de tarefa (`400`).
- [x] Verificar que as respostas do CRUD de tarefa não incluem associação com contatos.
