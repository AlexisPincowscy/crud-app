package com.alexispincowscy.crud.api.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.alexispincowscy.crud.arquitetura.exception.BusinessException;
import com.alexispincowscy.crud.arquitetura.exception.RecordNotFoundException;
import com.alexispincowscy.crud.arquitetura.message.Message;
import com.alexispincowscy.crud.arquitetura.message.MessageCategory;
import com.alexispincowscy.crud.arquitetura.message.MessageFactory;

@RestControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger LOG = LoggerFactory.getLogger(RestResponseEntityExceptionHandler.class);

	@Autowired
	private MessageFactory messageFactory;

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<Message> handleBusinessException(BusinessException e) {
		return ResponseEntity.badRequest().body(new Message(MessageCategory.ERROR, null, e.getMessage()));
	}

	@ExceptionHandler(RecordNotFoundException.class)
	public ResponseEntity<Message> handleRecordNotFoundException(RecordNotFoundException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(messageFactory.warn("WAR_005"));
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Message> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
		return ResponseEntity.badRequest().body(messageFactory.error("ERR_006"));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Message> handleDefaultException(Exception e) {
		LOG.error(e.getMessage(), e);
		return ResponseEntity.internalServerError().body(messageFactory.error("ERR_000"));
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		FieldError fieldError = ex.getBindingResult().getFieldError();
		Message message = fieldError == null
				? messageFactory.error("ERR_006")
				: new Message(MessageCategory.ERROR, null, fieldError.getDefaultMessage());
		return ResponseEntity.status(status).headers(headers).body(message);
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
			HttpStatusCode statusCode, WebRequest request) {
		String code = statusCode.is4xxClientError() ? "ERR_006" : "ERR_000";
		return ResponseEntity.status(statusCode).headers(headers).body(messageFactory.error(code));
	}
}
