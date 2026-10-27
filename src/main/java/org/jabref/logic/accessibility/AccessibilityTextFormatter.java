package org.jabref.logic.accessibility;

import org.jabref.model.entry.BibEntry;
import org.jabref.model.entry.field.Field;
import org.jabref.model.entry.field.StandardField;

import java.util.Optional;

public class AccessibilityTextFormatter {
    public String formatAccessibilitytext(BibEntry entry) {
      Optional<String> authorField = entry.getFieldLatexFree(StandardField.ABSTRACT);

      if (!authorField.isEmpty()) {
        System.out.println(authorField.get());
      }



      return "This returns YES";
    }
}
