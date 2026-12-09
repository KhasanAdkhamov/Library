package org.example.service;

import org.example.BookServer;
import org.example.model.Book;
import org.example.model.User;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Проверки шага 1 домашней работы после тринадцатого занятия.
 * Положи файл в src/test/java/org/example рядом с BookServer.java и запусти main зелёным треугольником.
 * Сервер книг запускать не нужно: проверки поднимают свой, на свободном порту.
 * Последняя строка вывода: «OK 7 из 7». Этот файл не меняй.
 */
public class LibraryChecks13 {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) throws Exception {
        BookServer server = BookServer.start(0);
        try {
            BookInfoClient client = new BookInfoClient(server.url());

            check("1. find(1): сервер ответил 200 — вернулся текст книги", () -> {
                Optional<String> found = client.find(1);
                same(true, found.isPresent());
                contains(found.get(), "Мастер и Маргарита");
            });

            check("2. find(2): адрес собран из номера — пришла другая книга", () -> {
                Optional<String> found = client.find(2);
                same(true, found.isPresent());
                contains(found.get(), "Нос");
            });

            check("3. Запрос: метод GET, путь /books/3, заголовок Accept", () -> {
                client.find(3);
                same("GET /books/3 Accept=application/json", server.lastRequest());
            });

            check("4. find(99): сервер ответил 404 — книги нет, пустой Optional", () ->
                    same(Optional.empty(), client.find(99)));

            check("5. find(500): сервер ответил 500 — IOException с кодом в сообщении", () -> {
                try {
                    Optional<String> found = client.find(500);
                    throw new IllegalStateException("ждали IOException, а find вернул " + found);
                } catch (IOException error) {
                    contains(String.valueOf(error.getMessage()), "500");
                }
            });
        } finally {
            server.stop();
        }

        check("6. Сервер не запущен: find бросает IOException, а не возвращает пусто", () -> {
            BookServer closed = BookServer.start(0);
            String url = closed.url();
            closed.stop();
            try {
                Optional<String> found = new BookInfoClient(url).find(1);
                throw new IllegalStateException("ждали IOException, а find вернул " + found);
            } catch (IOException expected) {
                // так и должно быть: до сервера не достучались
            }
        });

        check("7. LibraryService молчит: выдача, возврат и ремонт ничего не печатают", () -> {
            PrintStream screen = System.out;
            ByteArrayOutputStream printed = new ByteArrayOutputStream();
            System.setOut(new PrintStream(printed, true, StandardCharsets.UTF_8));
            try {
                LibraryService service = new LibraryService();
                service.addUser(new User(1, "Ivan", 22));
                service.addBook(new Book(1, "Нос", "Николай Гоголь", 1836));
                service.addBook(new Book(2, "Шинель", "Николай Гоголь", 1842));
                service.borrowBook(1, 1, LocalDate.of(2026, 12, 8));
                service.returnBook(1, 1);
                service.sendToRepair(2);
                service.finishRepair(2);
            } finally {
                System.setOut(screen);
            }
            String text = printed.toString(StandardCharsets.UTF_8).strip();
            if (!text.isEmpty()) {
                throw new IllegalStateException("сервис напечатал: «" + text + "». Печатает только Main");
            }
        });

        System.out.println("OK " + passed + " из " + total);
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

    private static void contains(String text, String part) {
        if (!text.contains(part)) {
            throw new IllegalStateException("ждали текст со словами «" + part + "», получили <" + text + ">");
        }
    }
}
