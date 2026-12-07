package com.alexispincowscy.crud.arquitetura.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.alexispincowscy.crud.arquitetura.exception.BusinessException;
import com.alexispincowscy.crud.arquitetura.model.BaseModel;
import com.alexispincowscy.crud.arquitetura.service.BaseService;

public abstract class CrudController<T extends BaseModel, S extends BaseService<T>> extends BaseController<T, S> {

	public ResponseEntity<?> create(T entity) throws BusinessException {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("data", service().create(entity));
		response.put("message", messageFactory.info("INF_001"));
		return buildResponseOk(response);
	}

	public ResponseEntity<?> read(Long id) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("data", service().read(id));
		response.put("message", messageFactory.info("INF_002"));
		return buildResponseOk(response);
	}

	public ResponseEntity<?> update(T entity) throws BusinessException {
		service().update(entity);
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("data", entity);
		response.put("message", messageFactory.info("INF_003"));
		return buildResponseOk(response);
	}

	public ResponseEntity<?> delete(Long id) throws BusinessException {
		service().delete(id);
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("message", messageFactory.info("INF_004"));
		return buildResponseOk(response);
	}

	public ResponseEntity<?> list() {
		return prepareResponseList(service().list());
	}
}
