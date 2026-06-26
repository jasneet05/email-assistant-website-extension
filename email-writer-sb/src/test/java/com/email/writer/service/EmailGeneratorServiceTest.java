package com.email.writer.service;

import com.email.writer.model.EmailRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailGeneratorServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    private EmailGeneratorService emailGeneratorService;

    @BeforeEach
    void setUp() {
        emailGeneratorService = new EmailGeneratorService(webClient, new ObjectMapper());
        // Inject @Value fields since Spring context is not loaded in unit tests
        org.springframework.test.util.ReflectionTestUtils.setField(emailGeneratorService, "geminiApiUrl", "https://fake-gemini-url.com/");
        org.springframework.test.util.ReflectionTestUtils.setField(emailGeneratorService, "geminiApiKey", "fake-api-key");
    }

    /**
     * Helper to wire up the full WebClient mock chain.
     * doReturn() is used for header() and bodyValue() to avoid Spring 6
     * generic type mismatches that occur with when().thenReturn().
     */
    @SuppressWarnings("unchecked")
    private void mockWebClientChain(String responseBody) {
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        doReturn(requestBodySpec).when(requestBodySpec).header(anyString(), anyString());
        doReturn(requestBodySpec).when(requestBodySpec).bodyValue(any());
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(responseBody));
    }

    // ✅ TEST 1: Valid email with a tone returns generated reply
    @Test
    void generateEmailReply_WithValidEmailAndTone_ReturnsGeneratedReply() {
        // Arrange
        EmailRequest request = new EmailRequest();
        request.setEmailContent("Please send me the monthly report.");
        request.setTone("Professional");

        String fakeApiResponse = """
                {
                  "candidates": [{
                    "content": {
                      "parts": [{"text": "Dear Sir, I will send the report shortly."}]
                    }
                  }]
                }
                """;

        mockWebClientChain(fakeApiResponse);

        // Act
        String result = emailGeneratorService.generateEmailReply(request);

        // Assert
        assertEquals("Dear Sir, I will send the report shortly.", result);
    }

    // ✅ TEST 2: Empty tone is ignored — reply still generated
    @Test
    void generateEmailReply_WithEmptyTone_StillReturnsReply() {
        // Arrange
        EmailRequest request = new EmailRequest();
        request.setEmailContent("Can we reschedule our meeting?");
        request.setTone(""); // No tone selected

        String fakeApiResponse = """
                {
                  "candidates": [{
                    "content": {
                      "parts": [{"text": "Sure, I am happy to reschedule."}]
                    }
                  }]
                }
                """;

        mockWebClientChain(fakeApiResponse);

        // Act
        String result = emailGeneratorService.generateEmailReply(request);

        // Assert
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals("Sure, I am happy to reschedule.", result);
    }

    // ✅ TEST 3: Malformed / bad API response — returns friendly error message
    @Test
    void generateEmailReply_WhenApiReturnsBadJson_ReturnsErrorMessage() {
        // Arrange
        EmailRequest request = new EmailRequest();
        request.setEmailContent("Hello there.");
        request.setTone("Casual");

        String badApiResponse = "{ this is not valid json }";

        mockWebClientChain(badApiResponse);

        // Act
        String result = emailGeneratorService.generateEmailReply(request);

        // Assert
        assertNotNull(result);
        assertTrue(result.startsWith("Error processing request:"),
                "Expected error message but got: " + result);
    }
}
