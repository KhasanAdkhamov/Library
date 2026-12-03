package org.example.service;

import org.example.model.*;

import java.time.LocalDate;
import java.util.*;

//если у нас id = null и книга без id, то мы без бросаем IllegalArgumentException
//если у нас нет объекта с таким id NoSuchElementException
//если книга уже выдана IllegalStateException

//доработать статус книги в libraryService
public class LibraryService{
    private Repository<Book> bookRepository;
    private Repository<User> userRepository;
    private Map<Integer, Loan> loans;

    public LibraryService() {
        this.bookRepository = new Repository<>();
        this.userRepository = new Repository<>();
        loans = new HashMap<>();
    }

    public void addBook(Book book) {
        bookRepository.add(book);
    }

    public void addUser(User user) {
        userRepository.add(user);
    }

    public  void borrowBook(Integer userId, Integer bookId, LocalDate takenOn) {
        Book book = bookRepository.getById(bookId);
        User user = userRepository.getById(userId);
        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new IllegalStateException("Книгу нельзя выдать");
        }
        Loan loan = new Loan(bookId, userId, takenOn);
        user.addBook(book);
        book.borrow();
        loans.put(bookId, loan);
    }

    public void borrowBook(Integer userId, Integer bookId) {
        borrowBook(userId, bookId, LocalDate.now());
    }

    public Optional<Loan> loanOf(Integer bookId) {
        Loan loan = loans.get(bookId);
        return Optional.ofNullable(loan);
    }

    public void returnBook(Integer userId, Integer bookId) {
        Book book = bookRepository.getById(bookId);
        User user = userRepository.getById(userId);
        if (!user.hasBook(book)) {
            throw new IllegalStateException("книги нет у пользователя");
        }
        if (loanOf(bookId).equals(Optional.empty())) {
            throw new NoSuchElementException("нет информации о дате и выдачи книги");
        }
        loans.remove(bookId);
        book.giveBack();
        user.removeBook(book);
        System.out.println(user.getName() + " вернул " + book.getTitle() + " книгу обратно ");
    }


//    public void setBooks(Repository<Book> books) {
//        this.books = books;
//    }
//
//    public void setUsers(Repository<User> users) {
//        this.users = users;
//    }

    public void deleteBook(Integer bookId) {
        Book book = bookRepository.getById(bookId);
        if (book.getStatus() == BookStatus.IN_REPAIR) {
            bookRepository.delete(bookId);
            return;
        }
        if (book.getStatus() != BookStatus.AVAILABLE) {
            throw new IllegalStateException("нельзя удалить книгу, так как она у пользователя");
        }
        bookRepository.delete(bookId);
    }

    public void deleteUser(Integer userId) {
        User user = userRepository.getById(userId);
        if (!user.getBooks().isEmpty()) {
            throw new IllegalStateException("у читателя есть книги");
        }
        userRepository.delete(user.getId());
    }

    public void sendToRepair(Integer bookId) {
        Book book = bookRepository.getById(bookId);
        book.sendToRepair();
        System.out.println("книга в ремонте");
    }

    public void finishRepair(Integer bookId) {
        Book book = bookRepository.getById(bookId);
        book.finishRepair();
    }

    public List<Book> getBooks() {
        return bookRepository.findAll();
    }

    public Book getBookById(Integer id) {
        return bookRepository.getById(id);
    }
    public User getUserById(Integer id) {
        return userRepository.getById(id);
    }

    public List<Loan> getLoans() {
        return loans.values().stream()
                .sorted(Comparator.comparingInt(Loan::bookId))
                .toList();
    }

    public void restoreLoan(Loan loan) {
        Book book = bookRepository.getById(loan.bookId());
        User user = userRepository.getById(loan.userId());
        if(book.getStatus() != BookStatus.BORROWED) {
            throw new IllegalStateException("книги не выдавалась");
        }
        user.addBook(book);
        loans.put(book.getId(), loan);
    }
}
