package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Producto;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.UnidadMedidaRepository;
import com.example.demo.service.ProductoService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/productos")
public class ProductoController {

	private final ProductoService productoService;
	private final CategoriaRepository categoriaRepository;
	private final UnidadMedidaRepository unidadMedidaRepository;

	public ProductoController(ProductoService productoService,
			CategoriaRepository categoriaRepository,
			UnidadMedidaRepository unidadMedidaRepository) {
		this.productoService = productoService;
		this.categoriaRepository = categoriaRepository;
		this.unidadMedidaRepository = unidadMedidaRepository;
	}

	@GetMapping
	public String listar(@RequestParam(required = false) String orden, Model model, HttpSession session) {
		// Mostrar todos los productos (activos e inactivos) - se filtran con la barra de busqueda
		String ordenActual = resolverOrden(orden, session, "ordenProductos");
		model.addAttribute("productos", productoService.listarTodos(ordenActual));
		model.addAttribute("ordenActual", ordenActual);
		model.addAttribute("ordenSiguiente", "fifo".equals(ordenActual) ? "lifo" : "fifo");
		return "productos/lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormulario(Model model) {
		model.addAttribute("producto", new Producto());
		model.addAttribute("categorias", categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado())).toList());
		model.addAttribute("unidades", unidadMedidaRepository.findAll().stream()
				.filter(u -> !"0".equals(u.getEstado())).toList());
		model.addAttribute("esNuevo", true);
		return "productos/formulario";
	}

	@PostMapping("/guardar")
	public String guardar(@ModelAttribute Producto producto, RedirectAttributes redirect) {
		// Re-asociar entidades relacionadas desde la BD (evita TransientPropertyValueException)
		if (producto.getCategoria() != null && producto.getCategoria().getIdcategoria() != null) {
			producto.setCategoria(categoriaRepository.findById(producto.getCategoria().getIdcategoria()).orElse(null));
		}
		if (producto.getUnidadMedida() != null && producto.getUnidadMedida().getIdunidadMedida() != null) {
			producto.setUnidadMedida(unidadMedidaRepository.findById(producto.getUnidadMedida().getIdunidadMedida()).orElse(null));
		}
		productoService.guardar(producto);
		redirect.addFlashAttribute("msgExito", "Producto registrado correctamente");
		return "redirect:/productos";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Integer id, Model model) {
		Producto producto = productoService.buscarPorId(id);
		if (producto == null) {
			return "redirect:/productos";
		}
		model.addAttribute("producto", producto);
		model.addAttribute("categorias", categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado())).toList());
		model.addAttribute("unidades", unidadMedidaRepository.findAll().stream()
				.filter(u -> !"0".equals(u.getEstado())).toList());
		model.addAttribute("esNuevo", false);
		return "productos/formulario";
	}

	@PostMapping("/actualizar")
	public String actualizar(@ModelAttribute Producto producto, RedirectAttributes redirect) {
		// Validar que el ID llegue correctamente
		if (producto.getIdproducto() == null) {
			redirect.addFlashAttribute("msgError", "No se pudo actualizar: falta el identificador del producto");
			return "redirect:/productos";
		}
		// Cargar el producto original para conservar auditoria (feccre, usucre, etc.)
		Producto existente = productoService.buscarPorId(producto.getIdproducto());
		if (existente == null) {
			return "redirect:/productos";
		}
		// Copiar solo los campos editables del formulario
		existente.setNomproducto(producto.getNomproducto());
		existente.setDescripcion(producto.getDescripcion());
		existente.setPrecioUnitario(producto.getPrecioUnitario());
		existente.setStockActual(producto.getStockActual());
		existente.setEstado(producto.getEstado());

		// Re-asociar entidades relacionadas desde la BD (evita TransientPropertyValueException)
		if (producto.getCategoria() != null && producto.getCategoria().getIdcategoria() != null) {
			existente.setCategoria(categoriaRepository.findById(producto.getCategoria().getIdcategoria()).orElse(null));
		} else {
			existente.setCategoria(null);
		}
		if (producto.getUnidadMedida() != null && producto.getUnidadMedida().getIdunidadMedida() != null) {
			existente.setUnidadMedida(unidadMedidaRepository.findById(producto.getUnidadMedida().getIdunidadMedida()).orElse(null));
		} else {
			existente.setUnidadMedida(null);
		}

		productoService.actualizar(existente);
		redirect.addFlashAttribute("msgExito", "Producto actualizado correctamente");
		return "redirect:/productos";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
		productoService.eliminarLogico(id);
		redirect.addFlashAttribute("msgExito", "Producto eliminado (desactivado)");
		return "redirect:/productos";
	}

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
}
