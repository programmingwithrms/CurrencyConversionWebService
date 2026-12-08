
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.math.BigDecimal;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CurrencyClient {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        try {
            System.out.print("Enter amount in INR: ");
            BigDecimal inr = scanner.nextBigDecimal();

            if (inr.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Error: Amount must be greater than zero.");
                return;
            }

            // Create HTTP client
            HttpClient client = HttpClient.newHttpClient();

            // Prepare the API URL
            String url = "http://localhost:5009/api/currency/convert?inr="
                    + inr.toPlainString();

            System.out.println("Sending request to currency service...");

            // Create HTTP GET request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            // Send request and receive response
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            System.out.println("HTTP Status Code: " + response.statusCode());

            if (response.statusCode() == 200) {

                String json = response.body();

                // Extract converted amount from JSON response
                Pattern pattern = Pattern.compile(
                        "\"convertedAmount\"\\s*:\\s*([0-9.]+)");

                Matcher matcher = pattern.matcher(json);

                if (matcher.find()) {
                    String usd = matcher.group(1);

                    System.out.println("\n--- Currency Conversion Result ---");
                    System.out.println("INR Amount: Rs." + inr);
                    System.out.println("USD Amount: $" + usd);
                    System.out.println("----------------------------------");
                } else {
                    System.out.println("Could not read the API response.");
                }

                System.out.println("Response received successfully.");

            } else {
                System.out.println("API Error: " + response.body());
            }

        } catch (java.util.InputMismatchException e) {
            System.out.println("Error: Please enter a valid numeric amount.");

        } catch (Exception e) {
            System.out.println("Communication Error: " + e.getMessage());

        } finally {
            scanner.close();
        }
    }
}
