package com.alexispincowscy.crud.api.to;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioTO implements Serializable {

	private static final long serialVersionUID = -2610498321766015842L;

	private Long id;
	private String nome;
	private LocalDate dataNascimento;
	private String email;
	private String uf;
	private String logradouro;
	private String numero;
	private LocalDateTime dataCriacao;
	private LocalDateTime dataAtualizacao;
}
