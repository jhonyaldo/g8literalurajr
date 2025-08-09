package com.alurachallenge.literalura.service;

import com.alurachallenge.literalura.dto.LibroDTO;
import com.alurachallenge.literalura.model.Autor;
import com.alurachallenge.literalura.model.Libro;
import com.alurachallenge.literalura.repository.AutorRepository;
import com.alurachallenge.literalura.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LibroService {

    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    @Autowired
    public LibroService(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void guardarLibro(LibroDTO libroDTO) {
        // 1. Verificar si el libro ya existe en la BD para no duplicarlo.
        if (libroRepository.existsByTitulo(libroDTO.titulo())) {
            System.out.println("El libro '" + libroDTO.titulo() + "' ya está registrado.");
            return; // Salir del método si ya existe.
        }

        // 2. Buscar al autor en la BD.
        Autor autor;
        // Si el DTO no trae autor, no podemos continuar.
        if (libroDTO.autores() == null || libroDTO.autores().isEmpty()) {
            System.out.println("El libro '" + libroDTO.titulo() + "' no tiene autor en la API, no se puede registrar.");
            return;
        }
        String nombreAutor = libroDTO.autores().get(0).nombre();
        Optional<Autor> autorExistente = autorRepository.findByNombreContainsIgnoreCase(nombreAutor);

        if (autorExistente.isPresent()) {
            // 3a. Si el autor ya existe, usarlo.
            autor = autorExistente.get();
        } else {
            // 3b. Si el autor no existe, crearlo y guardarlo.
            autor = new Autor();
            autor.setNombre(nombreAutor);
            autor.setAnioNacimiento(libroDTO.autores().get(0).anioNacimiento());
            autor.setAnioFallecimiento(libroDTO.autores().get(0).anioFallecimiento());
            autorRepository.save(autor);
        }

        // 4. Crear la entidad Libro y asignarle el autor.
        Libro libro = new Libro();
        libro.setTitulo(libroDTO.titulo());
        libro.setIdioma(libroDTO.idiomas().get(0)); // Guardamos solo el primer idioma
        libro.setNumeroDeDescargas(libroDTO.numeroDeDescargas());
        libro.setAutor(autor);

        // 5. Guardar el libro en la BD.
        libroRepository.save(libro);

        System.out.println("Libro '" + libro.getTitulo() + "' guardado con éxito.");
    }

    public List<Libro> listarLibrosRegistrados() {
        return libroRepository.findAll();
    }

    public List<Libro> listarPorIdioma(String idioma) {
        return libroRepository.findByIdioma(idioma);
    }
}