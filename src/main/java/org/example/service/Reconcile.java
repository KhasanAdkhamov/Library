package org.example.service;

import org.example.model.Book;
import org.example.model.BookStatus;
import org.example.model.Loan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public class Reconcile {
    public static List<String> problems(List<Book> books, List<Loan> loans) {
        Map<Integer, Book> bookById = new HashMap<>();
        for (Book book : books) {
            bookById.put(book.getId(), book);
        }
        TreeSet<Integer> loanedIds = new TreeSet<>();
        for (Loan loan : loans) {
            loanedIds.add(loan.bookId());
        }
        TreeSet<Integer> allIds = new TreeSet<>(bookById.keySet());
        allIds.addAll(loanedIds);

        List<String> problems = new ArrayList<>();
        for (Integer id : allIds) {
            Book book = bookById.get(id);
            boolean loaned = loanedIds.contains(id);
            if (book == null) {
                problems.add("книга " + id + ": есть выдача, а книги нет");
            } else if (loaned && book.getStatus() != BookStatus.BORROWED) {
                problems.add("книга " + id + ": есть выдача, а книга " + book.getStatus().title());
            } else if (!loaned && book.getStatus() == BookStatus.BORROWED) {
                problems.add("книга " + id + ": выдана, а выдачи нет");
            }
        }
        return List.copyOf(problems);
    }
}
