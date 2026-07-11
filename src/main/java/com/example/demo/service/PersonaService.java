package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.PersonaFormDTO;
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
public class PersonaService {

    /** ID por defecto para registros publicos. Lo reutilizamos como fallback. */
    private static final int TIPO_ACCESO_POR_DEFECTO = 6;

    private final PersonaRepository personaRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final TipoAccesoRepository tipoAccesoRepository;
    private final DistritoRepository distritoRepository;
    private final PasswordEncoder passwordEncoder;

    public PersonaService(PersonaRepository personaRepository,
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

    // ============================================================
    //   LISTAR / BUSCAR
    // ============================================================

    public List<Persona> listarActivos() {
        return personaRepository.findAll().stream()
                .filter(p -> !"0".equals(p.getEstado()))
                .toList();
    }

    public List<Persona> listarTodos() {
        return personaRepository.findAll();
    }

    public List<Persona> listarTodos(String orden) {
        if ("lifo".equalsIgnoreCase(orden)) {
            return personaRepository.findAllByOrderByIdpersonaDesc();
        }
        return personaRepository.findAllByOrderByIdpersonaAsc();
    }

    public Persona buscarPorId(Integer id) {
        return personaRepository.findById(id).orElse(null);
    }

    /** Busca el usuario asociado a una persona (por LOGEO == PERSONA.USUCRE). */
    public Optional<Usuario> buscarUsuarioDePersona(Persona persona) {
        if (persona == null || persona.getUsucre() == null || persona.getUsucre().isBlank()) {
            return Optional.empty();
        }
        return usuarioRepository.findByLogeo(persona.getUsucre());
    }

    // ============================================================
    //   CREAR PERSONA + USUARIO  (desde el CRUD admin)
    // ============================================================

    /**
     * Persiste Persona, Cliente y Usuario en una sola transaccion.
     * - Crea la Persona
     * - Crea su fila en CLIENTE
     * - Crea el Usuario con la clave hasheada y el TipoAcceso indicado
     * - Setea PERSONA.USUCRE = LOGEO del nuevo usuario (mantiene el patron
     *   que ya usa el registro publico y permite despues "encontrar" al
     *   usuario de la persona por USUCRE).
     */
    @Transactional
    public Persona guardar(PersonaFormDTO dto) {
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
        persona.setEstado(dto.getEstado() == null ? "1" : dto.getEstado());
        persona.setUsucre(dto.getLogeo());
        persona.setPccre("PC_ADMIN");
        persona.setFeccre(LocalDateTime.now());

        if (dto.getIddistrito() != null) {
            Distrito distrito = distritoRepository.findById(dto.getIddistrito()).orElse(null);
            persona.setDistrito(distrito);
        }

        persona = personaRepository.save(persona);

        // 2) Crear cliente ligado a la persona
        asegurarCliente(persona, dto.getLogeo(), "PC_ADMIN");

        // 3) Usuario con clave hasheada
        Usuario usuario = new Usuario();
        usuario.setIdempleado(null);
        usuario.setLogeo(dto.getLogeo());
        usuario.setClave(passwordEncoder.encode(dto.getClave()));
        usuario.setUsucre(dto.getLogeo());
        usuario.setPccre("PC_ADMIN");
        usuario.setFeccre(LocalDateTime.now());
        usuario.setEstado("1");
        usuario.setTokens(50);
        usuario.setUltimaRecargaTokens(LocalDateTime.now());

        Integer idTipo = dto.getIdtipoAcceso() != null
                ? dto.getIdtipoAcceso()
                : TIPO_ACCESO_POR_DEFECTO;
        TipoAcceso tipoAcceso = tipoAccesoRepository.findById(idTipo).orElse(null);
        usuario.setTipoAcceso(tipoAcceso);

        usuarioRepository.save(usuario);

        return persona;
    }

    // ============================================================
    //   ACTUALIZAR PERSONA + USUARIO  (desde el CRUD admin)
    // ============================================================

    /**
     * Actualiza Persona y, segun corresponda, su Usuario asociado:
     *  - Si la persona ya tiene usuario (LOGEO == USUCRE) -> lo actualiza.
     *  - Si no tiene y se proporciono logeo+clave -> crea uno nuevo.
     *  - Si se deja la clave vacia en edicion -> no se modifica la clave.
     */
    @Transactional
    public Persona actualizar(PersonaFormDTO dto) {
        Persona existente = personaRepository.findById(dto.getIdpersona()).orElse(null);
        if (existente == null) {
            return null;
        }

        // 1) Campos editables de la persona
        existente.setNombre(dto.getNombre());
        existente.setApePaterno(dto.getApePaterno());
        existente.setApeMaterno(dto.getApeMaterno());
        existente.setDni(dto.getDni());
        existente.setFechnac(dto.getFechnac());
        existente.setGenero(dto.getGenero());
        existente.setEstCivil(dto.getEstCivil());
        existente.setCelular(dto.getCelular());
        existente.setCorreo(dto.getCorreo());
        existente.setDireccion(dto.getDireccion());
        existente.setEstado(dto.getEstado() == null ? existente.getEstado() : dto.getEstado());
        existente.setFecmod(LocalDateTime.now());
        existente.setUsumod(dto.getLogeo() != null && !dto.getLogeo().isBlank()
                ? dto.getLogeo()
                : existente.getUsumod());

        if (dto.getIddistrito() != null) {
            Distrito distrito = distritoRepository.findById(dto.getIddistrito()).orElse(null);
            existente.setDistrito(distrito);
        } else {
            existente.setDistrito(null);
        }

        // 2) Usuario asociado: crear o actualizar
        Optional<Usuario> usuarioOpt = buscarUsuarioDePersona(existente);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            if (dto.getLogeo() != null && !dto.getLogeo().isBlank()
                    && !dto.getLogeo().equals(usuario.getLogeo())) {
                usuario.setLogeo(dto.getLogeo());
                existente.setUsucre(dto.getLogeo());
            }
            if (dto.getClave() != null && !dto.getClave().isBlank()) {
                usuario.setClave(passwordEncoder.encode(dto.getClave()));
            }
            if (dto.getIdtipoAcceso() != null) {
                TipoAcceso tipoAcceso = tipoAccesoRepository.findById(dto.getIdtipoAcceso()).orElse(null);
                usuario.setTipoAcceso(tipoAcceso);
            }
            usuario.setFecmod(LocalDateTime.now());
            usuarioRepository.save(usuario);
            asegurarCliente(existente, usuario.getLogeo(), "PC_ADMIN");
        } else if (dto.getLogeo() != null && !dto.getLogeo().isBlank()
                && dto.getClave() != null && !dto.getClave().isBlank()) {
            // No tenia usuario, pero el admin lleno credenciales -> crear uno nuevo
            Usuario usuario = new Usuario();
            usuario.setIdempleado(null);
            usuario.setLogeo(dto.getLogeo());
            usuario.setClave(passwordEncoder.encode(dto.getClave()));
            usuario.setUsucre(dto.getLogeo());
            usuario.setPccre("PC_ADMIN");
            usuario.setFeccre(LocalDateTime.now());
            usuario.setEstado("1");
            usuario.setTokens(50);
            usuario.setUltimaRecargaTokens(LocalDateTime.now());

            Integer idTipo = dto.getIdtipoAcceso() != null
                    ? dto.getIdtipoAcceso()
                    : TIPO_ACCESO_POR_DEFECTO;
            usuario.setTipoAcceso(tipoAccesoRepository.findById(idTipo).orElse(null));

            usuarioRepository.save(usuario);
            existente.setUsucre(dto.getLogeo());
            asegurarCliente(existente, dto.getLogeo(), "PC_ADMIN");
        }

        return personaRepository.save(existente);
    }

