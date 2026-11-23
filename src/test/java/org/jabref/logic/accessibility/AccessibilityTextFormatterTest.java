package org.jabref.logic.accessibility;

import org.jabref.model.entry.BibEntry;
import org.jabref.model.entry.field.StandardField;
import org.jabref.model.entry.types.StandardEntryType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccessibilityTextFormatterTest {

    private AccessibilityTextFormatter formatter;

    @BeforeEach
    void setUp() {
        formatter = new AccessibilityTextFormatter();
    }

    @Test
    void formatsCompleteEntry() {
        BibEntry entry = new BibEntry(StandardEntryType.Book);
        entry.setField(StandardField.TITLE, "Design Patterns");
        entry.setField(StandardField.AUTHOR, "Gamma et al.");
        entry.setField(StandardField.PUBLISHER, "Addison-Wesley");
        entry.setField(StandardField.YEAR, "1994");
        entry.setField(StandardField.ABSTRACT, "A handbook of software reuse.");

        String result = formatter.formatAccessibilitytext(entry);

        assertEquals(
            "This book titled 'Design Patterns' published by Addison-Wesley in 1994. The abstract: A handbook of software reuse.",
            result
        );
    }

    @Test
    void omitsPublisherPartWhenPublisherMissing() {
        BibEntry entry = new BibEntry(StandardEntryType.Article);
        entry.setField(StandardField.TITLE, "Clean Code");
        entry.setField(StandardField.YEAR, "2008");
        entry.setField(StandardField.ABSTRACT, "Properties of clean code.");

        String result = formatter.formatAccessibilitytext(entry);

        assertEquals(
            "This article titled 'Clean Code' in 2008. The abstract: Properties of clean code.",
            result
        );
    }

    @Test
    void usesYearFromDateWhenYearMissing() {
        BibEntry entry = new BibEntry(StandardEntryType.Book);
        entry.setField(StandardField.TITLE, "Test Book");
        entry.setField(StandardField.PUBLISHER, "Test Pub");
        entry.setField(StandardField.DATE, "2015-05-28");
        entry.setField(StandardField.ABSTRACT, "Abstract text.");

        String result = formatter.formatAccessibilitytext(entry);

        assertEquals(
            "This book titled 'Test Book' published by Test Pub in 2015. The abstract: Abstract text.",
            result
        );
    }

    @Test
    void appendsNoAbstractAvailableWhenAbstractMissing() {
        BibEntry entry = new BibEntry(StandardEntryType.Book);
        entry.setField(StandardField.TITLE, "Short Book");
        entry.setField(StandardField.PUBLISHER, "Pub");
        entry.setField(StandardField.YEAR, "2020");

        String result = formatter.formatAccessibilitytext(entry);

        assertEquals(
            "This book titled 'Short Book' published by Pub in 2020. No abstract available.",
            result
        );
    }

    @Test
    void formatsEntryWithOnlyType() {
        BibEntry entry = new BibEntry(StandardEntryType.Misc);

        String result = formatter.formatAccessibilitytext(entry);

        assertEquals(
            "This misc without title. No abstract available.",
            result
        );
    }
}
