package org.jabref.gui.forgesynesis.mainwindow;

import com.airhacks.afterburner.views.ViewLoader;
import javafx.application.Platform;
import com.google.common.eventbus.Subscribe;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import org.jabref.gui.LibraryTab;
import org.jabref.gui.LibraryTabContainer;
import org.jabref.gui.StateManager;
import org.jabref.gui.forgesynesis.ForgeSynesisMainContainer;
import org.jabref.gui.forgesynesis.SourceDocument;
import org.jabref.gui.forgesynesis.api.ForgeSynesisService;
import org.jabref.model.database.event.EntriesAddedEvent;
import org.jabref.model.database.event.EntriesRemovedEvent;
import org.jabref.model.entry.event.EntryChangedEvent;
import javafx.concurrent.Task;
import org.jabref.gui.forgesynesis.FlashcardCollection;

import java.util.List;

public class ForgeSynesisView extends AnchorPane {

    @FXML
    private VBox settingsBox;

    @FXML
    private ToggleGroup languageGroup;

    @FXML
    private ToggleGroup quantityGroup;

    @FXML
    private ToggleGroup difficultyGroup;

    @FXML
    private Button forgeButton;
    @FXML
    private Button deckButton;
    @FXML
    private TextArea promptArea;
    @FXML
    private ScrollPane previewPane;

    @FXML
    private VBox previewBox;

    private final ForgeSynesisViewModel viewModel;
    private final ForgeSynesisMainContainer mainContainer;
    private final StateManager stateManager;
    private final LibraryTabContainer tabContainer;



    public ForgeSynesisView(LibraryTabContainer tabContainer, StateManager stateManager, ForgeSynesisService forgeSynesisService, ForgeSynesisMainContainer mainContainer) {
        this.stateManager = stateManager;
        this.viewModel = new ForgeSynesisViewModel(tabContainer, stateManager, forgeSynesisService, this);
        this.mainContainer = mainContainer;
        this.tabContainer = tabContainer;

        ViewLoader.view(this).root(this).load();

        registerDatabaseListener();

    }

