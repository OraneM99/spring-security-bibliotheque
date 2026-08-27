package fr.simplon.bibliotheque.controller;

import fr.simplon.bibliotheque.entity.Book;
import fr.simplon.bibliotheque.repository.BookRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/books")
@AllArgsConstructor
public class BookController {

    private final BookRepository repository;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<Book> getBooks() {
        return repository.findAll();
    }

    @GetMapping("{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Optional<Book> getBookById(@PathVariable UUID id) {
        return repository.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Book createBook(@RequestBody Book book) {
        return repository.save(book);
    }

    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Book> update(@PathVariable UUID id, @RequestBody Book bookDetails) {

        Book updatedBook = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable."));
        updatedBook.setTitre(bookDetails.getTitre());
        updatedBook.setAuteur(bookDetails.getAuteur());
        updatedBook.setAnneePublication(bookDetails.getAnneePublication());
        updatedBook.setCategorie(bookDetails.getCategorie());
        updatedBook.setNbExemplaire(bookDetails.getNbExemplaire());

        return ResponseEntity.ok(repository.save(updatedBook));
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable UUID id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable.");
        }

        repository.deleteById(id);

        return "Livre supprimé avec succès.";
    }
}
