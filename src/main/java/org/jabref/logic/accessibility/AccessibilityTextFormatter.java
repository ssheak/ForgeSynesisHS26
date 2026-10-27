package org.jabref.logic.accessibility;

import org.jabref.model.entry.BibEntry;
import org.jabref.model.entry.field.Field;
import org.jabref.model.entry.field.StandardField;

import java.util.Optional;

public class AccessibilityTextFormatter {
    public String formatAccessibilitytext(BibEntry entry) {
      String accessibilityAuthorField = entry.getFieldLatexFree(StandardField.AUTHOR).toString();
      String accessibilityTitleField = entry.getFieldLatexFree(StandardField.TITLE).toString();
      String accessibilityYearField = entry.getFieldLatexFree(StandardField.YEAR).toString();
      String accessibilityJournalField = entry.getFieldLatexFree(StandardField.JOURNAL).toString();
      String accessibilityAbstractField = entry.getFieldLatexFree(StandardField.ABSTRACT).toString();

      String formattedAccessibilityText = "The title of this entry is " + accessibilityTitleField + ", written by " + accessibilityAuthorField +
              " in " + accessibilityYearField + ". It was published in " + accessibilityJournalField + ". Here is the abstract: " + accessibilityAbstractField;



      return formattedAccessibilityText;
    }
}
