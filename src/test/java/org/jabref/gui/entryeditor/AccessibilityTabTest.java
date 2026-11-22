package org.jabref.gui.entryeditor;

import javafx.application.Platform;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import org.jabref.logic.accessibility.AccessibilityTextFormatter;
import org.jabref.model.entry.BibEntry;
import org.jabref.model.entry.field.StandardField;
import org.jabref.model.entry.types.StandardEntryType;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AccessibilityTabTest {

    @BeforeAll
    static void initializeJavaFX() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            // JavaFX was already initialized.
            latch.countDown();
        }

        assertTrue(latch.await(10, TimeUnit.SECONDS));
    }

    private void runOnFxThread(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        task.get(10, TimeUnit.SECONDS);
    }

    private TextArea getTextArea(AccessibilityTab tab) {
        VBox layout = (VBox) tab.getContent();
        return (TextArea) layout.getChildren().get(0);
    }

    // Additional baseline test
    @Test
    void displaysFormattedText() throws Exception {
        runOnFxThread(() -> {
            BibEntry entry = new BibEntry(StandardEntryType.Article);
            entry.setField(StandardField.TITLE, "Design Patterns");

            AccessibilityTab tab = new AccessibilityTab();
            tab.bindToEntry(entry);

            String expected = new AccessibilityTextFormatter()
                    .formatAccessibilitytext(entry);

            assertEquals(expected, getTextArea(tab).getText());
        });
    }

    // Official Testplan test 1
    @Test
    void rebuildsSentenceWhenFieldChanges() throws Exception {
        runOnFxThread(() -> {
            BibEntry entry = new BibEntry(StandardEntryType.Article);
            entry.setField(StandardField.TITLE, "Old Title");

            AccessibilityTab tab = new AccessibilityTab();
            tab.bindToEntry(entry);

            entry.setField(StandardField.TITLE, "New Title");

            assertTrue(
                    getTextArea(tab).getText().contains("New Title"),
                    "The displayed text should update when an entry field changes"
            );
        });
    }

    // Official Testplan test 5
    @Test
    void defaultFontSizeIs18pt() throws Exception {
        runOnFxThread(() -> {
            AccessibilityTab tab = new AccessibilityTab();

            assertEquals(
                    18.0,
                    getTextArea(tab).getFont().getSize(),
                    0.01
            );
        });
    }
}
