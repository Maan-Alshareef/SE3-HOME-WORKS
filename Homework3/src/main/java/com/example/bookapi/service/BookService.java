package com.example.bookapi.service;

import com.example.bookapi.model.Book;
import java.util.List;

public interface BookService {
    List<Book> getAll();
    Book add(Book book);
    void delete(long id);
}
