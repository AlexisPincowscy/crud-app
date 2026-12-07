package com.alexispincowscy.crud.arquitetura.pagination;

import org.springframework.data.domain.Page;

public record PageObject(int actualPage, int pages, long count) {

	public PageObject(Page<?> page) {
		this(page.getNumber() + 1, page.getTotalPages(), page.getTotalElements());
	}
}
