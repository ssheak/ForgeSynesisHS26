package org.jabref.gui.forgesynesis.api;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.google.genai.types.Schema;

import org.jabref.gui.forgesynesis.SourceDocument;

public class ForgeSynesisApiClient {

    private static final String MODEL = "gemini-3.5-flash-lite";

    private final Client client;

    public ForgeSynesisApiClient() {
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

    public String sendRequest(String prompt) {
        return generateText(prompt);
    }

    public String generateText(String prompt) {
        validatePrompt(prompt);

        GenerateContentResponse response =
                client.models.generateContent(
                        MODEL,
                        prompt,
                        null
                );

        return extractResponse(response);
    }

    public String generateFlashcards(
            String prompt,
            List<SourceDocument> documents) {

        validatePrompt(prompt);

        if (documents == null || documents.isEmpty()) {
            throw new IllegalArgumentException(
                    "No source documents selected"
            );
        }

        List<Part> parts = new ArrayList<>();

        parts.add(Part.fromText(prompt));

        for (SourceDocument document : documents) {
            try {
                byte[] pdfData = Files.readAllBytes(
                        document.getFilePath()
                );

                parts.add(Part.fromBytes(
                        pdfData,
                        "application/pdf"
                ));

            } catch (IOException e) {
                throw new IllegalStateException(
                        "Could not read PDF: "
                                + document.getFileName(),
                        e
                );
            }
        }

        Schema flashcardSchema = Schema.builder()
                .type("OBJECT")
                .properties(Map.of(
                        "question", Schema.builder()
                                .type("STRING")
                                .build(),
                        "answer", Schema.builder()
                                .type("STRING")
                                .build()
                ))
                .required(List.of("question", "answer"))
                .build();

        Schema responseSchema = Schema.builder()
                .type("ARRAY")
                .items(flashcardSchema)
                .build();

        GenerateContentConfig config =
                GenerateContentConfig.builder()
                        .responseMimeType("application/json")
                        .responseSchema(responseSchema)
                        .build();

        Content content = Content.builder()
                .role("user")
                .parts(parts)
                .build();

        System.out.println("Sending PDF request to Gemini...");

        GenerateContentResponse response =
                client.models.generateContent(
                        MODEL,
                        content,
                        config
                );
        System.out.println("Gemini response received!");

        return extractResponse(response);
    }

    private void validatePrompt(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException(
                    "Prompt must not be empty"
            );
        }
    }

    private String extractResponse(
            GenerateContentResponse response) {

        String result = response.text();

        if (result == null || result.isBlank()) {
            throw new IllegalStateException(
                    "Gemini returned an empty response"
            );
        }

        return result;
    }
}
