package com.example

import grails.gorm.services.Service
import grails.gorm.transactions.Transactional

// NOTE: @CompileStatic omitted due to GORM ServiceTransformation AST bug.
//
// When @CompileStatic (or @GrailsCompileStatic) is used on a @Service abstract class
// that has properties of other @Service types (like AuthorDataService below),
// compilation fails with:
//
//   BUG! exception in phase 'instruction selection' in source unit '...'
//   Unexpected return statement at -1:-1 return authorDataService
//
// Root cause: ServiceTransformation generates lazy getters on the abstract class's
// PropertyNode referencing a 'datastore' field that only exists on the generated
// $BookServiceImplementation class. StaticTypeCheckingVisitor.visitProperty() then
// fails because it encounters ReturnStatement in a property getter block — something
// the static type checker does not expect.
//
// To reproduce: Uncomment @CompileStatic below and run: ./gradlew compileGroovy
//
// import groovy.transform.CompileStatic
// @CompileStatic

@Service(Book)
@Transactional
abstract class BookService implements BookDataService {

    // This property triggers the bug: AuthorDataService has @Service(Author),
    // so ServiceTransformation generates a lazy getter on this abstract class.
    AuthorDataService authorDataService

    Book createBookWithAuthorCheck(String title, Serializable authorId) {
        Author author = authorDataService.get(authorId)
        if (author == null) {
            throw new IllegalArgumentException("Author not found: ${authorId}")
        }
        Book book = new Book(title: "${title} by ${author.name}")
        return save(book)
    }
}
