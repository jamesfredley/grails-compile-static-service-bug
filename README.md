# @CompileStatic + @Service AST Bug — Sample Application

Demonstrates that `@CompileStatic` (or `@GrailsCompileStatic`) on a `@Service` abstract class fails to compile when the class has properties of other `@Service` types.

## Bug Description

When a `@Service` abstract class:
1. Has `@CompileStatic` annotation
2. Has a property whose type is annotated with `@Service` (e.g., `AuthorDataService authorDataService`)
3. Has custom methods with return statements

Compilation fails with:

```
BUG! exception in phase 'instruction selection' in source unit '...'
Unexpected return statement at -1:-1 return authorDataService
```

## Root Cause

`ServiceTransformation` (SEMANTIC_ANALYSIS phase) generates lazy getters on the abstract class's `PropertyNode` for each `@Service`-typed property. These getters:

1. Reference `varX('datastore')` — a field that only exists on the generated `$ServiceImplementation` class, NOT on the abstract class
2. Use `returnS(fieldVar)` in the getter block — `StaticTypeCheckingVisitor.visitProperty()` does not handle `ReturnStatement` in property getter blocks, triggering the "Unexpected return statement" error

Under dynamic Groovy (no `@CompileStatic`), neither issue surfaces because variable references are resolved at runtime and the type checker is not invoked.

## How to Reproduce

1. Open `grails-app/services/com/example/BookService.groovy`
2. Uncomment `@CompileStatic` (currently commented out as a workaround)
3. Run: `./gradlew compileGroovy`
4. Observe compilation failure

## Current Workaround

Omit `@CompileStatic` on the affected service class. See the comment in `BookService.groovy`.

## How to Run (with workaround applied)

```bash
./gradlew bootRun
# Then visit: http://localhost:8080/bugDemo/index
# Returns JSON: { "bug_present": true, ... }
```

## Files

| File | Purpose |
|------|---------|
| `grails-app/domain/com/example/Book.groovy` | Simple domain class |
| `grails-app/domain/com/example/Author.groovy` | Simple domain class |
| `grails-app/services/com/example/AuthorDataService.groovy` | `@Service(Author)` interface-only Data Service — its type triggers the bug when injected into BookService |
| `grails-app/services/com/example/BookDataService.groovy` | Interface (contract) for Book CRUD — implemented by BookService |
| `grails-app/services/com/example/BookService.groovy` | Abstract class with `@Service(Book)` — has `AuthorDataService` property that triggers the bug |
| `grails-app/controllers/com/example/BugDemoController.groovy` | Returns JSON confirming bug presence |

## Environment

- Grails: 7.0.7
- Groovy: 4.0.30
- GORM: 7.0.7
- Spring Boot: 3.5.10
- JDK: 17 (Amazon Corretto)
