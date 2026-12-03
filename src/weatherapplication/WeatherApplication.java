/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package weatherapplication;

import java.net.URI;
import java.net.URL; //turns a text web address into a valid web identifier
import java.net.URLEncoder; //allows user input to get correctly encoded into the url (new york becomes new+york)
import java.net.http.HttpClient; //tool used by java to send requests over the internet
import java.net.http.HttpRequest; //represents the specific request we are preparing to send
import java.net.http.HttpResponse; //holds the reply (data and status code) sent back by the server
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.json.JSONObject; //importing the jsonobject tool from external org.json lib
import java.util.Scanner;
/**
 *
 * @author yolan
 */
public class WeatherApplication {

    
    /**
     * @param args the command line arguments
     */
    //"throws Exception" tells Java to pass network errors upward instead of crashing silently
    public static void main(String[] args) throws Exception {
     
        Scanner sc = new Scanner(System.in); //scanner reads user input
        
        System.out.print("Welcome to the weather app" + "\n" +  "Enter the city: ");
        String city = sc.nextLine(); //displays user input
        
        System.out.print("Enter date(yyyy-MM-dd): ");
        String dateInput = sc.nextLine();
        LocalDate selectedDate = LocalDate.parse(dateInput);
        
        String apiKey = "821dfdc7735d6c0425c283879ea3f9fe";
        String url = "https://api.openweathermap.org/data/2.5/forecast?q=" + URLEncoder.encode(city, StandardCharsets.UTF_8) + ",ZA&units=metric&appid=" + apiKey;  //combines base website address, city, metric untits, and API key into one link
        
        HttpClient client = HttpClient.newHttpClient(); //creates a new browser-like HTTP Client capable of making web calls
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build(); //Starts building the web requests, attaching formatted URL to the request and finalizes and creates the request object
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());  //Sends the request over the internet, waits for the reply and tells Java to read the reply body as a plain string
        System.out.println(response.body());
        
        JSONObject json = new JSONObject(response.body()); //Converts the raw String reply from the server into a searchable file
        double temp = json.getJSONObject("main").getDouble("temp");
        String description = json.getJSONArray("weather").getJSONObject(0).getString("description");  //finds the "weather" list (array), grabs the first item in that list (index 0)
        
        System.out.println("Temperature: " + temp + "°C"); //Prints the extracted temp to the console with a C at the end
        System.out.println("Condition: " + description);
    }
}
