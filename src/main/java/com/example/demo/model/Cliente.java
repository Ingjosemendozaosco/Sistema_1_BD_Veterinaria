package com.example.demo.model;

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

@Entity
@Table(name = "CLIENTE")
public class Cliente {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IDCLIENTE")
	private Integer idcliente;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "IDPERSONA", referencedColumnName = "IDPERSONA")
	private Persona persona;

	@Column(name = "IDEMPRESA")
	private Integer idempresa;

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

	public Cliente() {
	}

	public Integer getIdcliente() {
		return idcliente;
	}

	public void setIdcliente(Integer idcliente) {
		this.idcliente = idcliente;
	}

	public Persona getPersona() {
		return persona;
	}

	public void setPersona(Persona persona) {
		this.persona = persona;
	}

	public Integer getIdempresa() {
		return idempresa;
	}

	public void setIdempresa(Integer idempresa) {
		this.idempresa = idempresa;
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
