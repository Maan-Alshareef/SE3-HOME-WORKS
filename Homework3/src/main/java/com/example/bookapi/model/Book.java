package com.example.bookapi.model;

public record Book(Long id, String title, String author, String isbn, Integer publishedYear) {
}
