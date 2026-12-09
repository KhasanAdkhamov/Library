package org.example.dto;

import org.example.model.Book;

public record BookInfo(Integer id, String title, String author, int year) {
    public Book toBook() {
        return new Book(id, title, author, year);
    }
}
