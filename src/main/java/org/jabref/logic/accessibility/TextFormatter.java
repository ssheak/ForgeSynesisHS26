package org.jabref.logic.accessibility;

import org.jabref.model.entry.BibEntry;
import org.jabref.model.entry.field.Field;
import org.jabref.model.entry.field.StandardField;

public class TextFormatter {
    public String formatAccessibilitytext(BibEntry entry) {
        String field = entry.getFieldLatexFree(StandardField.AUTHOR);
    }
}
