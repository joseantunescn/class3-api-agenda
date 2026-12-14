package br.com.cotiinformatica.api_agenda;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc //Testes de integração na API
@ActiveProfiles("test") //application-test.yaml
class ApiAgendaApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("Deve criar um contato com sucesso a API.")
	void criarContatoTest() throws Exception {

		//ARRANGE (Preparar os dados do teste)
		var request = """
					{
						"nome" : "Sergio Mendes",
						"email" : "sergio.coti@gmail.com"
					}
				""";

		//ACT (Executar a funcionalidade do sistema que iremos testar)
		var response = mockMvc.perform(post("/api/v1/contato")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request));

		//ASSERT (Comparar o resultado esperado com o resultado obtido)
		response.andExpect(status().isCreated()); //Status deve ser 201 HTTP CREATED
		response.andExpect(jsonPath("$.id").isNumber());
		response.andExpect(jsonPath("$.nome").value("Sergio Mendes"));
		response.andExpect(jsonPath("$.email").value("sergio.coti@gmail.com"));
	}

	@Test
	@DisplayName("Deve editar um contato com sucesso na API.")
	void editarContatoTest() throws Exception {

		var id = criarContato("Contato para edição", "edicao.coti@gmail.com");
		var request = """
					{
						"nome" : "Contato editado",
						"email" : "editado.coti@gmail.com"
					}
				""";

		var response = mockMvc.perform(put("/api/v1/contato/{id}", id)
				.contentType(MediaType.APPLICATION_JSON)
				.content(request));

		response.andExpect(status().isOk());
		response.andExpect(jsonPath("$.id").value(id));
		response.andExpect(jsonPath("$.nome").value("Contato editado"));
		response.andExpect(jsonPath("$.email").value("editado.coti@gmail.com"));
	}

	@Test
	@DisplayName("Deve excluir um contato com sucesso na API.")
	void excluirContatoTest() throws Exception {

		var id = criarContato("Contato para exclusão", "exclusao.coti@gmail.com");

		var response = mockMvc.perform(delete("/api/v1/contato/{id}", id));

		response.andExpect(status().isOk());
		response.andExpect(jsonPath("$.id").value(id));
		response.andExpect(jsonPath("$.nome").value("Contato para exclusão"));
		response.andExpect(jsonPath("$.email").value("exclusao.coti@gmail.com"));
	}

	@Test
	@DisplayName("Deve consultar contatos de forma paginada na API.")
	void consultarContatosPaginadosTest() throws Exception {

		criarContato("Contato para paginação", "paginacao.coti@gmail.com");

		var response = mockMvc.perform(get("/api/v1/contato")
				.param("pagina", "0")
				.param("tamanho", "1"));

		response.andExpect(status().isOk());
		response.andExpect(jsonPath("$.number").value(0));
		response.andExpect(jsonPath("$.size").value(1));
		response.andExpect(jsonPath("$.content.length()").value(1));
	}

	@Test
	@DisplayName("Deve consultar um contato por id com sucesso na API.")
	void consultarContatoPorIdTest() throws Exception {

		var id = criarContato("Contato para consulta", "consulta.coti@gmail.com");

		var response = mockMvc.perform(get("/api/v1/contato/{id}", id));

		response.andExpect(status().isOk());
		response.andExpect(jsonPath("$.id").value(id));
		response.andExpect(jsonPath("$.nome").value("Contato para consulta"));
		response.andExpect(jsonPath("$.email").value("consulta.coti@gmail.com"));
	}

	@Test
	@DisplayName("Deve cadastrar uma tarefa sem vínculo com contato.")
	void criarTarefaTest() throws Exception {

		var response = mockMvc.perform(post("/api/v1/tarefa")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestTarefa("Estudar Spring", "2026-11-25", "19:30:00", "ESTUDO", "MEDIA", false)));

		response.andExpect(status().isCreated());
		response.andExpect(jsonPath("$.id").isNumber());
		response.andExpect(jsonPath("$.nome").value("Estudar Spring"));
		response.andExpect(jsonPath("$.data").value("2026-11-25"));
		response.andExpect(jsonPath("$.hora").value("19:30:00"));
		response.andExpect(jsonPath("$.categoria").value("ESTUDO"));
		response.andExpect(jsonPath("$.prioridade").value("MEDIA"));
		response.andExpect(jsonPath("$.finalizado").value(false));
		response.andExpect(jsonPath("$.contatos").doesNotExist());
	}

	@Test
	@DisplayName("Deve consultar tarefas com paginação e limite de tamanho.")
	void consultarTarefasPaginadasTest() throws Exception {

		criarTarefa("Tarefa Zulu");
		criarTarefa("Tarefa Alpha");

		var response = mockMvc.perform(get("/api/v1/tarefa")
				.param("pagina", "0")
				.param("tamanho", "100"));

		response.andExpect(status().isOk());
		response.andExpect(jsonPath("$.number").value(0));
		response.andExpect(jsonPath("$.size").value(20));
		response.andExpect(jsonPath("$.content[0].contatos").doesNotExist());
		var nomes = JsonPath.<java.util.List<String>>read(
				response.andReturn().getResponse().getContentAsString(),
				"$.content[*].nome"
		);
		var nomesOrdenados = new ArrayList<>(nomes);
		Collections.sort(nomesOrdenados);
		assertEquals(nomesOrdenados, nomes);

		mockMvc.perform(get("/api/v1/tarefa"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.number").value(0))
				.andExpect(jsonPath("$.size").value(20));
	}

	@Test
	@DisplayName("Deve consultar uma tarefa pelo id.")
	void consultarTarefaPorIdTest() throws Exception {

		var id = criarTarefa("Tarefa para consulta");

		var response = mockMvc.perform(get("/api/v1/tarefa/{id}", id));

		response.andExpect(status().isOk());
		response.andExpect(jsonPath("$.id").value(id));
		response.andExpect(jsonPath("$.nome").value("Tarefa para consulta"));
		response.andExpect(jsonPath("$.data").value("2026-11-25"));
		response.andExpect(jsonPath("$.hora").value("19:30:00"));
		response.andExpect(jsonPath("$.categoria").value("ESTUDO"));
		response.andExpect(jsonPath("$.prioridade").value("MEDIA"));
		response.andExpect(jsonPath("$.finalizado").value(false));
		response.andExpect(jsonPath("$.contatos").doesNotExist());
	}

	@Test
	@DisplayName("Deve editar uma tarefa sem alterar vínculo com contato.")
	void editarTarefaTest() throws Exception {

		var id = criarTarefa("Tarefa antes da edição");
		var request = requestTarefa("Tarefa editada", "2026-11-26", "20:15:00", "TRABALHO", "ALTA", true);

		var response = mockMvc.perform(put("/api/v1/tarefa/{id}", id)
				.contentType(MediaType.APPLICATION_JSON)
				.content(request));

		response.andExpect(status().isOk());
		response.andExpect(jsonPath("$.id").value(id));
		response.andExpect(jsonPath("$.nome").value("Tarefa editada"));
		response.andExpect(jsonPath("$.data").value("2026-11-26"));
		response.andExpect(jsonPath("$.hora").value("20:15:00"));
		response.andExpect(jsonPath("$.categoria").value("TRABALHO"));
		response.andExpect(jsonPath("$.prioridade").value("ALTA"));
		response.andExpect(jsonPath("$.finalizado").value(true));
		response.andExpect(jsonPath("$.contatos").doesNotExist());
	}

	@Test
	@DisplayName("Deve excluir uma tarefa.")
	void excluirTarefaTest() throws Exception {

		var id = criarTarefa("Tarefa para exclusão");

		var response = mockMvc.perform(delete("/api/v1/tarefa/{id}", id));

		response.andExpect(status().isOk());
		response.andExpect(jsonPath("$.id").value(id));
		response.andExpect(jsonPath("$.nome").value("Tarefa para exclusão"));
		response.andExpect(jsonPath("$.contatos").doesNotExist());
		mockMvc.perform(get("/api/v1/tarefa/{id}", id))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("Deve responder 404 quando a tarefa não existir.")
	void tarefaInexistenteRetornaNotFoundTest() throws Exception {

		mockMvc.perform(get("/api/v1/tarefa/{id}", Integer.MAX_VALUE))
				.andExpect(status().isNotFound());

		mockMvc.perform(put("/api/v1/tarefa/{id}", Integer.MAX_VALUE)
						.contentType(MediaType.APPLICATION_JSON)
						.content(requestTarefa("Tarefa inexistente")))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/api/v1/tarefa/{id}", Integer.MAX_VALUE))
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("Deve rejeitar dados inválidos ao cadastrar tarefa.")
	void tarefaComDadosInvalidosRetornaBadRequestTest() throws Exception {

		var request = """
					{
						"nome" : " ",
						"data" : null,
						"hora" : "19:30:00",
						"categoria" : "INVALIDA",
						"prioridade" : "MEDIA",
						"finalizado" : false
					}
				""";

		mockMvc.perform(post("/api/v1/tarefa")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
				.andExpect(status().isBadRequest());
	}

	private Integer criarContato(String nome, String email) throws Exception {
		var request = """
					{
						"nome" : "%s",
						"email" : "%s"
					}
				""".formatted(nome, email);

		var response = mockMvc.perform(post("/api/v1/contato")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		return JsonPath.read(response, "$.id");
	}

	private Integer criarTarefa(String nome) throws Exception {
		var response = mockMvc.perform(post("/api/v1/tarefa")
				.contentType(MediaType.APPLICATION_JSON)
				.content(requestTarefa(nome)))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();

		return JsonPath.read(response, "$.id");
	}

	private String requestTarefa(String nome) {
		return requestTarefa(nome, "2026-11-25", "19:30:00", "ESTUDO", "MEDIA", false);
	}

	private String requestTarefa(
			String nome,
			String data,
			String hora,
			String categoria,
			String prioridade,
			boolean finalizado
	) {
		return """
					{
						"nome" : "%s",
						"data" : "%s",
						"hora" : "%s",
						"categoria" : "%s",
						"prioridade" : "%s",
						"finalizado" : %s
					}
				""".formatted(nome, data, hora, categoria, prioridade, finalizado);
	}

}
