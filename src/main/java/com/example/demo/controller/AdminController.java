package com.example.demo.controller;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.Persona;
import com.example.demo.model.Producto;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.service.PersonaService;
import com.example.demo.service.ProductoService;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private static final int UMBRAL_STOCK_BAJO = 10;

	private final ProductoService productoService;
	private final PersonaService personaService;
	private final CategoriaRepository categoriaRepository;

	public AdminController(ProductoService productoService,
			PersonaService personaService,
			CategoriaRepository categoriaRepository) {
		this.productoService = productoService;
		this.personaService = personaService;
		this.categoriaRepository = categoriaRepository;
	}

	@GetMapping("/home")
	public String adminHome(Authentication authentication, Model model) {
		List<Producto> productos = productoService.listarTodos();
		List<Persona> personas = personaService.listarTodos();

		long totalProductos = productos.stream().filter(p -> "1".equals(p.getEstado())).count();
		long totalClientes = personas.stream().filter(p -> "1".equals(p.getEstado())).count();
		long stockBajo = productos.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.filter(p -> p.getStockActual() != null && p.getStockActual() <= UMBRAL_STOCK_BAJO)
				.count();

		model.addAttribute("totalClientes", totalClientes);
		model.addAttribute("totalProductos", totalProductos);
		model.addAttribute("stockBajo", stockBajo);
		model.addAttribute("totalCategorias", categoriaRepository.findAll().stream()
				.filter(c -> !"0".equals(c.getEstado())).count());
		return "admin/home";
	}

	/* ============================================================
	   DASHBOARD DE PRODUCTOS
	   ============================================================ */
	@GetMapping("/productos/dashboard")
	public String dashboardProductos(Model model) {
		List<Producto> todos = productoService.listarTodos();

		long totalActivos = todos.stream().filter(p -> "1".equals(p.getEstado())).count();
		long totalInactivos = todos.stream().filter(p -> "0".equals(p.getEstado())).count();
		long totalStock = todos.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.mapToLong(p -> p.getStockActual() != null ? p.getStockActual() : 0)
				.sum();

		List<Producto> activos = todos.stream().filter(p -> "1".equals(p.getEstado())).toList();

		List<Producto> productosBajoStock = activos.stream()
				.filter(p -> p.getStockActual() != null && p.getStockActual() <= UMBRAL_STOCK_BAJO)
				.sorted(Comparator.comparing(Producto::getStockActual))
				.toList();

		List<Producto> topStock = activos.stream()
				.filter(p -> p.getStockActual() != null)
				.sorted(Comparator.comparing(Producto::getStockActual).reversed())
				.limit(5)
				.toList();

		// Productos por categoria
		List<Map<String, Object>> porCategoria = activos.stream()
				.filter(p -> p.getCategoria() != null)
				.collect(Collectors.groupingBy(Producto::getCategoria))
				.entrySet().stream()
				.sorted((e1, e2) -> Long.compare(e2.getValue().size(), e1.getValue().size()))
				.map(e -> {
					Map<String, Object> m = new LinkedHashMap<>();
					m.put("nombre", e.getKey().getNomcategoria());
					m.put("cantidad", e.getValue().size());
					long pct = totalActivos == 0 ? 0 : (e.getValue().size() * 100 / totalActivos);
					m.put("porcentaje", pct);
					return m;
				})
				.toList();

		model.addAttribute("totalActivos", totalActivos);
		model.addAttribute("totalInactivos", totalInactivos);
		model.addAttribute("stockBajo", productosBajoStock.size());
		model.addAttribute("totalStock", totalStock);
		model.addAttribute("porCategoria", porCategoria);
		model.addAttribute("topStock", topStock);
		model.addAttribute("productosBajoStock", productosBajoStock);
		return "admin/dashboard_productos";
	}

	/* ============================================================
	   DASHBOARD DE CLIENTES
	   ============================================================ */
	@GetMapping("/clientes/dashboard")
	public String dashboardClientes(Model model) {
		List<Persona> todos = personaService.listarTodos();

		long totalActivos = todos.stream().filter(p -> "1".equals(p.getEstado())).count();
		long totalInactivos = todos.stream().filter(p -> "0".equals(p.getEstado())).count();
		long totalHombres = todos.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.filter(p -> p.getGenero() != null && "M".equalsIgnoreCase(p.getGenero()))
				.count();
		long totalMujeres = todos.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.filter(p -> p.getGenero() != null && "F".equalsIgnoreCase(p.getGenero()))
				.count();

		long totalGenero = totalHombres + totalMujeres;
		long porcentajeHombres = totalGenero == 0 ? 0 : (totalHombres * 100 / totalGenero);
		long porcentajeMujeres = totalGenero == 0 ? 0 : (totalMujeres * 100 / totalGenero);

		// Clientes por distrito
		List<Map<String, Object>> porDistrito = todos.stream()
				.filter(p -> "1".equals(p.getEstado()))
				.filter(p -> p.getDistrito() != null)
				.collect(Collectors.groupingBy(Persona::getDistrito))
				.entrySet().stream()
				.sorted((e1, e2) -> Long.compare(e2.getValue().size(), e1.getValue().size()))
				.map(e -> {
					Map<String, Object> m = new LinkedHashMap<>();
					m.put("nombre", e.getKey().getNomdistrito());
					m.put("cantidad", e.getValue().size());
					long pct = totalActivos == 0 ? 0 : (e.getValue().size() * 100 / totalActivos);
					m.put("porcentaje", pct);
					return m;
				})
				.toList();

		// Registrados recientemente (top 8 por fecha de creacion)
		List<Persona> recientes = todos.stream()
				.filter(p -> p.getFeccre() != null)
				.sorted(Comparator.comparing(Persona::getFeccre).reversed())
				.limit(8)
				.toList();

		model.addAttribute("totalActivos", totalActivos);
		model.addAttribute("totalInactivos", totalInactivos);
		model.addAttribute("totalHombres", totalHombres);
		model.addAttribute("totalMujeres", totalMujeres);
		model.addAttribute("porcentajeHombres", porcentajeHombres);
		model.addAttribute("porcentajeMujeres", porcentajeMujeres);
		model.addAttribute("porDistrito", porDistrito);
		model.addAttribute("recientes", recientes);
		return "admin/dashboard_clientes";
	}
}
