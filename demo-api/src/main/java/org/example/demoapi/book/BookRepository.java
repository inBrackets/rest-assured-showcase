package org.example.demoapi.book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {

    Book save(Book book);

    Optional<Book> findById(long id);

    List<Book> findAll();

    boolean deleteById(long id);

    long count();
}
