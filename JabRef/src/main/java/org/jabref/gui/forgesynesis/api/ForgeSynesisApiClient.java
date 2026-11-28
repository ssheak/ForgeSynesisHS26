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

        String apiKey = System.getenv("GOOGLE_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "Missing GOOGLE_API_KEY environment variable"
            );
        }

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();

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

        System.out.println("1. Starting Gemini request: " + java.time.Instant.now());

        //with modeld.generateContent() the api works, but takes more than 5 minutes at best to respond.
        GenerateContentResponse response =
                client.models.generateContent(
                        MODEL,
                        prompt,
                        null
                );

        System.out.println("2. Gemini responded: " + java.time.Instant.now());

        String result = response.text();

        if (result == null || result.isBlank()) {
            throw new IllegalStateException(
                    "Gemini returned an empty response"
            );
        }

        System.out.println("3. Response successfully extracted");

        return result;
    }

}
