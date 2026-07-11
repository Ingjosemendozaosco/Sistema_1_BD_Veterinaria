package com.example.demo.service;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.RegistroDTO;
import com.example.demo.model.Cliente;
import com.example.demo.model.Distrito;
import com.example.demo.model.Persona;
import com.example.demo.model.TipoAcceso;
import com.example.demo.model.Usuario;
import com.example.demo.repository.ClienteRepository;
import com.example.demo.repository.DistritoRepository;
import com.example.demo.repository.PersonaRepository;
import com.example.demo.repository.TipoAccesoRepository;
import com.example.demo.repository.UsuarioRepository;

@Service
public class RegistroService {

	private static final int TIPO_ACCESO_POR_DEFECTO = 6;

	private final PersonaRepository personaRepository;
	private final ClienteRepository clienteRepository;
	private final UsuarioRepository usuarioRepository;
	private final TipoAccesoRepository tipoAccesoRepository;
	private final DistritoRepository distritoRepository;
	private final PasswordEncoder passwordEncoder;

	public RegistroService(PersonaRepository personaRepository,
			ClienteRepository clienteRepository,
			UsuarioRepository usuarioRepository,
			TipoAccesoRepository tipoAccesoRepository,
			DistritoRepository distritoRepository,
			PasswordEncoder passwordEncoder) {
		this.personaRepository = personaRepository;
		this.clienteRepository = clienteRepository;
		this.usuarioRepository = usuarioRepository;
		this.tipoAccesoRepository = tipoAccesoRepository;
		this.distritoRepository = distritoRepository;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * Registra un nuevo usuario en una sola transaccion:
	 * 1. Guarda la PERSONA
	 * 2. Crea el CLIENTE enlazado a esa persona
	 * 3. Crea el USUARIO con la clave hasheada en USUARIO.CLAVE
	 */
	@Transactional
	public void registrar(RegistroDTO dto) {
		// 1) Persona
		Persona persona = new Persona();
		persona.setNombre(dto.getNombre());
		persona.setApePaterno(dto.getApePaterno());
		persona.setApeMaterno(dto.getApeMaterno());
		persona.setDni(dto.getDni());
		persona.setFechnac(dto.getFechnac());
		persona.setGenero(dto.getGenero());
		persona.setDireccion(dto.getDireccion());
		persona.setCelular(dto.getCelular());
		persona.setCorreo(dto.getCorreo());
		persona.setEstCivil(dto.getEstCivil());
		persona.setUsucre(dto.getLogeo());
		persona.setPccre("PC_REG");
		persona.setFeccre(LocalDateTime.now());
		persona.setEstado("1");

		if (dto.getIddistrito() != null) {
			Distrito distrito = distritoRepository.findById(dto.getIddistrito()).orElse(null);
			persona.setDistrito(distrito);
		}

		persona = personaRepository.save(persona);

		// 2) Cliente asociado a la persona recien registrada
		Cliente cliente = new Cliente();
		cliente.setPersona(persona);
		cliente.setIdempresa(null);
		cliente.setUsucre(dto.getLogeo());
		cliente.setPccre("PC_REG");
		cliente.setFeccre(LocalDateTime.now());
		cliente.setEstado("1");
		clienteRepository.save(cliente);

		// 3) Usuario con clave hasheada directamente en USUARIO.CLAVE
		Usuario usuario = new Usuario();
		usuario.setIdempleado(null); // registro publico sin empleado
		usuario.setLogeo(dto.getLogeo());
		usuario.setClave(passwordEncoder.encode(dto.getClave()));
		usuario.setUsucre(dto.getLogeo());
		usuario.setPccre("PC_REG");
		usuario.setFeccre(LocalDateTime.now());
		usuario.setEstado("1");
		usuario.setTokens(50); // tokens iniciales
		usuario.setUltimaRecargaTokens(LocalDateTime.now());

		usuario.setTipoAcceso(obtenerTipoAccesoRegistro(dto.getIdtipoAcceso()));

		usuarioRepository.save(usuario);
	}

	private TipoAcceso obtenerTipoAccesoRegistro(Integer idtipoAcceso) {
		Integer idTipo = idtipoAcceso != null ? idtipoAcceso : TIPO_ACCESO_POR_DEFECTO;

		return tipoAccesoRepository.findById(idTipo)
				.filter(ta -> !"0".equals(ta.getEstado()))
				.orElseThrow(() -> new IllegalArgumentException("El tipo de acceso seleccionado no es valido"));
	}

	/** Verifica si el nombre de usuario ya existe. */
	public boolean existeLogeo(String logeo) {
		return usuarioRepository.existsByLogeo(logeo);
	}

	/** Verifica si el DNI ya esta registrado. */
	public boolean existeDni(String dni) {
		return personaRepository.existsByDni(dni);
	}
}
