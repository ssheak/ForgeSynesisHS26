package org.jabref.logic.accessibility;

import org.jabref.model.entry.BibEntry;
import org.jabref.model.entry.field.StandardField;
import org.jabref.model.entry.types.StandardEntryType;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccessibilityTextFormatterTest {

    @Test
    void formatsCompleteEntry() {

        BibEntry entry = new BibEntry(StandardEntryType.Article);

        entry.setField(StandardField.TITLE, "Design Patterns");
        entry.setField(StandardField.AUTHOR, "Erich Gamma");
        entry.setField(StandardField.YEAR, "1994");
        entry.setField(StandardField.JOURNAL, "Journal of Software");
        entry.setField(StandardField.ABSTRACT, "This book explains software design.");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        String expected = "The title of this entry is Design Patterns, "
                + "written by Erich Gamma in 1994. "
                + "It was published in Journal of Software. "
                + "Here is the abstract: This book explains software design.";

        assertEquals(expected, actual);
    }

    @Test
    void formatsEntryWithoutTitle() {

        BibEntry entry = new BibEntry(StandardEntryType.Article);

        entry.setField(StandardField.AUTHOR, "Erich Gamma");
        entry.setField(StandardField.YEAR, "1994");
        entry.setField(StandardField.JOURNAL, "Journal of Software");
        entry.setField(StandardField.ABSTRACT, "A book about software.");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        String expected = "The title of this entry is [not specified], "
                + "written by Erich Gamma in 1994. "
                + "It was published in Journal of Software. "
                + "Here is the abstract: A book about software.";

        assertEquals(expected, actual);
    }

    @Test
    void formatsEntryWithoutAuthor() {

        BibEntry entry = new BibEntry(StandardEntryType.Article);

        entry.setField(StandardField.TITLE, "Design Patterns");
        entry.setField(StandardField.YEAR, "1994");
        entry.setField(StandardField.JOURNAL, "Journal of Software");
        entry.setField(StandardField.ABSTRACT, "A book about software.");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        String expected = "The title of this entry is Design Patterns, "
                + "written by [not specified] in 1994. "
                + "It was published in Journal of Software. "
                + "Here is the abstract: A book about software.";

        assertEquals(expected, actual);
    }

    @Test
    void usesEntryTypeNameUnchanged() {

        BibEntry entry = new BibEntry(StandardEntryType.Article);
        entry.setField(StandardField.TITLE, "Design Patterns");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        assertTrue(actual.startsWith("This article titled Design Patterns"));
    }

    @Test
    void omitsPublisherPartWhenPublisherMissing() {

        BibEntry entry = new BibEntry(StandardEntryType.Article);

        entry.setField(StandardField.TITLE, "Design Patterns");
        entry.setField(StandardField.YEAR, "1994");
        entry.setField(StandardField.ABSTRACT, "A book about software.");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        String expected = "This article titled Design Patterns in 1994. "
                + "The abstract: A book about software.";

        assertEquals(expected, actual);
    }

    @Test
    void usesYearFromDateWhenYearMissing() {

        BibEntry entry = new BibEntry(StandardEntryType.Article);

        entry.setField(StandardField.TITLE, "Design Patterns");
        entry.setField(StandardField.DATE, "2015-05-28");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        assertTrue(actual.contains(" in 2015."));
    }

    @Test
    void omitsYearPartWhenYearAndDateMissing() {

        BibEntry entry = new BibEntry(StandardEntryType.Article);

        entry.setField(StandardField.TITLE, "Design Patterns");
        entry.setField(StandardField.PUBLISHER, "Addison-Wesley");
        entry.setField(StandardField.ABSTRACT, "A book about software.");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        String expected = "This article titled Design Patterns "
                + "published by Addison-Wesley. "
                + "The abstract: A book about software.";

        assertEquals(expected, actual);
    }

    @Test
    void usesWithoutTitleWhenTitleMissing() {
        BibEntry entry = new BibEntry(StandardEntryType.Misc);

        entry.setField(StandardField.YEAR, "1994");
        entry.setField(StandardField.ABSTRACT, "A book about software.");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        assertTrue(actual.startsWith("This misc without title"));
    }


    @Test
    void appendsNoAbstractAvailableWhenAbstractMissing() {
        BibEntry entry = new BibEntry(StandardEntryType.Book);

        entry.setField(StandardField.TITLE, "Design Patterns");
        entry.setField(StandardField.YEAR, "1994");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        assertTrue(actual.endsWith("No abstract available."));
    }


    @Test
    void formatsEntryWithOnlyType() {
        BibEntry entry = new BibEntry(StandardEntryType.Misc);

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        String expected = "This misc without title. No abstract available.";

        assertEquals(expected, actual);
    }


    @Test
    void convertsLatexCommandsToUnicode() {
        BibEntry entry = new BibEntry(StandardEntryType.Article);

        entry.setField(StandardField.TITLE, "M\\\"{u}ller");
        entry.setField(StandardField.ABSTRACT, "\\'{e}tude");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        assertTrue(actual.contains("Müller"));
        assertTrue(actual.contains("étude"));
    }


    @Test
    void removesCurlyBraces() {
        BibEntry entry = new BibEntry(StandardEntryType.Article);

        entry.setField(StandardField.TITLE, "{Design} {Patterns}");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String actual = formatter.formatAccessibilitytext(entry);

        assertTrue(actual.contains("Design Patterns"));
        assertFalse(actual.contains("{"));
        assertFalse(actual.contains("}"));
    }


    @Test
    void sameFieldsProduceSameSentence() {
        BibEntry entry1 = new BibEntry(StandardEntryType.Article);
        entry1.setField(StandardField.TITLE, "Design Patterns");
        entry1.setField(StandardField.AUTHOR, "Erich Gamma");
        entry1.setField(StandardField.YEAR, "1994");

        BibEntry entry2 = new BibEntry(StandardEntryType.Article);
        entry2.setField(StandardField.TITLE, "Design Patterns");
        entry2.setField(StandardField.AUTHOR, "Erich Gamma");
        entry2.setField(StandardField.YEAR, "1994");

        AccessibilityTextFormatter formatter = new AccessibilityTextFormatter();

        String result1 = formatter.formatAccessibilitytext(entry1);
        String result2 = formatter.formatAccessibilitytext(entry2);

        assertEquals(result1, result2);
    }


}
