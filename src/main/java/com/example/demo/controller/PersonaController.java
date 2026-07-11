package com.example.demo.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.PersonaFormDTO;
import com.example.demo.model.Distrito;
import com.example.demo.model.Persona;
import com.example.demo.model.TipoAcceso;
import com.example.demo.model.Usuario;
import com.example.demo.repository.DistritoRepository;
import com.example.demo.repository.TipoAccesoRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.PersonaService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/personas")
public class PersonaController {

    private final PersonaService personaService;
    private final DistritoRepository distritoRepository;
    private final TipoAccesoRepository tipoAccesoRepository;
    private final UsuarioRepository usuarioRepository;

    public PersonaController(PersonaService personaService,
            DistritoRepository distritoRepository,
            TipoAccesoRepository tipoAccesoRepository,
            UsuarioRepository usuarioRepository) {
        this.personaService = personaService;
        this.distritoRepository = distritoRepository;
        this.tipoAccesoRepository = tipoAccesoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String orden, Model model, HttpSession session) {
        String ordenActual = resolverOrden(orden, session, "ordenPersonas");
        model.addAttribute("personas", personaService.listarTodos(ordenActual));
        model.addAttribute("ordenActual", ordenActual);
        model.addAttribute("ordenSiguiente", "fifo".equals(ordenActual) ? "lifo" : "fifo");

        // Mapa logeo -> {logeo, nomtipoAcceso, estado} para mostrar en la lista
        // si una persona ya tiene credenciales (USUCRE == LOGEO).
        java.util.Map<String, java.util.Map<String, String>> usuariosMap = new java.util.HashMap<>();
        for (Usuario u : usuarioRepository.findAll()) {
            java.util.Map<String, String> info = new java.util.HashMap<>();
            info.put("logeo", u.getLogeo());
            info.put("estado", u.getEstado());
            if (u.getTipoAcceso() != null) {
                info.put("nomtipoAcceso", u.getTipoAcceso().getNomtipoAcceso());
            }
            usuariosMap.put(u.getLogeo(), info);
        }
        model.addAttribute("usuariosMap", usuariosMap);

        return "personas/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("persona", new PersonaFormDTO());
        cargarCombos(model);
        model.addAttribute("esNuevo", true);
        model.addAttribute("tieneUsuario", false);
        return "personas/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("persona") PersonaFormDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        // Validaciones extra (no se pueden expresar con @Valid en el DTO)
        if (dto.getLogeo() == null || dto.getLogeo().isBlank()) {
            result.rejectValue("logeo", "logeo.vacio", "El usuario es obligatorio");
        } else if (usuarioRepository.existsByLogeo(dto.getLogeo())) {
            result.rejectValue("logeo", "logeo.duplicado", "El nombre de usuario ya existe");
        }
        if (dto.getClave() == null || dto.getClave().isBlank()) {
            result.rejectValue("clave", "clave.vacio", "La clave es obligatoria");
        } else if (dto.getClave().length() < 4 || dto.getClave().length() > 20) {
            result.rejectValue("clave", "clave.longitud", "La clave debe tener entre 4 y 20 caracteres");
        }
        if (dto.getConfirmarClave() == null || !dto.getConfirmarClave().equals(dto.getClave())) {
            result.rejectValue("confirmarClave", "clave.nocoincide", "Las claves no coinciden");
        }
        if (dto.getIdtipoAcceso() == null) {
            result.rejectValue("idtipoAcceso", "tipo.vacio", "Debe seleccionar un tipo de acceso");
        }

        if (result.hasErrors()) {
            cargarCombos(model);
            model.addAttribute("esNuevo", true);
            model.addAttribute("tieneUsuario", false);
            return "personas/formulario";
        }

        personaService.guardar(dto);
        redirect.addFlashAttribute("msgExito",
                "Persona y usuario creados correctamente. Logeo: " + dto.getLogeo());
        return "redirect:/personas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Persona persona = personaService.buscarPorId(id);
        if (persona == null) {
            return "redirect:/personas";
        }

        PersonaFormDTO dto = new PersonaFormDTO();
        dto.setIdpersona(persona.getIdpersona());
        dto.setNombre(persona.getNombre());
        dto.setApePaterno(persona.getApePaterno());
        dto.setApeMaterno(persona.getApeMaterno());
        dto.setDni(persona.getDni());
        dto.setFechnac(persona.getFechnac());
        dto.setGenero(persona.getGenero());
        dto.setEstCivil(persona.getEstCivil());
        dto.setCelular(persona.getCelular());
        dto.setCorreo(persona.getCorreo());
        dto.setDireccion(persona.getDireccion());
        dto.setEstado(persona.getEstado());
        if (persona.getDistrito() != null) {
            dto.setIddistrito(persona.getDistrito().getIddistrito());
        }

        boolean tieneUsuario = false;
        Optional<Usuario> usuarioOpt = personaService.buscarUsuarioDePersona(persona);
        if (usuarioOpt.isPresent()) {
            Usuario u = usuarioOpt.get();
            tieneUsuario = true;
            dto.setIdusuario(u.getIdusuario());
            dto.setLogeo(u.getLogeo());
            if (u.getTipoAcceso() != null) {
                dto.setIdtipoAcceso(u.getTipoAcceso().getIdtipoAcceso());
                dto.setNomtipoAccesoActual(u.getTipoAcceso().getNomtipoAcceso());
            }
        }

        model.addAttribute("persona", dto);
        cargarCombos(model);
        model.addAttribute("esNuevo", false);
        model.addAttribute("tieneUsuario", tieneUsuario);
        return "personas/formulario";
    }

