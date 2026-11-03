package org.jabref.logic.accessibility;

import org.jabref.gui.fieldeditors.contextmenu.DefaultMenu;
import org.jabref.model.entry.BibEntry;
import org.jabref.model.entry.field.Field;
import org.jabref.model.entry.field.StandardField;

import java.util.Optional;

public class AccessibilityTextFormatter {
    Optional<String> DEFAULT_TEXT = Optional.of("[not specified]");

    public String formatAccessibilitytext(BibEntry entry) {
        Optional<String> accessibilityAuthorField = entry.getFieldLatexFree(StandardField.AUTHOR);
        if (!entry.getFieldLatexFree(StandardField.AUTHOR).isPresent()) {
            accessibilityAuthorField = DEFAULT_TEXT;
        }
        Optional<String> accessibilityTitleField = entry.getFieldLatexFree(StandardField.TITLE);
        if (!entry.getFieldLatexFree(StandardField.TITLE).isPresent()) {
            accessibilityTitleField = DEFAULT_TEXT;
        }
        Optional<String> accessibilityYearField = entry.getFieldLatexFree(StandardField.YEAR);
        if (!entry.getFieldLatexFree(StandardField.YEAR).isPresent()) {
            accessibilityYearField = DEFAULT_TEXT;
        }
        Optional<String> accessibilityJournalField = entry.getFieldLatexFree(StandardField.JOURNAL);
        if (!entry.getFieldLatexFree(StandardField.JOURNAL).isPresent()) {
            accessibilityJournalField = DEFAULT_TEXT;
        }
        Optional<String> accessibilityAbstractField = entry.getFieldLatexFree(StandardField.ABSTRACT);
        if (!entry.getFieldLatexFree(StandardField.ABSTRACT).isPresent()) {
            accessibilityAbstractField = DEFAULT_TEXT;
        }


        String formattedAccessibilityText = "The title of this entry is " + accessibilityTitleField.get() + ", written by " + accessibilityAuthorField.get() +
              " in " + accessibilityYearField.get() + ". It was published in " + accessibilityJournalField.get() + ". Here is the abstract: " + accessibilityAbstractField.get();



      return formattedAccessibilityText;
    }
}
