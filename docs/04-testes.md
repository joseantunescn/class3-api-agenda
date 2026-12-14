# Testes implementados

## Estratégia e ambiente

Os testes existentes estão em `ApiAgendaApplicationTests`, como testes de integração com `@SpringBootTest` e `@AutoConfigureMockMvc`. O perfil `test` é ativado por `@ActiveProfiles("test")`; ele configura H2 em memória e recria o esquema durante o ciclo dos testes (`ddl-auto: create-drop`). As chamadas HTTP são executadas em memória pelo `MockMvc`.

Os testes de edição, exclusão, consulta paginada e consulta por id criam os dados necessários usando a própria API e verificam as respostas do endpoint correspondente.

## Casos de teste

| Método de teste | Cenário | Verificações |
|---|---|---|
| `criarContatoTest` | Criar contato com nome e e-mail válidos. | HTTP `201 Created`; `id` numérico; nome e e-mail iguais aos enviados. |
| `editarContatoTest` | Criar um contato e atualizar nome e e-mail pelo id. | HTTP `200 OK`; mesmo `id`; novos nome e e-mail. |
| `excluirContatoTest` | Criar um contato e excluí-lo pelo id. | HTTP `200 OK`; resposta contém id, nome e e-mail do contato removido. |
| `consultarContatosPaginadosTest` | Criar um contato e consultar a primeira página com tamanho `1`. | HTTP `200 OK`; página `0`; tamanho `1`; exatamente um elemento em `content`. |
| `consultarContatoPorIdTest` | Criar um contato e consultá-lo pelo id. | HTTP `200 OK`; id, nome e e-mail esperados. |
| `criarTarefaTest` | Cadastrar uma tarefa sem fornecer contato. | HTTP `201 Created`; id e todos os campos esperados; resposta não inclui contatos. |
| `consultarTarefasPaginadasTest` | Consultar tarefas ordenadas com tamanho acima do máximo e sem parâmetros. | HTTP `200 OK`; página padrão `0`; limite/tamanho aplicado `20`; nomes em ordem crescente; resposta sem contatos. |
| `consultarTarefaPorIdTest` | Cadastrar uma tarefa e consultá-la pelo id. | HTTP `200 OK`; id, nome, data, hora, categoria, prioridade e estado esperados; resposta sem contatos. |
| `editarTarefaTest` | Cadastrar e atualizar os dados da tarefa. | HTTP `200 OK`; id preservado, campos atualizados e resposta sem contatos. |
| `excluirTarefaTest` | Cadastrar e excluir uma tarefa. | HTTP `200 OK`; dados da tarefa removida; consulta posterior retorna `404 Not Found`. |
| `tarefaInexistenteRetornaNotFoundTest` | Consultar, editar e excluir id inexistente. | As três operações retornam `404 Not Found`. |
| `tarefaComDadosInvalidosRetornaBadRequestTest` | Enviar tarefa com campos inválidos. | HTTP `400 Bad Request`. |

## Resultado registrado

Resultado da execução Maven Surefire em `target/surefire-reports/TEST-br.com.cotiinformatica.api_agenda.ApiAgendaApplicationTests.xml`:

- Testes executados: **12**
- Falhas: **0**
- Erros: **0**
- Ignorados: **0**
- Duração reportada: **16,83 s**

Os testes cobrem os fluxos de contatos e tarefas descritos nesta classe. Não há testes automatizados para integração com IA. A ausência de associação a contatos é verificada nas respostas das operações de tarefa; o modelo JPA mantém a relação preexistente.
