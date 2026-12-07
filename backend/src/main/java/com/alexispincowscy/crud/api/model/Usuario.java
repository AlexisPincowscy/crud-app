package com.alexispincowscy.crud.api.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.alexispincowscy.crud.arquitetura.model.BaseModel;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(schema = "dbo", name = "USUARIO")
public class Usuario extends BaseModel {

	private static final long serialVersionUID = 5839146217074539281L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID_USUARIO", nullable = false)
	private Long id;

	@NotBlank(message = "O campo Nome deve ser preenchido.")
	@Size(min = 3, max = 255, message = "O campo Nome deve possuir entre 3 e 255 caracteres.")
	@Column(name = "NM_USUARIO", nullable = false, length = 255)
	private String nome;

	@NotNull(message = "O campo Data de nascimento deve ser preenchido.")
	@PastOrPresent(message = "O campo Data de nascimento não pode ser uma data futura.")
	@Column(name = "DT_NASCIMENTO", nullable = false)
	private LocalDate dataNascimento;

	@NotBlank(message = "O campo E-mail deve ser preenchido.")
	@Email(message = "O campo E-mail deve ser um endereço de e-mail válido.")
	@Size(max = 255, message = "O campo E-mail deve possuir no máximo 255 caracteres.")
	@Column(name = "DS_EMAIL", nullable = false, length = 255)
	private String email;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@Column(name = "DS_SENHA", nullable = false, length = 255)
	private String senha;

	@NotNull(message = "O campo UF deve ser preenchido.")
	@Pattern(regexp = "AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO",
			message = "O campo UF deve ser a sigla de um estado brasileiro.")
	@Column(name = "SG_UF", nullable = false, length = 2)
	private String uf;

	@NotBlank(message = "O campo Logradouro deve ser preenchido.")
	@Size(max = 255, message = "O campo Logradouro deve possuir no máximo 255 caracteres.")
	@Column(name = "DS_LOGRADOURO", nullable = false, length = 255)
	private String logradouro;

	@NotNull(message = "O campo Número deve ser preenchido.")
	@Pattern(regexp = "[0-9]{1,32}", message = "O campo Número deve possuir de 1 a 32 dígitos.")
	@Column(name = "DS_NUMERO", nullable = false, length = 32)
	private String numero;

	@CreationTimestamp
	@Column(name = "DT_CRIACAO", nullable = false, updatable = false)
	private LocalDateTime dataCriacao;

	@UpdateTimestamp
	@Column(name = "DT_ATUALIZACAO")
	private LocalDateTime dataAtualizacao;
}
