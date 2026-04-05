package Util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AIService {

    // Hugging Face API endpoint
    private static final String API_URL = "https://router.huggingface.co/v1/chat/completions";

    // Your Hugging Face API token
    private static final String API_TOKEN = "your_API_key";

    // ================================
    // Text-only chat
    // ================================
    public static String chat(String userMessage) throws Exception {

        String requestBody = """
        {
          "model": "Qwen/Qwen3.5-27B:novita",
          "messages": [
            {
              "role": "user",
              "content": ["You are TSL AI Assistant."
                {
                  "type": "text",
                  "text": "%s"
                }
              ]
            }
          ],
          "max_tokens": 300,
          "temperature": 0.6,
          "stream": false
        }
        """.formatted(userMessage.replace("\"", "\\\""));

        return sendRequest(requestBody);
    }

    // ================================
    // Chat with image
    // ================================
    public static String chatWithImage(String userMessage, String imageUrl) throws Exception {

        String requestBody = """
        {
          "model": "Qwen/Qwen3.5-27B:novita",
          "messages": [
            {
              "role": "user",
              "content": [
                {
                  "type": "text",
                  "text": "%s"
                },
                {
                  "type": "image_url",
                  "image_url": {
                    "url": "%s"
                  }
                }
              ]
            }
          ],
          "max_tokens": 300,
          "temperature": 0.6,
          "stream": false
        }
        """.formatted(
                userMessage.replace("\"", "\\\""),
                imageUrl.replace("\"", "\\\"")
        );

        return sendRequest(requestBody);
    }

    // ================================
    // Helper method to send HTTP request
    // ================================
    private static String sendRequest(String requestBody) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Authorization", "Bearer " + API_TOKEN)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        String json = response.body();

        // Extract AI response from JSON (simple string parsing)
        int choiceIndex = json.indexOf("\"choices\"");
        int contentIndex = json.indexOf("\"content\"", choiceIndex);
        int startQuote = json.indexOf("\"", contentIndex + 10);
        int endQuote = json.indexOf("\"", startQuote + 1);

        if (startQuote != -1 && endQuote != -1) {
            return json.substring(startQuote + 1, endQuote)
                    .replace("\\n", "\n")
                    .replace("\\\"", "\"")
                    .trim();
        }

        return "Sorry, couldn't read AI response.";
    }

    // ================================
    // Test main method
    // ================================
    public static void main(String[] args) {
        try {
            String responseText = chat("Hello AI! How are you?");
            System.out.println("Text-only Response: " + responseText);

            String responseImage = chatWithImage(
                    "Describe this image in one sentence.",
                    "https://cdn.britannica.com/61/93061-050-99147DCE/Statue-of-Liberty-Island-New-York-Bay.jpg"
            );
            System.out.println("Image Response: " + responseImage);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}