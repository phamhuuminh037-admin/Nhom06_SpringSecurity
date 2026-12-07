package vn.edu.securitydemo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import vn.edu.securitydemo.service.BookService;

@Controller
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /** GET: ADMIN và USER đều được xem. */
    @GetMapping("/books")
    public String list(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "books";
    }

    /** POST cùng nhánh URL /books/**: chỉ ADMIN (cấu hình theo HTTP method trong SecurityConfig). */
    @PostMapping("/books/{id}/delete")
    public String delete(@PathVariable int id) {
        bookService.deleteById(id);
        return "redirect:/books";
    }
}
