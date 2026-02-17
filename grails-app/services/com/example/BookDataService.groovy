package com.example

/**
 * Pure data access interface for Book.
 * No @Service annotation here — BookService (abstract class) carries @Service(Book)
 * and auto-implements all these methods.
 */
interface BookDataService {
    Book get(Serializable id)
    Book save(Book book)
    void delete(Serializable id)
    List<Book> list()
}
