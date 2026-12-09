package mx.utez.biblioteca.controller;

import jakarta.validation.Valid;
import mx.utez.biblioteca.dto.LibroRequest;
import mx.utez.biblioteca.dto.LibroResponse;
import mx.utez.biblioteca.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    // GET /api/libros -> 200
    @GetMapping
    public ResponseEntity<List<LibroResponse>> listar() {
        return ResponseEntity.ok(libroService.listar());
    }

    // GET /api/libros/{id} -> 200 o 404
    @GetMapping("/{id}")
    public ResponseEntity<LibroResponse> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(libroService.buscarPorId(id));
    }

    // POST /api/libros -> 201, 400 o 401
    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.crear(request));
    }
}
