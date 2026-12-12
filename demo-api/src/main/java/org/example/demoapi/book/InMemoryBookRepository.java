package org.example.demoapi.book;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
class InMemoryBookRepository implements BookRepository {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Book save(Book book) {
        Book toStore = book.id() == null ? book.withId(sequence.incrementAndGet()) : book;
        store.put(toStore.id(), toStore);
        return toStore;
    }

    @Override
    public Optional<Book> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Book> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Book::id))
                .toList();
    }

    @Override
    public boolean deleteById(long id) {
        return store.remove(id) != null;
    }

    @Override
    public long count() {
        return store.size();
    }
}
