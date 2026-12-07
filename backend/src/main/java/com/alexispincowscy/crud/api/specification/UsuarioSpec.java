package com.alexispincowscy.crud.api.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import com.alexispincowscy.crud.api.model.Usuario;
import com.alexispincowscy.crud.api.to.filtro.FiltroUsuarioTO;

import jakarta.persistence.criteria.Predicate;

public final class UsuarioSpec {

	private UsuarioSpec() {
	}

	public static Specification<Usuario> findByCriteria(FiltroUsuarioTO criteria) {
		return (root, query, cb) -> {
			if (criteria == null) {
				return cb.conjunction();
			}

			List<Predicate> predicates = new ArrayList<>();

			if (StringUtils.hasText(criteria.getNome())) {
				predicates.add(cb.like(SpecUtil.accentless(cb, root.get("nome")),
						"%" + SpecUtil.accentless(criteria.getNome()) + "%"));
			}
			if (StringUtils.hasText(criteria.getEmail())) {
				predicates.add(cb.like(cb.upper(root.get("email")),
						"%" + criteria.getEmail().trim().toUpperCase() + "%"));
			}

			return predicates.isEmpty()
					? cb.conjunction()
					: cb.or(predicates.toArray(new Predicate[0]));
		};
	}
}
