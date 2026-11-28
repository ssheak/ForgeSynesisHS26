package org.jabref.gui.forgesynesis.generation;

import org.jabref.gui.forgesynesis.SourceDocument;

import java.util.List;

public class GenerationRequest {

    private final GenerationSettings generationSettings;
    private final List<SourceDocument> selectedFiles;

    public GenerationRequest(
            GenerationSettings generationSettings,
            List<SourceDocument> selectedFiles) {

        this.generationSettings = generationSettings;
        this.selectedFiles = List.copyOf(selectedFiles);
    }

    public GenerationSettings getGenerationSettings() {
        return generationSettings;
    }

    public List<SourceDocument> getSelectedFiles() {
        return selectedFiles;
    }
}
