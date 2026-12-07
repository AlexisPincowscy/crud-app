package com.alexispincowscy.crud.api.converter;

import org.springframework.stereotype.Component;

import com.alexispincowscy.crud.api.model.Usuario;
import com.alexispincowscy.crud.api.to.UsuarioTO;
import com.alexispincowscy.crud.arquitetura.converter.DTOConverter;

@Component
public class UsuarioConverter implements DTOConverter<Usuario, UsuarioTO> {

	@Override
	public UsuarioTO toDataTransferObject(Usuario entity) {
		UsuarioTO to = new UsuarioTO();
		to.setId(entity.getId());
		to.setNome(entity.getNome());
		to.setDataNascimento(entity.getDataNascimento());
		to.setEmail(entity.getEmail());
		to.setUf(entity.getUf());
		to.setLogradouro(entity.getLogradouro());
		to.setNumero(entity.getNumero());
		to.setDataCriacao(entity.getDataCriacao());
		to.setDataAtualizacao(entity.getDataAtualizacao());
		return to;
	}
}