    // ============================================================
    //   ELIMINAR  (logico)
    // ============================================================

    /** Eliminacion logica: cambia ESTADO a '0' para no romper FK existentes. */
    @Transactional
    public void eliminarLogico(Integer id) {
        Persona persona = personaRepository.findById(id).orElse(null);
        if (persona != null) {
            persona.setEstado("0");
            persona.setFecmod(LocalDateTime.now());
            personaRepository.save(persona);
        }
    }

    private void asegurarCliente(Persona persona, String usuarioAuditoria, String pcAuditoria) {
        if (persona == null || persona.getIdpersona() == null) {
            return;
        }

        Optional<Cliente> clienteOpt = clienteRepository.findByPersona_Idpersona(persona.getIdpersona());
        if (clienteOpt.isPresent()) {
            Cliente cliente = clienteOpt.get();
            if (cliente.getEstado() == null) {
                cliente.setEstado("1");
            }
            cliente.setUsumod(usuarioAuditoria);
            cliente.setPcmod(pcAuditoria);
            cliente.setFecmod(LocalDateTime.now());
            clienteRepository.save(cliente);
            return;
        }

        Cliente cliente = new Cliente();
        cliente.setPersona(persona);
        cliente.setIdempresa(null);
        cliente.setUsucre(usuarioAuditoria);
        cliente.setPccre(pcAuditoria);
        cliente.setFeccre(LocalDateTime.now());
        cliente.setEstado("1");
        clienteRepository.save(cliente);
    }
}
