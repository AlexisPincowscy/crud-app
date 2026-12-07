package com.alexispincowscy.crud.arquitetura.pagination;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public final class PageableFactory {

	private PageableFactory() {
	}

	public static Pageable from(int page, int pageSize) {
		return PageRequest.of(page - 1, pageSize);
	}
}
