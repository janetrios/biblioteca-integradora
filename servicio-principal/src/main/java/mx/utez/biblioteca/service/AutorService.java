package mx.utez.biblioteca.service;

import mx.utez.biblioteca.dto.AutorRequest;
import mx.utez.biblioteca.dto.AutorResponse;
import mx.utez.biblioteca.dto.LibroResumen;
import mx.utez.biblioteca.entity.Autor;
import mx.utez.biblioteca.exception.RecursoNoEncontradoException;
import mx.utez.biblioteca.repository.AutorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AutorService {

    private final AutorRepository autorRepository;

    public AutorService(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    @Transactional(readOnly = true)
    public List<AutorResponse> listar() {
        return autorRepository.findAll().stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public AutorResponse buscarPorId(Long id) {
        return convertir(obtener(id));
    }

    @Transactional
    public AutorResponse crear(AutorRequest request) {
        Autor autor = new Autor(request.nombre().trim(), request.nacionalidad().trim());
        return convertir(autorRepository.save(autor));
    }

    private Autor obtener(Long id) {
        return autorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el autor con id " + id));
    }

    private AutorResponse convertir(Autor autor) {
        List<LibroResumen> libros = autor.getLibros().stream()
                .map(l -> new LibroResumen(l.getId(), l.getTitulo(), l.getIsbn(), l.getSeccion()))
                .toList();
        return new AutorResponse(autor.getId(), autor.getNombre(), autor.getNacionalidad(), libros);
    }
}
