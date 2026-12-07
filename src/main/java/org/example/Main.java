package org.example;

import org.example.model.Book;
import org.example.model.User;
import org.example.service.CatalogFile;
import org.example.service.LibraryService;
import org.example.service.LibraryStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        LibraryService libraryService = new LibraryService();
        LibraryStorage libraryStorage = new LibraryStorage(Path.of("."));
        User user1 = new User(1, "Ivan", 29);
        User user2 = new User(2, "Maria", 29);
        libraryService.addUser(user1);
        libraryService.addUser(user2);
        if(libraryStorage.exists()) {
            libraryStorage.load(libraryService);
            if (libraryService.loanOf(1).isPresent()) {
                libraryService.returnBook(1, 1);
                System.out.println(user1.getName() + " вернул " + libraryService.getBookById(1).getTitle() + " книгу обратно ");
            } else {
                libraryService.borrowBook(1,1, LocalDate.now());
            }
            System.out.println("library из файла:");
        } else {
            Book book2 = new Book(2, "book2", "L.L", 2005);
            Book book1 = new Book(1, "book1", "A.A", 2002);
            Book book3 = new Book(3, "book3", "D.D", 2001);

            libraryService.addBook(book1);
            libraryService.addBook(book2);
            libraryService.addBook(book3);
            libraryService.borrowBook(user1.getId(), book1.getId(), LocalDate.of(2026, 12, 5));
            System.out.println("файлов нет, новая library:");
        }
        for (Book book: libraryService.getBooks()) {
            System.out.println(book);
        }
        libraryStorage.save(libraryService);
    }
}