    @PostMapping("/actualizar")
    public String actualizar(@Valid @ModelAttribute("persona") PersonaFormDTO dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirect) {

        if (dto.getIdpersona() == null) {
            redirect.addFlashAttribute("msgError",
                    "No se pudo actualizar: falta el identificador de la persona");
            return "redirect:/personas";
        }

        // Re-validar logeo: si viene uno nuevo debe no existir (o ser el mismo)
        if (dto.getLogeo() != null && !dto.getLogeo().isBlank()) {
            Optional<Usuario> existente = usuarioRepository.findByLogeo(dto.getLogeo());
            if (existente.isPresent()
                    && (dto.getIdusuario() == null
                            || !existente.get().getIdusuario().equals(dto.getIdusuario()))) {
                result.rejectValue("logeo", "logeo.duplicado", "El nombre de usuario ya existe");
            }
        }

        // Clave: si viene vacia esta OK (no se cambia); si viene, validar longitud
        if (dto.getClave() != null && !dto.getClave().isBlank()
                && (dto.getClave().length() < 4 || dto.getClave().length() > 20)) {
            result.rejectValue("clave", "clave.longitud", "La clave debe tener entre 4 y 20 caracteres");
        }
        if (dto.getClave() != null && !dto.getClave().isBlank()
                && !dto.getClave().equals(dto.getConfirmarClave())) {
            result.rejectValue("confirmarClave", "clave.nocoincide", "Las claves no coinciden");
        }

        if (result.hasErrors()) {
            cargarCombos(model);
            model.addAttribute("esNuevo", false);
            model.addAttribute("tieneUsuario", dto.getIdusuario() != null);
            return "personas/formulario";
        }

        Persona actualizada = personaService.actualizar(dto);
        if (actualizada == null) {
            redirect.addFlashAttribute("msgError", "No se encontro la persona a actualizar");
            return "redirect:/personas";
        }
        redirect.addFlashAttribute("msgExito", "Persona actualizada correctamente");
        return "redirect:/personas";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
        personaService.eliminarLogico(id);
        redirect.addFlashAttribute("msgExito", "Persona eliminada (desactivada)");
        return "redirect:/personas";
    }

    // ============================================================
    //   Helpers
    // ============================================================

    private String resolverOrden(String orden, HttpSession session, String sessionKey) {
        if ("fifo".equalsIgnoreCase(orden) || "lifo".equalsIgnoreCase(orden)) {
            String normalizado = orden.toLowerCase();
            session.setAttribute(sessionKey, normalizado);
            return normalizado;
        }
        Object guardado = session.getAttribute(sessionKey);
        if ("lifo".equals(guardado)) {
            return "lifo";
        }
        return "fifo";
    }

    private void cargarCombos(Model model) {
        java.util.List<Distrito> distritos = distritoRepository.findAll().stream()
                .filter(d -> !"0".equals(d.getEstado()))
                .toList();
        java.util.List<TipoAcceso> tiposAcceso = tipoAccesoRepository.findAll().stream()
                .filter(t -> !"0".equals(t.getEstado()))
                .toList();
        model.addAttribute("distritos", distritos);
        model.addAttribute("tiposAcceso", tiposAcceso);
    }
}
