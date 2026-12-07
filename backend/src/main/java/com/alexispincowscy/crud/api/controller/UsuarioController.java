package com.alexispincowscy.crud.api.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.alexispincowscy.crud.api.converter.UsuarioConverter;
import com.alexispincowscy.crud.api.model.Usuario;
import com.alexispincowscy.crud.api.service.UsuarioService;
import com.alexispincowscy.crud.api.to.filtro.FiltroUsuarioTO;
import com.alexispincowscy.crud.arquitetura.controller.CrudController;
import com.alexispincowscy.crud.arquitetura.exception.BusinessException;
import com.alexispincowscy.crud.arquitetura.pagination.PageableFactory;

import jakarta.validation.Valid;

@RestController
public class UsuarioController extends CrudController<Usuario, UsuarioService> {

	private static final String API_PATH = "/v1/usuario";

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private UsuarioConverter usuarioConverter;

	@Override
	protected UsuarioService service() {
		return usuarioService;
	}

	@PostMapping(API_PATH)
	@Override
	public ResponseEntity<?> create(@Valid @RequestBody Usuario usuario) throws BusinessException {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("data", usuarioConverter.toDataTransferObject(service().create(usuario)));
		response.put("message", messageFactory.info("INF_001"));
		return buildResponseOk(response);
	}

	@PutMapping(API_PATH)
	@Override
	public ResponseEntity<?> update(@Valid @RequestBody Usuario usuario) throws BusinessException {
		service().update(usuario);
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("data", service().readTO(usuario.getId()));
		response.put("message", messageFactory.info("INF_003"));
		return buildResponseOk(response);
	}

	@DeleteMapping(API_PATH + "/{id}")
	@Override
	public ResponseEntity<?> delete(@PathVariable("id") Long id) throws BusinessException {
		return super.delete(id);
	}

	@GetMapping(API_PATH + "/{id}")
	@Override
	public ResponseEntity<?> read(@PathVariable("id") Long id) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("data", service().readTO(id));
		response.put("message", messageFactory.info("INF_002"));
		return buildResponseOk(response);
	}

	@GetMapping(API_PATH)
	@Override
	public ResponseEntity<?> list() {
		return prepareResponseList(usuarioConverter.toDataTransferObjectList(service().list()));
	}

	@PostMapping(API_PATH + "/paged/filtro")
	public ResponseEntity<?> filterPagedPost(@RequestBody FiltroUsuarioTO filtro,
			@RequestHeader("page") int page, @RequestHeader("pageSize") int pageSize) {
		Pageable pageable = PageableFactory.from(page, pageSize);
		return prepareResponseList(service().listFilteredAndPaged(filtro, pageable));
	}
}
