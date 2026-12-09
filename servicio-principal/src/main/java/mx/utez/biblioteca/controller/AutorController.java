package mx.utez.biblioteca.controller;

import jakarta.validation.Valid;
import mx.utez.biblioteca.dto.AutorRequest;
import mx.utez.biblioteca.dto.AutorResponse;
import mx.utez.biblioteca.dto.LibroResponse;
import mx.utez.biblioteca.service.AutorService;
import mx.utez.biblioteca.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final AutorService autorService;
    private final LibroService libroService;

    public AutorController(AutorService autorService, LibroService libroService) {
        this.autorService = autorService;
        this.libroService = libroService;
    }

    // GET /api/autores -> 200 (cada autor con sus libros)
    @GetMapping
    public ResponseEntity<List<AutorResponse>> listar() {
        return ResponseEntity.ok(autorService.listar());
    }

    // GET /api/autores/{id} -> 200 o 404
    @GetMapping("/{id}")
    public ResponseEntity<AutorResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(autorService.buscarPorId(id));
    }

    // GET /api/autores/{id}/libros -> 200 (libros con multa) o 404
    @GetMapping("/{id}/libros")
    public ResponseEntity<List<LibroResponse>> libros(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.librosDeAutor(id));
    }

    // POST /api/autores -> 201, 400 o 401
    @PostMapping
    public ResponseEntity<AutorResponse> crear(@Valid @RequestBody AutorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(autorService.crear(request));
    }
}
