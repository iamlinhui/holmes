package cn.promptness.example;

import cn.promptness.example.domain.Book;
import cn.promptness.example.service.BookService;
import cn.promptness.holmes.core.config.EnableHolmes;
import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@SpringBootApplication
//@EnableApolloConfig(value = {"application", "holmes"})
@EnableHolmes(basePackages = {"cn.promptness.example.domain"}, resources = {"classpath:/holmes.properties"})
@RestController
@EnableAsync
public class BookApplication {

    @Resource
    private BookService bookService;

    public static void main(String[] args) {
        SpringApplication.run(BookApplication.class, args);
    }

    @GetMapping
    public Book book(Book book) {
        return bookService.getBook(book);
    }


}
