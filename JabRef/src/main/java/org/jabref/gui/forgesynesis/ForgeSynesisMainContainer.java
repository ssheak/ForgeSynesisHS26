
package org.jabref.gui.forgesynesis;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;

import org.jabref.gui.DialogService;
import org.jabref.gui.LibraryTabContainer;
import org.jabref.gui.StateManager;
import org.jabref.gui.forgesynesis.api.ForgeSynesisService;
import org.jabref.gui.forgesynesis.deckbrowser.DeckBrowserView;
import org.jabref.gui.forgesynesis.mainwindow.ForgeSynesisView;

import com.google.gson.GsonBuilder;

public class ForgeSynesisMainContainer extends StackPane {

    private final ForgeSynesisView forgeSynesisView;
    private final DeckBrowserView deckBrowserView;

    public ForgeSynesisMainContainer(
            LibraryTabContainer libraryTabContainer,
            StateManager stateManager,
            DialogService dialogService) {

        forgeSynesisView = new ForgeSynesisView(
                libraryTabContainer,
                stateManager,
                new ForgeSynesisService(),
                this
        );

        deckBrowserView = new DeckBrowserView(
                this,
                dialogService
        );

        getChildren().addAll(forgeSynesisView, deckBrowserView);

        showForge();
        forgeSynesisView.refreshLinkedFiles();
    }

    /**
     * Changes the view to show the generation window.
     */
    public void showForge() {
        forgeSynesisView.setVisible(true);
        deckBrowserView.setVisible(false);
        forgeSynesisView.toFront();
    }

    /**
     * Changes the view to show the deck browser.
     */
    public void showDeck() {
        forgeSynesisView.setVisible(false);
        deckBrowserView.setVisible(true);
        deckBrowserView.toFront();
    }

    /**
     * Saves a generated flashcard collection as a JSON file
     * and loads it into the deck browser.
     */
    public void addGeneratedDeck(FlashcardCollection collection) {
        try {
            Path directory = Path.of(
                    System.getProperty("user.home"),
                    "ForgeSynesis",
                    "decks"
            );

            Files.createDirectories(directory);

            Path file = directory.resolve(
                    "deck-" + UUID.randomUUID() + ".json"
            );

            try (Writer writer = Files.newBufferedWriter(file)) {
                new GsonBuilder()
                        .setPrettyPrinting()
                        .create()
                        .toJson(collection, writer);
            }

            deckBrowserView.loadDeck(file);
            showDeck();

        } catch (IOException exception) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Could not save deck: " + exception.getMessage()
            ).showAndWait();
        }
    }
}
