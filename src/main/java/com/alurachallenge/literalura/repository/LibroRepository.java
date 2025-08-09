package com.alurachallenge.literalura.repository;

import com.alurachallenge.literalura.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Método para verificar si un libro ya existe por su título
    boolean existsByTitulo(String titulo);

    // Método para buscar un libro por su título
    Optional<Libro> findByTituloContainsIgnoreCase(String titulo);

    // Método para listar libros por un idioma específico
    List<Libro> findByIdioma(String idioma);
}