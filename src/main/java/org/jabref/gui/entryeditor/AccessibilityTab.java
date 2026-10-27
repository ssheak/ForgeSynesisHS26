package org.jabref.gui.entryeditor;

import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import org.jabref.logic.accessibility.AccessibilityTextFormatter;
import org.jabref.logic.l10n.Localization;
import org.jabref.model.entry.BibEntry;

public class AccessibilityTab extends EntryEditorTab {

  private final TextArea textView = new TextArea();

  private final AccessibilityTextFormatter textFormatter = new AccessibilityTextFormatter();

  public AccessibilityTab() {
    setText("Accessibility");
    setTooltip(new Tooltip(Localization.lang("Accessibility features")));
    setClosable(false);

    VBox layout = new VBox(10);

    textView.setWrapText(true);
    textView.setEditable(false);

    layout.getChildren().addAll(textView);

    setContent(layout);
  }

  @Override
  public boolean shouldShow(BibEntry entry) {
    return true;
  }

  @Override
  protected void bindToEntry(BibEntry entry) {
    String summarySentence = textFormatter.formatAccessibilitytext(entry);
    textView.setText(summarySentence);
  }
}
