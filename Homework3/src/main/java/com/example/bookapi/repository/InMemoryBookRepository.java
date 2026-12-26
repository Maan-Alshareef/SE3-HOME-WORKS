package com.example.bookapi.repository;

import com.example.bookapi.model.Book;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryBookRepository implements BookRepository {
    private final List<Book> books = new ArrayList<>();
    private long nextId = 1;

    @Override
    public synchronized List<Book> findAll() {
        return List.copyOf(books);
    }

    @Override
    public synchronized Book add(Book book) {
        Book saved = new Book(nextId++, book.title(), book.author(),
                book.isbn(), book.publishedYear());
        books.add(saved);
        return saved;
    }

    @Override
    public synchronized boolean deleteById(long id) {
        return books.removeIf(book -> book.id() == id);
    }
}
