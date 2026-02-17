package com.example

import grails.converters.JSON
import groovy.transform.CompileStatic

@CompileStatic
class BugDemoController {

    def index() {
        // Check if BookService has @CompileStatic annotation.
        // If it does NOT (workaround applied), the bug is present but avoided.
        boolean hasCompileStatic = BookService.getAnnotation(CompileStatic) != null

        Map result = [
            bug_present       : !hasCompileStatic,
            description       : '@CompileStatic on @Service abstract class with injected @Service properties causes compilation failure',
            workaround_applied: !hasCompileStatic,
            details           : hasCompileStatic
                ? 'BookService has @CompileStatic — bug is fixed or not triggered'
                : 'BookService omits @CompileStatic to avoid ServiceTransformation AST bug',
            reproduce         : 'Add @CompileStatic to BookService.groovy and run: ./gradlew compileGroovy'
        ] as Map
        render result as JSON
    }
}
