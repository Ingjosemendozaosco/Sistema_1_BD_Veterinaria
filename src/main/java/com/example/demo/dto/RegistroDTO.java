package com.example.demo.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que se piden en el formulario de registro publico.
 * Combina campos de PERSONA + USUARIO + SEGURIDAD.
 */
public class RegistroDTO {

	// --- Datos personales (PERSONA) ---
	@NotBlank(message = "El nombre es obligatorio")
	@Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$", message = "El nombre solo debe contener letras")
	private String nombre;

	@NotBlank(message = "El apellido paterno es obligatorio")
	@Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$", message = "El apellido paterno solo debe contener letras")
	private String apePaterno;

	@NotBlank(message = "El apellido materno es obligatorio")
	@Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$", message = "El apellido materno solo debe contener letras")
	private String apeMaterno;

	@NotBlank(message = "El DNI es obligatorio")
	@Size(min = 8, max = 8, message = "El DNI debe tener 8 digitos")
	@Pattern(regexp = "\\d{8}", message = "El DNI debe tener exactamente 8 digitos")
	private String dni;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
	private LocalDate fechnac;
	private String genero;
	private String direccion;

	@NotBlank(message = "El celular es obligatorio")
	@Pattern(regexp = "\\d{9}", message = "El celular debe tener exactamente 9 digitos")
	private String celular;

	@Email(message = "El correo no es valido")
	private String correo;
	private String estCivil;
	private Integer iddistrito;

	// --- Datos de acceso (USUARIO + SEGURIDAD) ---
	@NotBlank(message = "El usuario es obligatorio")
	private String logeo;

	@NotBlank(message = "La clave es obligatoria")
	@Size(min = 4, max = 20, message = "La clave debe tener entre 4 y 20 caracteres")
	private String clave;

	private Integer idtipoAcceso;

	public RegistroDTO() {
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApePaterno() {
		return apePaterno;
	}

	public void setApePaterno(String apePaterno) {
		this.apePaterno = apePaterno;
	}

	public String getApeMaterno() {
		return apeMaterno;
	}

	public void setApeMaterno(String apeMaterno) {
		this.apeMaterno = apeMaterno;
	}

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public LocalDate getFechnac() {
		return fechnac;
	}

	public void setFechnac(LocalDate fechnac) {
		this.fechnac = fechnac;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getCelular() {
		return celular;
	}

	public void setCelular(String celular) {
		this.celular = celular;
	}

	public String getCorreo() {
		return correo;
	}

	public void setCorreo(String correo) {
		this.correo = correo;
	}

	public String getEstCivil() {
		return estCivil;
	}

	public void setEstCivil(String estCivil) {
		this.estCivil = estCivil;
	}

	public Integer getIddistrito() {
		return iddistrito;
	}

	public void setIddistrito(Integer iddistrito) {
		this.iddistrito = iddistrito;
	}

	public String getLogeo() {
		return logeo;
	}

	public void setLogeo(String logeo) {
		this.logeo = logeo;
	}

	public String getClave() {
		return clave;
	}

	public void setClave(String clave) {
		this.clave = clave;
	}

	public Integer getIdtipoAcceso() {
		return idtipoAcceso;
	}

	public void setIdtipoAcceso(Integer idtipoAcceso) {
		this.idtipoAcceso = idtipoAcceso;
	}
}
