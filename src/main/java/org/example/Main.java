package org.example;

import org.example.model.*;
import org.example.service.CatalogFile;
import org.example.service.LibraryService;
import org.example.service.Repository;

import javax.imageio.IIOException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        LibraryService libraryService = new LibraryService();

        Path path = Path.of("catalog.csv");
        List<Book> bookList;
        if(Files.exists(path)) {
            try {
                bookList = CatalogFile.load(path);
                for (Book book : bookList) {
                    libraryService.addBook(book);
                }
                bookList = new ArrayList<>(libraryService.getBooks());
                System.out.println("все книги которые лежат в памяти " + libraryService.getBooks());
            } catch (IOException ex) {
                throw new IOException("");
            }
        } else {
            Book book2 = new Book(2, "book2", "L.L", 2005);
            Book book1 = new Book(1, "book1", "A.A", 2002);
            Book book3 = new Book(3, "book3", "D.D", 2001);

            libraryService.addBook(book2);
            libraryService.addBook(book1);
            libraryService.addBook(book3);
            bookList = new ArrayList<>(libraryService.getBooks());
        }
        CatalogFile.save(path, bookList);




    }
}