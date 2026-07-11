package com.example.demo.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "PERSONA")
public class Persona {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDPERSONA")
	private Integer idpersona;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "IDDISTRITO", referencedColumnName = "IDDISTRITO")
	private Distrito distrito;

	@Column(name = "NOMBRE", length = 30)
	@NotBlank(message = "El nombre es obligatorio")
	@Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$", message = "El nombre solo debe contener letras")
	private String nombre;

	@Column(name = "APE_PATERNO", length = 30)
	@NotBlank(message = "El apellido paterno es obligatorio")
	@Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$", message = "El apellido paterno solo debe contener letras")
	private String apePaterno;

	@Column(name = "APE_MATERNO", length = 30)
	@NotBlank(message = "El apellido materno es obligatorio")
	@Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ ]+$", message = "El apellido materno solo debe contener letras")
	private String apeMaterno;

	@Column(name = "FECHNAC")
	@PastOrPresent(message = "La fecha de nacimiento no puede ser futura")
	private LocalDate fechnac;

	@Column(name = "DIRECCION", length = 120)
	private String direccion;

	@Column(name = "DNI", length = 8)
	@NotBlank(message = "El DNI es obligatorio")
	@Pattern(regexp = "\\d{8}", message = "El DNI debe tener exactamente 8 digitos")
	private String dni;

	@Column(name = "GENERO", length = 1)
	private String genero;

	@Column(name = "CELULAR", length = 10)
	@NotBlank(message = "El celular es obligatorio")
	@Pattern(regexp = "\\d{9}", message = "El celular debe tener exactamente 9 digitos")
	private String celular;

	@Column(name = "CORREO", length = 30)
	private String correo;

	@Column(name = "EST_CIVIL", length = 2)
	private String estCivil;

	// ===== Campos de auditoria (comunes a casi todas las tablas) =====
	@Column(name = "USUCRE", length = 30)
	private String usucre;

	@Column(name = "PCCRE", length = 30)
	private String pccre;

	@Column(name = "FECCRE")
	private LocalDateTime feccre;

	@Column(name = "USUMOD", length = 30)
	private String usumod;

	@Column(name = "PCMOD", length = 30)
	private String pcmod;

	@Column(name = "FECMOD")
	private LocalDateTime fecmod;

	@Column(name = "ESTADO", length = 1)
	private String estado;

	public Persona() {
	}

	public Integer getIdpersona() {
		return idpersona;
	}

	public void setIdpersona(Integer idpersona) {
		this.idpersona = idpersona;
	}

	public Distrito getDistrito() {
		return distrito;
	}

	public void setDistrito(Distrito distrito) {
		this.distrito = distrito;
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

	public LocalDate getFechnac() {
		return fechnac;
	}

	public void setFechnac(LocalDate fechnac) {
		this.fechnac = fechnac;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getDni() {
		return dni;
	}

	public void setDni(String dni) {
		this.dni = dni;
	}

	public String getGenero() {
		return genero;
	}

	public void setGenero(String genero) {
		this.genero = genero;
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

	public String getUsucre() {
		return usucre;
	}

	public void setUsucre(String usucre) {
		this.usucre = usucre;
	}

	public String getPccre() {
		return pccre;
	}

	public void setPccre(String pccre) {
		this.pccre = pccre;
	}

	public LocalDateTime getFeccre() {
		return feccre;
	}

	public void setFeccre(LocalDateTime feccre) {
		this.feccre = feccre;
	}

	public String getUsumod() {
		return usumod;
	}

	public void setUsumod(String usumod) {
		this.usumod = usumod;
	}

	public String getPcmod() {
		return pcmod;
	}

	public void setPcmod(String pcmod) {
		this.pcmod = pcmod;
	}

	public LocalDateTime getFecmod() {
		return fecmod;
	}

	public void setFecmod(LocalDateTime fecmod) {
		this.fecmod = fecmod;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String estado) {
		this.estado = estado;
	}
}
