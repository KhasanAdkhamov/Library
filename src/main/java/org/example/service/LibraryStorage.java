package org.example.service;

import org.example.model.Book;
import org.example.model.Loan;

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
        return Files.exists(catalogFile) && Files.exists(loansFile);
    }

    public void load(LibraryService libraryService) throws IOException {
        List<Book> bookList;
        bookList = CatalogFile.load(catalogFile);
        for (Book book : bookList) {
            libraryService.addBook(book);
        }
        List<Loan> loanList;
        loanList = LoanFile.load(loansFile);
        for (Loan loan : loanList) {
            libraryService.restoreLoan(loan);
        }
    }

    public void save(LibraryService libraryService) throws IOException {
        CatalogFile.save(catalogFile, libraryService.getBooks());
        LoanFile.save(loansFile, libraryService.getLoans());
    }

}

