package mx.utez.biblioteca.service;

import mx.utez.biblioteca.client.MultaClient;
import mx.utez.biblioteca.dto.LibroRequest;
import mx.utez.biblioteca.dto.LibroResponse;
import mx.utez.biblioteca.dto.MultaInfo;
import mx.utez.biblioteca.entity.Autor;
import mx.utez.biblioteca.entity.Libro;
import mx.utez.biblioteca.exception.DatosInvalidosException;
import mx.utez.biblioteca.exception.RecursoNoEncontradoException;
import mx.utez.biblioteca.repository.AutorRepository;
import mx.utez.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final MultaClient multaClient;

    public LibroService(LibroRepository libroRepository, AutorRepository autorRepository,
                        MultaClient multaClient) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.multaClient = multaClient;
    }

    @Transactional(readOnly = true)
    public List<LibroResponse> listar() {
        return convertirLista(libroRepository.findAll());
    }

    // Libros de un autor (con su multa). 404 si el autor no existe.
    @Transactional(readOnly = true)
    public List<LibroResponse> librosDeAutor(Long autorId) {
        if (!autorRepository.existsById(autorId)) {
            throw new RecursoNoEncontradoException("No existe el autor con id " + autorId);
        }
        return convertirLista(libroRepository.findByAutorId(autorId));
    }

    private List<LibroResponse> convertirLista(List<Libro> libros) {
        List<LibroResponse> resultado = new ArrayList<>();
        // Si el auxiliar falla con un libro, ya no se le pregunta por los demas
        // (asi la lista no tarda varios timeouts seguidos).
        boolean auxiliarDisponible = true;

        for (Libro libro : libros) {
            MultaInfo multa = null;
            if (auxiliarDisponible) {
                multa = multaClient.consultarMulta(libro.getSeccion(), libro.getDiasAtraso());
                if (multa == null) {
                    auxiliarDisponible = false;
                }
            }
            resultado.add(convertir(libro, multa));
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public LibroResponse buscarPorId(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el libro con id " + id));
        MultaInfo multa = multaClient.consultarMulta(libro.getSeccion(), libro.getDiasAtraso());
        return convertir(libro, multa);
    }

    @Transactional
    public LibroResponse crear(LibroRequest request) {
        Autor autor = autorRepository.findById(request.autorId())
                .orElseThrow(() -> new DatosInvalidosException("No existe el autor con id " + request.autorId()));

        String isbn = request.isbn().trim();
        if (libroRepository.existsByIsbn(isbn)) {
            throw new DatosInvalidosException("Ya existe un libro con el ISBN " + isbn);
        }

        int dias = request.diasAtraso() == null ? 0 : request.diasAtraso();
        Libro libro = new Libro(request.titulo().trim(), isbn, request.seccion().trim(), dias, autor);
        libro = libroRepository.save(libro);

        MultaInfo multa = multaClient.consultarMulta(libro.getSeccion(), libro.getDiasAtraso());
        return convertir(libro, multa);
    }

    private LibroResponse convertir(Libro libro, MultaInfo multa) {
        return new LibroResponse(
                libro.getId(),
                libro.getTitulo(),
                libro.getIsbn(),
                libro.getSeccion(),
                libro.getDiasAtraso(),
                libro.getAutor().getId(),
                libro.getAutor().getNombre(),
                multa == null ? null : multa.multaPorDia(),
                multa == null ? null : multa.multaTotal()
        );
    }
}
