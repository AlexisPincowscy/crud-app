package com.alexispincowscy.crud.api.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.alexispincowscy.crud.api.model.Usuario;
import com.alexispincowscy.crud.api.specification.UsuarioSpec;
import com.alexispincowscy.crud.api.to.filtro.FiltroUsuarioTO;
import com.alexispincowscy.crud.arquitetura.repository.RepositoryTestBase;

class UsuarioRepositoryTest extends RepositoryTestBase {

	@Autowired
	private UsuarioRepository repository;

	// =====================================================
	// findAll / findById
	// =====================================================

	@Test
	void findAll_retornaListaVaziaQuandoSemRegistros() {
		assertThat(repository.findAll()).isEmpty();
	}

	@Test
	void save_preencheIdEDataCriacao() {
		Usuario usuario = persistUsuario("Maria Silva", "maria@exemplo.com");
		em.flush();
		em.clear();

		Usuario result = repository.findById(usuario.getId()).orElseThrow();

		assertThat(result.getNome()).isEqualTo("Maria Silva");
		assertThat(result.getDataCriacao()).isNotNull();
	}

	@Test
	void findById_retornaVazioQuandoIdInexistente() {
		assertThat(repository.findById(99999L)).isEmpty();
	}

	// =====================================================
	// UsuarioSpec.findByCriteria
	// =====================================================

	@Test
	void findByCriteria_buscaPorNomeIgnorandoAcentoECaixa() {
		persistUsuario("José Araújo", "jose@exemplo.com");
		persistUsuario("Ana Lima", "ana@exemplo.com");

		FiltroUsuarioTO filtro = new FiltroUsuarioTO();
		filtro.setNome("jose arau");

		Page<Usuario> result = repository.findAll(UsuarioSpec.findByCriteria(filtro), PageRequest.of(0, 10));

		assertThat(result.getContent()).extracting(Usuario::getNome).containsExactly("José Araújo");
	}

	@Test
	void findByCriteria_semFiltroRetornaTodosPaginados() {
		persistUsuario("Ana Lima", "ana@exemplo.com");
		persistUsuario("Bruno Costa", "bruno@exemplo.com");
		persistUsuario("Carla Dias", "carla@exemplo.com");

		Page<Usuario> result = repository.findAll(UsuarioSpec.findByCriteria(new FiltroUsuarioTO()), PageRequest.of(0, 2));

		assertThat(result.getContent()).hasSize(2);
		assertThat(result.getTotalElements()).isEqualTo(3);
	}

	// =====================================================
	// Helpers privados
	// =====================================================

	private Usuario persistUsuario(String nome, String email) {
		Usuario usuario = new Usuario();
		usuario.setNome(nome);
		usuario.setDataNascimento(LocalDate.of(1990, 5, 10));
		usuario.setEmail(email);
		usuario.setSenha("hash");
		usuario.setUf("SP");
		usuario.setLogradouro("Rua A");
		usuario.setNumero("10");
		return em.persist(usuario);
	}
}
