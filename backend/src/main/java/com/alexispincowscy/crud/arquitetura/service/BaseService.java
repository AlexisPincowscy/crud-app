package com.alexispincowscy.crud.arquitetura.service;

import java.util.List;

import com.alexispincowscy.crud.arquitetura.exception.BusinessException;
import com.alexispincowscy.crud.arquitetura.model.BaseModel;

public interface BaseService<T extends BaseModel> {

	T create(T entity) throws BusinessException;

	T read(Long id);

	boolean exists(Long id);

	void update(T entity) throws BusinessException;

	void delete(Long id) throws BusinessException;

	List<T> list();
}
