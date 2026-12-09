package mx.utez.biblioteca.repository;

import mx.utez.biblioteca.entity.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    boolean existsByIsbn(String isbn);

    List<Libro> findByAutorId(Long autorId);
}
