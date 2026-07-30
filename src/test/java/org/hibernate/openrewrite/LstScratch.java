package org.hibernate.openrewrite;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.NamedNativeQuery;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;

// Case 1: DML — should become @NamedStatement
@NamedQuery(name = "Book.deleteOld", query = "delete from Book where year < 2000")
@Entity
class BookDml {
	@Id Long id;
}

// Case 2: SELECT — must NOT change
@NamedQuery(name = "Book.findAll", query = "select b from Book b")
@Entity
class BookSelect {
	@Id Long id;
}

// Case 3: mixed container
@NamedQueries({
  @NamedQuery(name = "Book.findAll",   query = "select b from Book b"),
  @NamedQuery(name = "Book.deleteOld", query = "delete from Book where year < 2000")
})
@Entity
class BookMixed {
	@Id Long id;
}

// Case 4: native DML — should become @NamedNativeStatement
@NamedNativeQuery(name = "Book.nativeDelete", query = "delete from BOOK where year < 2000")
@Entity
class BookNative {
	@Id Long id;
}