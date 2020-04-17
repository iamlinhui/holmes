package cn.promptness.example.service.impl;

import cn.promptness.example.domain.Book;
import cn.promptness.example.service.BookService;
import cn.promptness.holmes.core.pojo.Holmes;
import org.springframework.stereotype.Service;

@Service
public class BookServiceImpl implements BookService {

    @Holmes(
            inStrategyKey = "'inGetBook'",
            outStrategyKey = "'outGetBook'",
            uniqueKey = "#book.id",
            describe = "获取书籍参数校验"
    )
    @Override
    public Book getBook(Book book) {

        book.setName("笑傲江湖");
        book.setPrice(50);

        return book;
    }
}
