package com.alexispincowscy.crud.arquitetura.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.transaction.annotation.Transactional;

import com.alexispincowscy.crud.arquitetura.exception.BusinessException;
import com.alexispincowscy.crud.arquitetura.exception.RecordNotFoundException;
import com.alexispincowscy.crud.arquitetura.model.BaseModel;
import com.alexispincowscy.crud.arquitetura.service.BaseService;

public abstract class BaseServiceImpl<T extends BaseModel> implements BaseService<T> {

	protected abstract CrudRepository<T, Long> repository();

	@Override
	@Transactional
	public T create(T entity) throws BusinessException {
		if (entity.getId() != null) {
			throw new BusinessException("Um novo registro não deve informar o identificador.");
		}
		return repository().save(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public T read(Long id) {
		return repository().findById(id).orElseThrow(RecordNotFoundException::new);
	}

	@Override
	@Transactional(readOnly = true)
	public boolean exists(Long id) {
		return repository().existsById(id);
	}

	@Override
	@Transactional
	public void update(T entity) throws BusinessException {
		if (entity.getId() == null) {
			throw new BusinessException("O identificador do registro deve ser informado.");
		}
		if (!exists(entity.getId())) {
			throw new RecordNotFoundException();
		}
		onBeforeUpdate(entity);
		repository().save(entity);
	}

	protected void onBeforeUpdate(T entity) throws BusinessException {
		// hook
	}

	@Override
	@Transactional
	public void delete(Long id) throws BusinessException {
		if (!exists(id)) {
			throw new RecordNotFoundException();
		}
		onBeforeDelete(id);
		repository().deleteById(id);
	}

	protected void onBeforeDelete(Long id) throws BusinessException {
		// hook
	}

	@Override
	@Transactional(readOnly = true)
	public List<T> list() {
		List<T> list = new ArrayList<>();
		repository().findAll().forEach(list::add);
		return list;
	}
}
