package org.example.service;

import org.example.model.Book;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class LibraryStorage {
    private final Path catalogFile;
    private final Path loansFile;

    public LibraryStorage(Path folder) {
        this.catalogFile = folder.resolve("catalog.csv");
        this.loansFile = folder.resolve("loans.csv");
    }

    public boolean exists() {
        return Files.exists(catalogFile);
    }

    public void load(LibraryService libraryService) throws IOException {
        List<Book> bookList;
        bookList = CatalogFile.load(catalogFile);
        for (Book book : bookList) {
            libraryService.addBook(book);
        }
    }

    public void save(LibraryService libraryService) throws IOException {
        CatalogFile.save(catalogFile, libraryService.getBooks());
    }
}

