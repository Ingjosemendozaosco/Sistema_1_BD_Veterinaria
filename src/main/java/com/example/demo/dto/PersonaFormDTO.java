package com.example.demo.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos del formulario del CRUD de personas del panel admin.
 * Combina campos de PERSONA + USUARIO.
 *
 * Se usa tanto para crear como para editar:
 *  - En edicion, {@code idpersona} viene poblada y {@code idusuario} puede venir
 *    poblada si la persona ya tiene un usuario asociado.
 *  - {@code clave} es opcional en edicion (solo se actualiza si el admin la llena).
 */
public class PersonaFormDTO {

    // ===== Identificadores =====
    private Integer idpersona;
    private Integer idusuario;

    // ===== Datos personales (PERSONA) =====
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
    private String estado;

    // ===== Datos de acceso (USUARIO) =====
    /**
     * Logeo (nombre de usuario). Requerido solo al crear.
     * En edicion puede venir vacio si no se quiere modificar.
     */
    @Size(max = 30, message = "El usuario no puede tener mas de 30 caracteres")
    private String logeo;

    /**
     * Clave en texto plano. Opcional en edicion (si viene vacia NO se cambia).
     * En creacion se valida en el controller.
     */
    @Size(min = 4, max = 20, message = "La clave debe tener entre 4 y 20 caracteres")
    private String clave;

    /** Campo de confirmacion de clave (no se persiste, solo se compara). */
    private String confirmarClave;

    /** Si viene nulo, el service asigna el tipo por defecto (ID 6 - Cliente). */
    private Integer idtipoAcceso;

    /** Solo de lectura en la vista: nombre del tipo de acceso actual. */
    private String nomtipoAccesoActual;

    // ===== Auditoria (no se envia al cliente, se rellena en el controller) =====
    private String usucre;
    private String pccre;
    private LocalDateTime feccre;
    private String usumod;
    private String pcmod;
    private LocalDateTime fecmod;

    public PersonaFormDTO() {
    }

    // ===== Getters / Setters =====

    public Integer getIdpersona() { return idpersona; }
    public void setIdpersona(Integer idpersona) { this.idpersona = idpersona; }

    public Integer getIdusuario() { return idusuario; }
    public void setIdusuario(Integer idusuario) { this.idusuario = idusuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApePaterno() { return apePaterno; }
    public void setApePaterno(String apePaterno) { this.apePaterno = apePaterno; }

    public String getApeMaterno() { return apeMaterno; }
    public void setApeMaterno(String apeMaterno) { this.apeMaterno = apeMaterno; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public LocalDate getFechnac() { return fechnac; }
    public void setFechnac(LocalDate fechnac) { this.fechnac = fechnac; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getEstCivil() { return estCivil; }
    public void setEstCivil(String estCivil) { this.estCivil = estCivil; }

    public Integer getIddistrito() { return iddistrito; }
    public void setIddistrito(Integer iddistrito) { this.iddistrito = iddistrito; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getLogeo() { return logeo; }
    public void setLogeo(String logeo) { this.logeo = logeo; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public String getConfirmarClave() { return confirmarClave; }
    public void setConfirmarClave(String confirmarClave) { this.confirmarClave = confirmarClave; }

    public Integer getIdtipoAcceso() { return idtipoAcceso; }
    public void setIdtipoAcceso(Integer idtipoAcceso) { this.idtipoAcceso = idtipoAcceso; }

    public String getNomtipoAccesoActual() { return nomtipoAccesoActual; }
    public void setNomtipoAccesoActual(String nomtipoAccesoActual) { this.nomtipoAccesoActual = nomtipoAccesoActual; }

    public String getUsucre() { return usucre; }
    public void setUsucre(String usucre) { this.usucre = usucre; }

    public String getPccre() { return pccre; }
    public void setPccre(String pccre) { this.pccre = pccre; }

    public LocalDateTime getFeccre() { return feccre; }
    public void setFeccre(LocalDateTime feccre) { this.feccre = feccre; }

    public String getUsumod() { return usumod; }
    public void setUsumod(String usumod) { this.usumod = usumod; }

    public String getPcmod() { return pcmod; }
    public void setPcmod(String pcmod) { this.pcmod = pcmod; }

    public LocalDateTime getFecmod() { return fecmod; }
    public void setFecmod(LocalDateTime fecmod) { this.fecmod = fecmod; }
}
