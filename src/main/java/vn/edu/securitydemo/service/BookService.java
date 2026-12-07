package vn.edu.securitydemo.service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;

import vn.edu.securitydemo.model.Book;

/** Dịch vụ sách dùng dữ liệu giả trong bộ nhớ để tập trung vào phần bảo mật. */
@Service
public class BookService {

    private final List<Book> books = new CopyOnWriteArrayList<>(List.of(
            new Book(1, "Lập trình Java cơ bản", 120_000),
            new Book(2, "Spring Boot thực chiến", 185_000),
            new Book(3, "Cơ sở dữ liệu MySQL", 150_000),
            new Book(4, "Thiết kế web với Thymeleaf", 99_000)));

    public List<Book> findAll() {
        return List.copyOf(books);
    }

    public void deleteById(int id) {
        books.removeIf(book -> book.id() == id);
    }
}
