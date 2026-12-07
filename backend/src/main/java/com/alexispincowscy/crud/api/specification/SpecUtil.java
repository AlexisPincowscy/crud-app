package com.alexispincowscy.crud.api.specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;

public final class SpecUtil {

	private static final String COM_ACENTO = "ÁÀÃÂÄÉÈÊËÍÌÎÏÓÒÕÔÖÚÙÛÜÇÑ";
	private static final String SEM_ACENTO = "AAAAAEEEEIIIIOOOOOUUUUCN";

	private SpecUtil() {
	}

	public static Expression<String> accentless(CriteriaBuilder cb, Path<String> field) {
		return cb.function("TRANSLATE", String.class, cb.upper(field), cb.literal(COM_ACENTO), cb.literal(SEM_ACENTO));
	}

	public static String accentless(String value) {
		String upper = value.trim().toUpperCase();
		StringBuilder result = new StringBuilder(upper.length());
		for (char c : upper.toCharArray()) {
			int index = COM_ACENTO.indexOf(c);
			result.append(index < 0 ? c : SEM_ACENTO.charAt(index));
		}
		return result.toString();
	}
}