    @FXML
    public void initialize() {
        promptArea.textProperty()
                .bindBidirectional(viewModel.getPromptProperty());

        enforceSelection(languageGroup);
        enforceSelection(quantityGroup);
        enforceSelection(difficultyGroup);

        languageGroup.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) -> {
                    if (newToggle instanceof ToggleButton button) {
                        viewModel.getLanguageProperty()
                                .set(button.getText());
                    }
                }
        );

        quantityGroup.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) -> {
                    if (newToggle instanceof ToggleButton button) {
                        viewModel.getQuantityProperty()
                                .set(Integer.parseInt(button.getText()));
                    }
                }
        );

        difficultyGroup.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) -> {
                    if (newToggle instanceof ToggleButton button) {
                        viewModel.getDifficultyProperty()
                                .set(button.getText());
                    }
                }
        );

        initializeSettings();
    }

    private void initializeSettings() {
        viewModel.getLanguageProperty().set(
                ((ToggleButton) languageGroup.getSelectedToggle()).getText()
        );

        viewModel.getQuantityProperty().set(
                Integer.parseInt(
                        ((ToggleButton) quantityGroup.getSelectedToggle()).getText()
                )
        );

        viewModel.getDifficultyProperty().set(
                ((ToggleButton) difficultyGroup.getSelectedToggle()).getText()
        );
    }


    private void enforceSelection(ToggleGroup group) {
        group.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) -> {
                    if (newToggle == null && oldToggle != null) {
                        group.selectToggle(oldToggle);
                    }
                }
        );
    }

    /**
     * Refreshes the linked-file preview by retrieving the latest files
     * from the currently active library.
     */
    public void refreshLinkedFiles() {

        //System.out.println("Refreshing linked files...");

        var selectedEntries = stateManager.getSelectedEntries();

        //System.out.println("StateManager: " + stateManager);
        //System.out.println("Selected entries: " + selectedEntries.size());

        selectedEntries.forEach(entry -> {
            //System.out.println("Entry: " + entry.getCitationKey());
            //System.out.println("Files: " + entry.getFiles().size());
        });

        loadLinkedFiles();
    }

    /**
     * Registers this view as a listener to the currently active library's
     * database so that changes to its entries can trigger a preview refresh.
     */
    private void registerDatabaseListener() {
        LibraryTab currentTab = tabContainer.getCurrentLibraryTab();

        if (currentTab == null) {
            return;
        }

        currentTab.getBibDatabaseContext()
                .getDatabase()
                .registerListener(this);
    }

    /**
     * Handles events indicating that new entries have been added, changed or deleted in the database.
     * Triggers a refresh of the linked-file preview.
     *
     * @param event the event containing information about the added entries
     */
    @Subscribe
    public void handleEntryAdded(EntriesAddedEvent event) {
        refreshPreview();
    }

    @Subscribe
    public void handleEntryChanged(EntryChangedEvent event) {
        refreshPreview();
    }

    @Subscribe
    public void handleEntryChanged(EntriesRemovedEvent event) {
        refreshPreview();
    }

    /**
     * Schedules a preview refresh on the JavaFX Application Thread.
     * This ensures that UI components are updated safely after database events.
     */
    private void refreshPreview() {
        Platform.runLater(this::refreshLinkedFiles);
    }

    /**
     * Retrieves the latest linked files through the view model and
     * passes the resulting source documents to the preview component.
     */
    public void loadLinkedFiles() {
        //System.out.println("loadLinkedFiles() called");

        viewModel.updateLinkedFiles();

        List<SourceDocument> documents = viewModel.getSourceDocuments();

        //System.out.println("Documents found: " + documents.size());

        displayPdfFiles(documents);
    }

    /**
    * Updates the preview area by creating a checkbox for every existing entry in the database.
     *
     * @param files the source documents to display
     */
    public void displayPdfFiles(List<SourceDocument> files) {
        //System.out.println("displayPdfFiles() called");

        previewBox.getChildren().clear();

        for (SourceDocument file : files) {
            //System.out.println("Adding checkbox for: " + file.getFileName());

            CheckBox checkBox = new CheckBox(file.getFileName());
            checkBox.setUserData(file);

            previewBox.getChildren().add(checkBox);
        }

        //System.out.println("Preview children: " + previewBox.getChildren().size());
    }

    /**
     * Opens the deck preview within the Forge Synesis main container.
     */
    @FXML
    public void openDeckPreview(){
        //System.out.println("Open Deckpreview");
        mainContainer.showDeck();
    }

    /**
     * Initiates the flashcard generation process using the configured settings.
     */
    @FXML
    private void forgeLearningCards() {

        List<SourceDocument> selectedDocuments =
                previewBox.getChildren().stream()
                        .filter(node -> node instanceof CheckBox)
                        .map(node -> (CheckBox) node)
                        .filter(CheckBox::isSelected)
                        .map(checkBox ->
                                (SourceDocument) checkBox.getUserData())
                        .toList();

        if (selectedDocuments.isEmpty()) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Please select at least one PDF."
            ).showAndWait();
            return;
        }

        forgeButton.setDisable(true);
        promptArea.setDisable(true);

        String originalText = forgeButton.getText();
        forgeButton.setText("Generating...");

        Task<FlashcardCollection> task = new Task<>() {
            @Override
            protected FlashcardCollection call() {
                return viewModel.forgeFlashcards(selectedDocuments);
            }
        };

        Runnable resetControls = () -> {
            forgeButton.setDisable(false);
            promptArea.setDisable(false);
            forgeButton.setText(originalText);
        };

        task.setOnSucceeded(event -> {
            resetControls.run();
            mainContainer.addGeneratedDeck(task.getValue());
        });

        task.setOnFailed(event -> {
            resetControls.run();

            new Alert(
                    Alert.AlertType.ERROR,
                    "Flashcard generation failed: "
                            + task.getException().getMessage()
            ).showAndWait();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Toggles the generated language between german and english.
     */
    @FXML
    private void changeLanguage(){
        viewModel.changeLanguage();
    }

    /**
     * Toggles the flashcard quantity.
     */
    @FXML
    private void changeQuantity(){
        viewModel.changeQuantity();
    }

    /**
     * Toggles the difficulty between easy and hard.
     *
     * (Medium has to be added)
     */
    @FXML
    private void changeDifficulty(){
        viewModel.changeDifficulty();
    }

}
