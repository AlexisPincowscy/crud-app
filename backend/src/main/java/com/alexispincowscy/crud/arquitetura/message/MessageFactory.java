package com.alexispincowscy.crud.arquitetura.message;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

@Component
public class MessageFactory {

	private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

	@Autowired
	private MessageSource messageSource;

	public Message info(String code) {
		return new Message(MessageCategory.INFO, code, resolve(code));
	}

	public Message warn(String code) {
		return new Message(MessageCategory.WARN, code, resolve(code));
	}

	public Message error(String code) {
		return new Message(MessageCategory.ERROR, code, resolve(code));
	}

	private String resolve(String code) {
		return messageSource.getMessage(code, null, code, PT_BR);
	}
}
