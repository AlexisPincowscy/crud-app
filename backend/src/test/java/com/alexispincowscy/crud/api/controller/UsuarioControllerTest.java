package com.alexispincowscy.crud.api.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.alexispincowscy.crud.api.converter.UsuarioConverter;
import com.alexispincowscy.crud.api.model.Usuario;
import com.alexispincowscy.crud.api.service.UsuarioService;
import com.alexispincowscy.crud.api.to.UsuarioTO;
import com.alexispincowscy.crud.arquitetura.exception.BusinessException;
import com.alexispincowscy.crud.arquitetura.exception.RecordNotFoundException;
import com.alexispincowscy.crud.arquitetura.message.Message;
import com.alexispincowscy.crud.arquitetura.message.MessageCategory;
import com.alexispincowscy.crud.arquitetura.message.MessageFactory;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(UsuarioConverter.class)
class UsuarioControllerTest {

	private static final String USUARIO_JSON = """
			{"nome":"Maria Silva","dataNascimento":"1990-05-10","email":"maria@exemplo.com",
			 "senha":"Senha@123","uf":"SP","logradouro":"Rua A","numero":"10"}""";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UsuarioService usuarioService;

	@MockitoBean
	private MessageFactory messageFactory;

	@BeforeEach
	void setUp() {
		when(messageFactory.info(any(String.class))).thenReturn(new Message(MessageCategory.INFO, "INF_000", "OK"));
		when(messageFactory.warn(any(String.class))).thenReturn(new Message(MessageCategory.WARN, "WAR_005", "Não encontrado"));
		when(messageFactory.error(any(String.class))).thenReturn(new Message(MessageCategory.ERROR, "ERR_006", "Inválido"));
	}

	// =====================================================
	// GET /v1/usuario — list
	// =====================================================

	@Test
	void list_retornaUsuariosSemSenha() throws Exception {
		when(usuarioService.list()).thenReturn(List.of(criarUsuario(1L)));

		mockMvc.perform(get("/v1/usuario"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.total").value(1))
				.andExpect(jsonPath("$.data[0].nome").value("Maria Silva"))
				.andExpect(jsonPath("$.data[0].senha").doesNotExist());
	}

	// =====================================================
	// GET /v1/usuario/{id} — read
	// =====================================================

	@Test
	void read_quandoIdExiste_retornaUsuario() throws Exception {
		when(usuarioService.readTO(1L)).thenReturn(criarUsuarioTO(1L));

		mockMvc.perform(get("/v1/usuario/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(1));
	}

	@Test
	void read_quandoIdInexistente_retorna404() throws Exception {
		when(usuarioService.readTO(99L)).thenThrow(new RecordNotFoundException());

		mockMvc.perform(get("/v1/usuario/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("WAR_005"));
	}

	// =====================================================
	// POST /v1/usuario — create
	// =====================================================

	@Test
	void create_quandoUsuarioValido_retorna200SemSenha() throws Exception {
		when(usuarioService.create(any(Usuario.class))).thenReturn(criarUsuario(1L));

		mockMvc.perform(post("/v1/usuario").contentType(MediaType.APPLICATION_JSON).content(USUARIO_JSON))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(1))
				.andExpect(content().string(not(containsString("senha"))));
	}

	@Test
	void create_quandoNomeVazio_retorna400ComMensagemDoCampo() throws Exception {
		String json = USUARIO_JSON.replace("Maria Silva", "");

		mockMvc.perform(post("/v1/usuario").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.text").value(containsString("Nome")));

		verify(usuarioService, never()).create(any());
	}

	@Test
	void create_quandoRegraDeNegocioFalha_retorna400() throws Exception {
		when(usuarioService.create(any(Usuario.class))).thenThrow(new BusinessException("O campo Senha deve ser preenchido."));

		mockMvc.perform(post("/v1/usuario").contentType(MediaType.APPLICATION_JSON).content(USUARIO_JSON))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.text").value("O campo Senha deve ser preenchido."));
	}

	// =====================================================
	// PUT /v1/usuario — update
	// =====================================================

	@Test
	void update_quandoUsuarioValido_retorna200() throws Exception {
		when(usuarioService.readTO(1L)).thenReturn(criarUsuarioTO(1L));
		String json = USUARIO_JSON.replace("{", "{\"id\":1,");

		mockMvc.perform(put("/v1/usuario").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.id").value(1));

		verify(usuarioService).update(any(Usuario.class));
	}

	// =====================================================
	// DELETE /v1/usuario/{id} — delete
	// =====================================================

	@Test
	void delete_quandoIdExiste_retorna200() throws Exception {
		mockMvc.perform(delete("/v1/usuario/1"))
				.andExpect(status().isOk());

		verify(usuarioService).delete(1L);
	}

	// =====================================================
	// POST /v1/usuario/paged/filtro
	// =====================================================

	@Test
	void filterPagedPost_retornaPaginaComDados() throws Exception {
		when(usuarioService.listFilteredAndPaged(any(), any()))
				.thenReturn(new PageImpl<>(List.of(criarUsuarioTO(1L)), PageRequest.of(0, 10), 1));

		mockMvc.perform(post("/v1/usuario/paged/filtro")
						.contentType(MediaType.APPLICATION_JSON)
						.header("page", 1)
						.header("pageSize", 10)
						.content("{\"nome\":\"maria\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page.actualPage").value(1))
				.andExpect(jsonPath("$.page.count").value(1))
				.andExpect(jsonPath("$.data[0].id").value(1));
	}

	// =====================================================
	// Helpers privados
	// =====================================================

	private static Usuario criarUsuario(Long id) {
		Usuario usuario = new Usuario();
		usuario.setId(id);
		usuario.setNome("Maria Silva");
		usuario.setDataNascimento(LocalDate.of(1990, 5, 10));
		usuario.setEmail("maria@exemplo.com");
		usuario.setSenha("hash");
		usuario.setUf("SP");
		usuario.setLogradouro("Rua A");
		usuario.setNumero("10");
		return usuario;
	}

	private static UsuarioTO criarUsuarioTO(Long id) {
		UsuarioTO to = new UsuarioTO();
		to.setId(id);
		to.setNome("Maria Silva");
		return to;
	}
}
