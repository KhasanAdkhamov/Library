package org.example.service;

import org.example.model.Loan;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class LoanFile {
    public static final String HEADER = "bookId;userId;takenOn";

    public static String toLine(Loan loan) {
        return loan.bookId() + ";" + loan.userId() + ";" + loan.takenOn();
    }

    public static Loan parse(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("В строке выдачи должно быть 3 поля: " + line);
        }
        try {
            return new Loan(Integer.valueOf(parts[0].trim()), Integer.valueOf(parts[1].trim()),
                    LocalDate.parse(parts[2].trim()));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Не число в строке: " + line);
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException("Не дата в строке: " + line);
        }
    }

    public static List<String> write(List<Loan> loans) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Loan loan : loans) {
            lines.add(toLine(loan));
        }
        return List.copyOf(lines);
    }

    public static List<Loan> read(List<String> lines) {
        if (lines.isEmpty() || !lines.get(0).trim().equals(HEADER)) {
            throw new IllegalArgumentException("Нет заголовка " + HEADER);
        }
        List<Loan> loans = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) {
                continue;
            }
            try {
                loans.add(parse(lines.get(i)));
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("Строка " + (i + 1) + ": " + error.getMessage());
            }
        }
        return List.copyOf(loans);
    }

    public static void save(Path path, List<Loan> loans) throws IOException {
        Files.write(path, write(loans));
    }

    public static List<Loan> load(Path path) throws IOException {
        return read(Files.readAllLines(path));
    }
}
