package com.alexispincowscy.crud.api.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.alexispincowscy.crud.api.model.Usuario;
import com.alexispincowscy.crud.api.to.UsuarioTO;
import com.alexispincowscy.crud.api.to.filtro.FiltroUsuarioTO;
import com.alexispincowscy.crud.arquitetura.service.BaseService;

public interface UsuarioService extends BaseService<Usuario> {

	Page<UsuarioTO> listFilteredAndPaged(FiltroUsuarioTO filtro, Pageable pageable);

	UsuarioTO readTO(Long id);
}
