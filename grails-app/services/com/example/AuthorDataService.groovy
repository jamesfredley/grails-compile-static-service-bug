package com.example

import grails.gorm.services.Service

@Service(Author)
interface AuthorDataService {
    Author get(Serializable id)
    Author save(Author author)
    void delete(Serializable id)
    List<Author> list()
}
