package com.example.bookapi.service;

import com.example.bookapi.model.Book;
import com.example.bookapi.repository.BookRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class DefaultBookService implements BookService {
    private final BookRepository repository;

    public DefaultBookService(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Book> getAll() {
        return repository.findAll();
    }

    @Override
    public Book add(Book book) {
        if (book.title() == null || book.title().isBlank()) {
            throw new IllegalArgumentException("Title is required.");
        }
        if (book.author() == null || book.author().isBlank()) {
            throw new IllegalArgumentException("Author is required.");
        }
        return repository.add(book);
    }

    @Override
    public void delete(long id) {
        if (!repository.deleteById(id)) {
            throw new NoSuchElementException("Book " + id + " was not found.");
        }
    }
}
