package org.jabref.gui.forgesynesis.api;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.jabref.gui.forgesynesis.Flashcard;
import org.jabref.gui.forgesynesis.SourceDocument;
import org.jabref.gui.forgesynesis.generation.GenerationRequest;
import org.jabref.gui.forgesynesis.generation.GenerationSettings;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ForgeSynesisApiClientTest {

    @Test
    void testPdfFlashcardGeneration() {
        String apiKey = System.getenv("GOOGLE_API_KEY");
        String pdfFile = System.getenv("FORGESYNESIS_TEST_PDF");

        assumeTrue(apiKey != null && !apiKey.isBlank(),
                "GOOGLE_API_KEY is missing");

        assumeTrue(pdfFile != null && !pdfFile.isBlank(),
                "FORGESYNESIS_TEST_PDF is missing");

        Path pdfPath = Path.of(pdfFile);

        assertTrue(Files.isRegularFile(pdfPath),
                "Test PDF does not exist");

        GenerationSettings settings =
                new GenerationSettings("German", "Medium", 5, "");

        SourceDocument document = new SourceDocument(pdfPath);

        GenerationRequest request =
                new GenerationRequest(settings, List.of(document));

        ForgeSynesisService service = new ForgeSynesisService();

        List<Flashcard> flashcards =
                service.generateFlashcards(request);

        assertNotNull(flashcards);
        assertEquals(5, flashcards.size());

        System.out.println("\nGenerated flashcards:");

        for (int i = 0; i < flashcards.size(); i++) {
            Flashcard card = flashcards.get(i);

            assertNotNull(card.getQuestion());
            assertNotNull(card.getAnswer());
            assertFalse(card.getQuestion().isBlank());
            assertFalse(card.getAnswer().isBlank());

            System.out.println("\nFlashcard " + (i + 1));
            System.out.println("Question: " + card.getQuestion());
            System.out.println("Answer: " + card.getAnswer());
        }
    }
}