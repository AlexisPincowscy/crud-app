package com.alexispincowscy.crud.arquitetura.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

import com.alexispincowscy.crud.arquitetura.message.MessageFactory;
import com.alexispincowscy.crud.arquitetura.model.BaseModel;
import com.alexispincowscy.crud.arquitetura.pagination.PageObject;
import com.alexispincowscy.crud.arquitetura.service.BaseService;

public abstract class BaseController<T extends BaseModel, S extends BaseService<T>> {

	@Autowired
	protected MessageFactory messageFactory;

	protected abstract S service();

	protected ResponseEntity<Map<String, Object>> prepareResponseList(List<?> list) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("message", messageFactory.info("INF_000"));
		response.put("total", list.size());
		response.put("data", list);
		return buildResponseOk(response);
	}

	protected ResponseEntity<Map<String, Object>> prepareResponseList(Page<?> page) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("message", messageFactory.info("INF_000"));
		response.put("page", new PageObject(page));
		response.put("data", page.getContent());
		return buildResponseOk(response);
	}

	protected ResponseEntity<Map<String, Object>> buildResponseOk(Map<String, Object> response) {
		return ResponseEntity.ok(response);
	}
}
