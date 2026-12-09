package mx.utez.biblioteca.config;

import mx.utez.biblioteca.entity.Autor;
import mx.utez.biblioteca.entity.Libro;
import mx.utez.biblioteca.repository.AutorRepository;
import mx.utez.biblioteca.repository.LibroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Llena la base con datos de ejemplo solo la primera vez (si no hay autores)
@Component
public class DatosIniciales implements CommandLineRunner {

    private final AutorRepository autorRepository;
    private final LibroRepository libroRepository;

    public DatosIniciales(AutorRepository autorRepository, LibroRepository libroRepository) {
        this.autorRepository = autorRepository;
        this.libroRepository = libroRepository;
    }

    @Override
    public void run(String... args) {
        if (autorRepository.count() > 0) {
            return;
        }

        Autor marquez = autorRepository.save(new Autor("Gabriel Garcia Marquez", "Colombiana"));
        Autor rowling = autorRepository.save(new Autor("J. K. Rowling", "Britanica"));
        Autor martin = autorRepository.save(new Autor("Robert C. Martin", "Estadounidense"));

        libroRepository.saveAll(List.of(
                new Libro("Cien anios de soledad", "9780307474728", "General", 2, marquez),
                new Libro("El coronel no tiene quien le escriba", "9780307389473", "General", 0, marquez),
                new Libro("Harry Potter y la piedra filosofal", "9788478884452", "Infantil", 3, rowling),
                new Libro("Harry Potter y la camara secreta", "9788478884957", "Infantil", 0, rowling),
                new Libro("Clean Code", "9780132350884", "Tecnologia", 5, martin),
                new Libro("Clean Architecture", "9780134494166", "Referencia", 1, martin)
        ));
    }
}
