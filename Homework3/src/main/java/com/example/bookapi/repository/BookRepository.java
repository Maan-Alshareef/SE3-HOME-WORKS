package com.example.bookapi.repository;

import com.example.bookapi.model.Book;
import java.util.List;

public interface BookRepository {
    List<Book> findAll();
    Book add(Book book);
    boolean deleteById(long id);
}
