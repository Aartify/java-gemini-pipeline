import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class DatasetGenerator {

    public static void main(String[] args) {
        // 1. Grab your secure API Key from Windows
        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("ERROR: GEMINI_API_KEY environment variable not found!");
            return;
        }

        System.out.println(" API Key successfully detected!");
        System.out.println("git initgit init Packaging clean sales metrics. Sending to Gemini...");

        // 2. Direct API Call to Google via Hotspot (Updated to current Flash model)
        try {
            String urlString = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
            URL url = new URL(urlString);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");

            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);
            conn.setDoOutput(true);

            // Clean data prompt layout
            String cleanPrompt = "You are an expert business analyst. Here are our overall calculated sales metrics: "
                    + "Conversion Rate: 20.21 percent, Win Rate: 18.55 percent, and Total Revenue: 30267277. "
                    + "Provide a concise 3-bullet executive summary analyzing how to improve the sales performance and pipeline.";

            // Standard JSON payload
            String jsonInputString = "{\"contents\":[{\"parts\":[{\"text\":\"" + cleanPrompt + "\"}]}]}";

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // 3. Read the response
            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }

                    String rawResponse = response.toString();
                    if (rawResponse.contains("\"text\": \"")) {
                        String cleanOutput = rawResponse.split("\"text\": \"")[1].split("\"")[0];
                        cleanOutput = cleanOutput.replace("\\n", "\n").replace("\\r", "");

                        System.out.println("\n================ EXECUTIVE REPORT ================");
                        System.out.println(cleanOutput);
                        System.out.println("==================================================");
                    } else {
                        System.out.println("\nProcessing response structure...");
                    }
                }
            } else {
                System.err.println("Server rejected layout with error code: " + responseCode);
            }

        } catch (Exception e) {
            System.err.println("Network error: " + e.getMessage());
        }
    }
}

