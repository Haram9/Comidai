package Comida;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

public class locationAPI {
    
    private static final String ACCESS_KEY = "b3eb5d53594cd2430607089fb6cbb6d5"; // Replace with your own API key from ipstack

   
    public static String getLiveLocation(String ipAddress) {
        try {
            // Construct the URL for the ipstack API with the IP address
            String urlString = "http://api.ipstack.com/" + ipAddress + "?access_key=" + ACCESS_KEY;
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            
            // Read the response from the API
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            
            // Parse the JSON response
            JSONObject jsonResponse = new JSONObject(response.toString());
            double latitude = jsonResponse.getDouble("latitude");
            double longitude = jsonResponse.getDouble("longitude");
            
            // Return the formatted location
            return String.format("Lat: %.4f, Lon: %.4f", latitude, longitude);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error fetching location: " + e.getMessage();
        }
    }
    
    public static void main(String[] args) {
        // Example: Get the location for a specific IP address (replace with a valid IP)
        String ipAddress = "134.201.250.155"; // Example IP
        String location = getLiveLocation(ipAddress);
        System.out.println("Live Location: " + location);
    }
}

