package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.BookInfo;
import org.example.service.BookInfoClient;

import java.io.IOException;
import java.util.Optional;

public class BookInfoMain {
    public static void main(String[] args) throws IOException, InterruptedException {
        BookInfoClient bookInfoClient = new BookInfoClient("http://localhost:8080");
        ObjectMapper objectMapper = new ObjectMapper();
        for (int bookId: new int[]{1,99,500}) {
            try {
                Optional<String> s = bookInfoClient.find(bookId);

                if (s.isPresent()) {
                    BookInfo bookInfo = objectMapper.readValue(s.get(), BookInfo.class);
                    System.out.println("книга найдена с id: " + bookId + " " + bookInfo.title());
                } else {
                    System.out.println("книга c id: " + bookId + " не найдена");
                }
            } catch (IOException ex) {
                System.out.println("книга с id: " + bookId + ", ошибка сервера 500");
            }
        }

    }
}
