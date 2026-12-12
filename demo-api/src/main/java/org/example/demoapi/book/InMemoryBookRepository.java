package org.example.demoapi.book;

import java.util.List;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
class InMemoryBookRepository implements BookRepository {

    private final NavigableMap<Long, Book> store = new ConcurrentSkipListMap<>();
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
        return List.copyOf(store.values()); // skip-list map iterates in id order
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
