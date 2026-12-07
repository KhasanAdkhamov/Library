package org.example;

import org.example.model.Book;
import org.example.model.BookStatus;
import org.example.model.Loan;
import org.example.model.User;
import org.example.service.LibraryService;
import org.example.service.LibraryStorage;
import org.example.service.LoanFile;
import org.example.service.Reconcile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Проверки шага 1 домашней работы после двенадцатого занятия.
 * Положи файл в src/test/java/org/example и запусти main зелёным треугольником.
 * Последняя строка вывода: «OK 9 из 9». Этот файл не меняй.
 */
public class LibraryChecks12 {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) throws Exception {
        check("1. LoanFile.toLine: книга, читатель, дата", () ->
                same("3;2;2026-11-20", LoanFile.toLine(new Loan(3, 2, LocalDate.of(2026, 11, 20)))));

        check("2. LoanFile.parse: пробелы вокруг полей", () ->
                same(new Loan(3, 2, LocalDate.of(2026, 11, 20)), LoanFile.parse(" 3 ; 2 ; 2026-11-20 ")));

        check("3. LoanFile.parse: не число, не дата, два поля", () -> {
            rejects(() -> LoanFile.parse("x;2;2026-11-20"));
            rejects(() -> LoanFile.parse("3;2;20.11.2026"));
            rejects(() -> LoanFile.parse("3;2"));
        });

        check("4. LoanFile.read: заголовок, пустые строки, номер плохой строки", () -> {
            List<Loan> loans = LoanFile.read(List.of("bookId;userId;takenOn", "", "3;2;2026-11-20", "  "));
            same(List.of(new Loan(3, 2, LocalDate.of(2026, 11, 20))), loans);
            rejects(() -> LoanFile.read(List.of("3;2;2026-11-20")));
            try {
                LoanFile.read(List.of("bookId;userId;takenOn", "3;2;2026-11-20", "", "4;x;2026-11-21"));
            } catch (IllegalArgumentException error) {
                if (error.getMessage() == null || !error.getMessage().startsWith("Строка 4")) {
                    throw new IllegalStateException("текст ошибки должен начинаться со «Строка 4», а он такой: "
                            + error.getMessage());
                }
                return;
            }
            throw new IllegalStateException("ждали IllegalArgumentException, а метод ничего не бросил");
        });

        check("5. Reconcile: всё сходится — пустой список", () -> {
            Book nose = book(3, "Нос", BookStatus.BORROWED);
            same(List.of(), Reconcile.problems(List.of(book(2, "book2", BookStatus.AVAILABLE), nose),
                    List.of(new Loan(3, 2, LocalDate.of(2026, 11, 20)))));
        });

        check("6. Reconcile: книги 2 и 10 по порядку id", () -> {
            List<String> problems = Reconcile.problems(
                    List.of(book(10, "Шинель", BookStatus.BORROWED), book(2, "book2", BookStatus.BORROWED)),
                    List.of(new Loan(7, 1, LocalDate.of(2026, 11, 20))));
            same(List.of("книга 2: выдана, а выдачи нет", "книга 7: есть выдача, а книги нет",
                    "книга 10: выдана, а выдачи нет"), problems);
        });

        check("7. LibraryService.getLoans и restoreLoan: выдача вернулась к читателю", () -> {
            Library library = new Library();
            Book nose = book(3, "Нос", BookStatus.BORROWED);
            library.service.addBook(nose);
            library.service.restoreLoan(new Loan(3, 2, LocalDate.of(2026, 11, 20)));
            same(List.of(new Loan(3, 2, LocalDate.of(2026, 11, 20))), library.service.getLoans());
            same(true, library.anton.hasBook(nose));
            library.service.returnBook(2, 3);
            same(BookStatus.AVAILABLE, nose.getStatus());
            same(List.of(), library.service.getLoans());
        });

        check("8. LibraryStorage: второй запуск помнит каталог и выдачу", () -> {
            Path dir = Files.createTempDirectory("library-checks");
            try {
                Library first = new Library();
                first.service.addBook(new Book(2, "book2", "L.L", 2005));
                first.service.addBook(new Book(3, "Нос", "Николай Гоголь", 1836));
                first.service.borrowBook(2, 3, LocalDate.of(2026, 11, 20));
                new LibraryStorage(dir).save(first.service);

                Library second = new Library();
                LibraryStorage storage = new LibraryStorage(dir);
                same(true, storage.exists());
                storage.load(second.service);
                same(2, second.service.getBooks().size());
                same(BookStatus.BORROWED, bookOf(second.service, 3).getStatus());
                same(LocalDate.of(2026, 12, 4), second.service.loanOf(3).orElseThrow().dueDate());
                second.service.returnBook(2, 3);
                same(BookStatus.AVAILABLE, bookOf(second.service, 3).getStatus());
            } finally {
                delete(dir);
            }
        });

        check("9. LibraryStorage: выдана без выдачи — загрузка отказывает", () -> {
            Path dir = Files.createTempDirectory("library-checks");
            try {
                Files.write(dir.resolve("catalog.csv"), List.of("id;title;author;year;status",
                        "3;Нос;Николай Гоголь;1836;BORROWED"));
                Files.write(dir.resolve("loans.csv"), List.of("bookId;userId;takenOn"));
                Library library = new Library();
                try {
                    new LibraryStorage(dir).load(library.service);
                } catch (IllegalStateException error) {
                    return;
                }
                throw new IllegalStateException("ждали IllegalStateException, а load ничего не бросил");
            } finally {
                delete(dir);
            }
        });

        System.out.println("OK " + passed + " из " + total);
    }

    private static class Library {
        final LibraryService service = new LibraryService();
        final User anton = new User(2, "Антон", 30);

        Library() {
            service.addUser(new User(1, "Ivan", 22));
            service.addUser(anton);
        }
    }

    private static Book bookOf(LibraryService service, int id) {
        for (Book book : service.getBooks()) {
            if (book.getId() == id) {
                return book;
            }
        }
        throw new IllegalStateException("в каталоге нет книги " + id);
    }

    private static Book book(int id, String title, BookStatus status) {
        Book book = new Book(id, title, "Автор", 1900);
        if (status == BookStatus.BORROWED) {
            book.borrow();
        } else if (status == BookStatus.IN_REPAIR) {
            book.sendToRepair();
        }
        return book;
    }

    private static void delete(Path dir) throws Exception {
        try (Stream<Path> files = Files.walk(dir)) {
            for (Path path : files.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }

    private interface Step {
        void run() throws Exception;
    }

    private static void check(String name, Step step) {
        total++;
        try {
            step.run();
            passed++;
            System.out.println("ok      " + name);
        } catch (Exception | AssertionError error) {
            System.out.println("НЕ ТАК  " + name + ": " + error);
        }
    }

    private static void same(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new IllegalStateException("ждали <" + expected + ">, получили <" + actual + ">");
        }
    }

    private static void rejects(Step step) throws Exception {
        try {
            step.run();
        } catch (IllegalArgumentException error) {
            return;
        }
        throw new IllegalStateException("ждали IllegalArgumentException, а метод ничего не бросил");
    }
}
