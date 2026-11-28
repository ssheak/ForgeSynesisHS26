
package org.jabref.gui.forgesynesis.generation;

public class GenerationResponse {

    private final String jsonResponse;

    public GenerationResponse(String jsonResponse) {
        if (jsonResponse == null || jsonResponse.isBlank()) {
            throw new IllegalArgumentException(
                    "Generation response must not be empty"
            );
        }

        this.jsonResponse = jsonResponse;
    }

    public String getJsonResponse() {
        return jsonResponse;
    }
}
