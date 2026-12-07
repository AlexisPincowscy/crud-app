package com.alexispincowscy.crud.api.service.usuario;

import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.alexispincowscy.crud.api.converter.UsuarioConverter;
import com.alexispincowscy.crud.api.model.Usuario;
import com.alexispincowscy.crud.api.repository.UsuarioRepository;
import com.alexispincowscy.crud.api.service.UsuarioService;
import com.alexispincowscy.crud.api.specification.UsuarioSpec;
import com.alexispincowscy.crud.api.to.UsuarioTO;
import com.alexispincowscy.crud.api.to.filtro.FiltroUsuarioTO;
import com.alexispincowscy.crud.arquitetura.exception.BusinessException;
import com.alexispincowscy.crud.arquitetura.service.impl.BaseServiceImpl;

@Service
public class UsuarioServiceImpl extends BaseServiceImpl<Usuario> implements UsuarioService {

	private static final Pattern POLITICA_SENHA = Pattern.compile("^(?=.*[A-Za-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).{8,128}$");

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private UsuarioConverter usuarioConverter;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	protected UsuarioRepository repository() {
		return usuarioRepository;
	}

	@Override
	@Transactional
	public Usuario create(Usuario usuario) throws BusinessException {
		if (!StringUtils.hasText(usuario.getSenha())) {
			throw new BusinessException("O campo Senha deve ser preenchido.");
		}
		usuario.setSenha(criptografarSenha(usuario.getSenha()));
		return super.create(usuario);
	}

	@Override
	protected void onBeforeUpdate(Usuario usuario) throws BusinessException {
		if (StringUtils.hasText(usuario.getSenha())) {
			usuario.setSenha(criptografarSenha(usuario.getSenha()));
		} else {
			usuario.setSenha(read(usuario.getId()).getSenha());
		}
	}

	@Override
	@Transactional(readOnly = true)
	public Page<UsuarioTO> listFilteredAndPaged(FiltroUsuarioTO filtro, Pageable pageable) {
		return repository().findAll(UsuarioSpec.findByCriteria(filtro), pageable)
				.map(usuarioConverter::toDataTransferObject);
	}

	@Override
	@Transactional(readOnly = true)
	public UsuarioTO readTO(Long id) {
		return usuarioConverter.toDataTransferObject(read(id));
	}

	private String criptografarSenha(String senha) throws BusinessException {
		if (!POLITICA_SENHA.matcher(senha).matches()) {
			throw new BusinessException("A senha deve ter de 8 a 128 caracteres, com letras, números e um caractere especial.");
		}
		return passwordEncoder.encode(senha);
	}
}
