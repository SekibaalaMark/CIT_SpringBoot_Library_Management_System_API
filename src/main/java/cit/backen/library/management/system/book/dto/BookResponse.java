package cit.backen.library.management.system.book.dto;

import cit.backen.library.management.system.book.enums.Edition;
import cit.backen.library.management.system.book.enums.Status;
import lombok.Data;

import java.io.Serializable;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author ,
        Edition edition,
        Status status) implements Serializable {}
