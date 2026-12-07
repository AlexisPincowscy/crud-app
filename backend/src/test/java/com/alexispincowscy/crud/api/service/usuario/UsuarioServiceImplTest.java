package com.alexispincowscy.crud.api.service.usuario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.alexispincowscy.crud.api.converter.UsuarioConverter;
import com.alexispincowscy.crud.api.model.Usuario;
import com.alexispincowscy.crud.api.repository.UsuarioRepository;
import com.alexispincowscy.crud.arquitetura.exception.BusinessException;
import com.alexispincowscy.crud.arquitetura.exception.RecordNotFoundException;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

	private static final String SENHA_VALIDA = "Senha@123";

	@Mock
	private UsuarioRepository usuarioRepository;

	@Mock
	private UsuarioConverter usuarioConverter;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UsuarioServiceImpl service;

	// =====================================================
	// create
	// =====================================================

	@Test
	void create_comSenhaValida_salvaComSenhaCriptografada() throws BusinessException {
		Usuario usuario = criarUsuario(null, SENHA_VALIDA);
		when(passwordEncoder.encode(SENHA_VALIDA)).thenReturn("hash");
		when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

		Usuario resultado = service.create(usuario);

		ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
		verify(usuarioRepository).save(captor.capture());
		assertThat(captor.getValue().getSenha()).isEqualTo("hash");
		assertThat(resultado).isSameAs(captor.getValue());
	}

	@Test
	void create_semSenha_lancaBusinessException() {
		Usuario usuario = criarUsuario(null, null);

		assertThatThrownBy(() -> service.create(usuario))
				.isInstanceOf(BusinessException.class)
				.hasMessageContaining("Senha deve ser preenchido");

		verify(usuarioRepository, never()).save(any());
	}

	@Test
	void create_comSenhaFraca_lancaBusinessException() {
		Usuario usuario = criarUsuario(null, "12345678");

		assertThatThrownBy(() -> service.create(usuario))
				.isInstanceOf(BusinessException.class)
				.hasMessageContaining("caractere especial");

		verify(usuarioRepository, never()).save(any());
	}

	@Test
	void create_comIdInformado_lancaBusinessException() {
		Usuario usuario = criarUsuario(1L, SENHA_VALIDA);
		when(passwordEncoder.encode(SENHA_VALIDA)).thenReturn("hash");

		assertThatThrownBy(() -> service.create(usuario))
				.isInstanceOf(BusinessException.class)
				.hasMessageContaining("não deve informar o identificador");

		verify(usuarioRepository, never()).save(any());
	}

	// =====================================================
	// update
	// =====================================================

	@Test
	void update_semSenha_mantemSenhaAtual() throws BusinessException {
		Usuario atual = criarUsuario(1L, "hash-atual");
		Usuario alterado = criarUsuario(1L, null);
		when(usuarioRepository.existsById(1L)).thenReturn(true);
		when(usuarioRepository.findById(1L)).thenReturn(Optional.of(atual));

		service.update(alterado);

		verify(usuarioRepository).save(alterado);
		assertThat(alterado.getSenha()).isEqualTo("hash-atual");
		verify(passwordEncoder, never()).encode(any());
	}

	@Test
	void update_comNovaSenha_criptografaSenha() throws BusinessException {
		Usuario alterado = criarUsuario(1L, SENHA_VALIDA);
		when(usuarioRepository.existsById(1L)).thenReturn(true);
		when(passwordEncoder.encode(SENHA_VALIDA)).thenReturn("hash-novo");

		service.update(alterado);

		verify(usuarioRepository).save(alterado);
		assertThat(alterado.getSenha()).isEqualTo("hash-novo");
	}

	@Test
	void update_quandoUsuarioInexistente_lancaRecordNotFoundException() {
		Usuario alterado = criarUsuario(99L, null);
		when(usuarioRepository.existsById(99L)).thenReturn(false);

		assertThatThrownBy(() -> service.update(alterado)).isInstanceOf(RecordNotFoundException.class);

		verify(usuarioRepository, never()).save(any());
	}

	// =====================================================
	// delete / readTO
	// =====================================================

	@Test
	void delete_quandoUsuarioInexistente_lancaRecordNotFoundException() {
		when(usuarioRepository.existsById(99L)).thenReturn(false);

		assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(RecordNotFoundException.class);

		verify(usuarioRepository, never()).deleteById(any());
	}

	@Test
	void readTO_quandoUsuarioInexistente_lancaRecordNotFoundException() {
		when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.readTO(99L)).isInstanceOf(RecordNotFoundException.class);
	}

	// =====================================================
	// Helpers privados
	// =====================================================

	private static Usuario criarUsuario(Long id, String senha) {
		Usuario usuario = new Usuario();
		usuario.setId(id);
		usuario.setNome("Maria Silva");
		usuario.setDataNascimento(LocalDate.of(1990, 5, 10));
		usuario.setEmail("maria@exemplo.com");
		usuario.setSenha(senha);
		usuario.setUf("SP");
		usuario.setLogradouro("Rua A");
		usuario.setNumero("10");
		return usuario;
	}
}
