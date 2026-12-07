package org.example.service;

import org.example.model.Loan;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class LoanFileTest {
    private Loan loan1;

    @BeforeEach
    void setUp() {
        loan1 = new Loan(1, 1, LocalDate.of(2026, 12, 5));
    }

    @Test
    void shouldGetRightObject() {
        Assertions.assertEquals(loan1, LoanFile.parse("1;1;2026-12-05"));
    }

    @Test
    void shouldGetSomeExceptionWhenYouWantParseObject() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> LoanFile.parse("1;1;2026-13-01"));
    }

    @Test
    void shouldGetString() {
        Assertions.assertEquals("1;1;2026-12-05", LoanFile.toLine(loan1));
    }

    @Test
    void getExceptionWhenYouPutWrongObject() {
        Assertions.assertThrows(IllegalArgumentException.class, ()-> LoanFile.toLine(new Loan(1,1, null)));
    }
}
