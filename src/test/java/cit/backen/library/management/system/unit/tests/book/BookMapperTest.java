package cit.backen.library.management.system.unit.tests.book;

import cit.backen.library.management.system.book.dto.BookResponse;
import cit.backen.library.management.system.book.enums.Edition;
import cit.backen.library.management.system.book.enums.Status;
import cit.backen.library.management.system.book.mapper.BookMapper;
import cit.backen.library.management.system.book.model.Book;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BookMapperTest {

    private final BookMapper bookMapper = new BookMapper();

    @Test
    void bookModelToResponseCopiesEveryField() {

        Book book = new Book(
                "12XC90",
                "Clean Code",
                Edition.FIRST,
                "Robert C. Martin",
                Status.AVAILABLE
        );

        book.setId(1L);


        BookResponse response = bookMapper.bookModelToResponse(book);

        assertThat(response.id()).isEqualTo(book.getId());
        assertThat(response.isbn()).isEqualTo(book.getIsbn());
        assertThat(response.title()).isEqualTo(book.getTitle());
        assertThat(response.author()).isEqualTo(book.getAuthor());
        assertThat(response.edition()).isEqualTo(book.getEdition());
        assertThat(response.status()).isEqualTo(book.getStatus());
    }
}
