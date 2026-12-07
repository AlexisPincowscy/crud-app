package com.alexispincowscy.crud.arquitetura.converter;

import java.util.Collection;
import java.util.List;

public interface DTOConverter<E, T> {

	T toDataTransferObject(E entity);

	default List<T> toDataTransferObjectList(Collection<E> entities) {
		return entities.stream().map(this::toDataTransferObject).toList();
	}
}
