package org.example.demoapi.book;

import java.util.List;

import org.example.demoapi.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private static final String RESOURCE = "Book";

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public BookPage search(String author, Genre genre, int page, int size) {
        List<Book> matching = repository.findAll().stream()
                .filter(book -> author == null || book.author().equalsIgnoreCase(author))
                .filter(book -> genre == null || book.genre() == genre)
                .toList();

        int from = Math.min(page * size, matching.size());
        int to = Math.min(from + size, matching.size());
        int totalPages = (int) Math.ceil((double) matching.size() / size);
        return new BookPage(matching.subList(from, to), page, size, matching.size(), totalPages);
    }

    public Book get(long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(RESOURCE, id));
    }

    public Book create(BookRequest request) {
        return repository.save(request.toBook(null));
    }

    public Book replace(long id, BookRequest request) {
        get(id);
        return repository.save(request.toBook(id));
    }

    public Book patch(long id, BookPatchRequest patch) {
        return repository.save(patch.applyTo(get(id)));
    }

    public void delete(long id) {
        if (!repository.deleteById(id)) {
            throw new ResourceNotFoundException(RESOURCE, id);
        }
    }

    public long count() {
        return repository.count();
    }
}
