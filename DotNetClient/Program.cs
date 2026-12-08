
using System;
using System.Globalization;
using System.Net.Http;
using System.Text.Json;

class CurrencyClient
{
    static async Task Main(string[] args)
    {
        Console.Write("Enter amount in INR: ");
        string? input = Console.ReadLine();

        // Validate user input
        if (!decimal.TryParse(input, out decimal inr) || inr <= 0)
        {
            Console.WriteLine(
                "Error: Please enter a valid amount greater than zero.");
            return;
        }

        try
        {
            // Create HTTP client
            using HttpClient client = new HttpClient();

            // Prepare API URL
            string url =
                "http://localhost:5009/api/currency/convert?inr=" +
                Uri.EscapeDataString(
                    inr.ToString(CultureInfo.InvariantCulture));

            Console.WriteLine("Sending request to currency service...");

            // Send GET request
            HttpResponseMessage response =
                await client.GetAsync(url);

            // Read response content
            string json = await response.Content.ReadAsStringAsync();

            Console.WriteLine(
                "HTTP Status Code: " + (int)response.StatusCode);

            if (response.IsSuccessStatusCode)
            {
                // Read JSON response
                using JsonDocument document = JsonDocument.Parse(json);

                JsonElement result = document.RootElement;

                decimal convertedAmount =
                    result.GetProperty("convertedAmount").GetDecimal();

                Console.WriteLine("\n--- Currency Conversion Result ---");
                Console.WriteLine("INR Amount: INR " + inr);
                Console.WriteLine("USD Amount: $"
                    + convertedAmount.ToString("F2"));
                Console.WriteLine("----------------------------------");

                Console.WriteLine("Response received successfully.");
            }
            else
            {
                Console.WriteLine("API Error: " + json);
            }
        }
        catch (HttpRequestException ex)
        {
            Console.WriteLine("Communication Error: " + ex.Message);
        }
        catch (JsonException ex)
        {
            Console.WriteLine("JSON Processing Error: " + ex.Message);
        }
        catch (Exception ex)
        {
            Console.WriteLine("Unexpected Error: " + ex.Message);
        }
    }
}
