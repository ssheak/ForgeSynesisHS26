package org.jabref.gui.forgesynesis.api;

import org.jabref.gui.forgesynesis.Flashcard;
import org.jabref.gui.forgesynesis.SourceDocument;
import org.jabref.gui.forgesynesis.generation.GenerationRequest;
import org.jabref.gui.forgesynesis.generation.GenerationResponse;
import org.jabref.gui.forgesynesis.generation.GenerationSettings;

import java.util.List;

public class ForgeSynesisService {

    private final ForgeSynesisApiClient apiClient;

    public ForgeSynesisService(){
        this.apiClient = new ForgeSynesisApiClient();
    }

    /**
     * Main generation method. Validates first, then prepares the prompt and returns the response as prepared flashcards.
     * @param request
     * @return
     */
    public List<Flashcard> generateFlashcards(GenerationRequest request){
        validateRequest(request);

        //String prompt = preparePrompt(request);
        String prompt = """
        Hello Gemini!

        I am testing the API connection for a Java application
        called Forge Synesis.

        Please respond with:
        1. A confirmation that you received this message.
        2. A short introduction of yourself.
        3. The current capabilities you can help with.

        Keep your response short.
        """;

        String response = apiClient.sendRequest(prompt);

        System.out.println("Test successful");

        return List.of();
    }

    /**
     * Checks, if generation request is valid.
     * @param request
     */
    public void validateRequest(GenerationRequest request){
        if (request == null) {
            throw new IllegalArgumentException("Generation request cannot be null");
        }

        if (request.getGenerationSettings() == null) {
            throw new IllegalArgumentException("Generation settings are missing");
        }

        if (request.getSelectedFiles() == null ||
                request.getSelectedFiles().isEmpty()) {
            throw new IllegalArgumentException("No source documents selected");
        }
    }

    /**
     * Prepares generation request into a single prompt String.
     * @param request
     * @return
     */
    public String preparePrompt(GenerationRequest request){

        GenerationSettings settings = request.getGenerationSettings();

        StringBuilder prompt = new StringBuilder();

        prompt.append("Generate ")
                .append(settings.getQuantity())
                .append(" flashcards.\n");

        prompt.append("Language: ")
                .append(settings.getLanguage())
                .append("\n");

        prompt.append("Quantity: " )
                .append(settings.getQuantity())
                .append("\n");

        prompt.append("Difficulty: ")
                .append(settings.getDifficulty())
                .append("\n");

        prompt.append("Additional instructions: ")
                .append(settings.getAdditionalPrompt())
                .append("\n");

        //Extracted Source documents here

        return prompt.toString();
    }

    /**
     * Prepares generation response into flashcards
     * @param response
     * @return
     */
    public List<Flashcard> processResponse(GenerationResponse response){
        return null;
    }




}
