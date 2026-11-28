package org.jabref.gui.forgesynesis.api;

import com.google.genai.Client;
import com.google.genai.gaos.models.interactions.CreateModelInteraction;
import com.google.genai.gaos.models.interactions.Interaction;
import com.google.genai.gaos.models.interactions.InteractionsInput;
import com.google.genai.gaos.models.interactions.Model;
import com.google.genai.gaos.models.operations.CreateInteractionRequestBody;
import com.google.genai.types.GenerateContentResponse;

public class ForgeSynesisApiClient {

    private static final String MODEL = "gemini-3.8-flash";
    private final Client client;

    public ForgeSynesisApiClient(){

        this.client = new Client();

    }

    /**
     * Sends a prompt to the Gemini API and retrieves the generated response.
     * Logs the request and the received response for debugging purposes.
     *
     * @param prompt the text prompt to send to Gemini
     * @return the generated text response
     */
    public String sendRequest(String prompt){

        System.out.println("Sending request to Gemini...");

        String response = generateText(prompt);

        System.out.println("Gemini response:");
        System.out.println(response);

        return response;
    }

    /**
     * Generates text using the configured Gemini model.
     * Creates an interaction with the Gemini API and extracts the generated text.
     *
     * @param prompt the text prompt to provide to Gemini
     * @return the generated text response
     */
    public String generateText(String prompt) {

        CreateModelInteraction params =
                CreateModelInteraction.builder()
                        .model(Model.of(MODEL))
                        //Test prompt. Replace with the parameter later.
                        .input(InteractionsInput.of("Explain how AI works in a few words"))
                        .build();

        Interaction interaction =
                client.interactions.create(CreateInteractionRequestBody.of(params)).interaction().get();

        System.out.println(interaction.outputText().orElse(""));

        return null;
    }

}
