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
import java.time.format.DateTimeFormatter; //Brings in the tool needed to define a custom date format
import java.time.format.DateTimeParseException; //Brings in the error type so Java recognizes date-parsing mistakes
import java.util.Locale;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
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
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");// defining the format that must be used for the dates
        LocalDate selectedDate = null; //empty variable so it can be checked in the loop
        
        while (selectedDate == null){ //while selectedDate is empty or the answer entered isnt accepted
        
            System.out.print("Enter date(yyyy-MM-dd): ");
            String date = sc.nextLine(); //what value is entered will be stored in date
            
            try{
            
                selectedDate = LocalDate.parse(date, formatter);  //converts users plain text into real localdate
            } catch (DateTimeParseException e) { //if theres anything unacceptable about the way that the date has been entered then instead of crashing the program will 'catch'
            
                System.out.println("Invalid format or impossible date. Please try again.");  //the program will loop until the correct format has been entered
            }
        }
        
        System.out.println("You selected: " + selectedDate);
        sc.close(); //shuts down scanner connection to keyboard

        String apiKey = getApiKey();
        System.out.println("Key loaded! Length: " + apiKey.length());
        
        String url = "https://api.openweathermap.org/data/2.5/forecast?q=" + URLEncoder.encode(city, StandardCharsets.UTF_8) + "&units=metric&appid=" + apiKey;  //combines base website address, city, metric untits, and API key into one link
        
        HttpClient client = HttpClient.newHttpClient(); //creates a new browser-like HTTP Client capable of making web calls
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build(); //Starts building the web requests, attaching formatted URL to the request and finalizes and creates the request object
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());  //Sends the request over the internet, waits for the reply and tells Java to read the reply body as a plain string
        
        JSONObject json = new JSONObject(response.body()); //Converts the raw String reply from the server into a searchable file
        
        if (!json.has("list")){  //checking if the city was found before reading weather data
        
            System.out.println("Error: " + json.optString("message", "Could not fetch weather"));
            return;
        }
        
        org.json.JSONArray forecastList = json.getJSONArray("list");//fetching the list of temps for the selected city(3-hour forecast blocks (each containing the date/time, temperature, weather description, humidity, etc.),)
        String targetDate = selectedDate.toString(); //Converts localDate to a plain string text so it can compared to the text in the json
        boolean found = false; //assume false until it has been found
        
        for (int i = 0; i < forecastList.length(); i++){ //going through the entire forecast list to find target date
        
            JSONObject item = forecastList.getJSONObject(i);
            String dtTxt = item.getString("dt_txt"); //extracting the date and time text so it can compared
            
            if(dtTxt.startsWith(targetDate)){ //matching the date
            
                double temp = item.getJSONObject("main").getDouble("temp");
                String description = item.getJSONArray("weather").getJSONObject(0).getString("description");
                
                System.out.print("Date/Time " + dtTxt
                        + "\n" + "Temperature: " + temp + "°C"
                        + "\n" + "Condition: " + description + "\n");
                found = true;
                //break; will only show the first forecast found, else if removed it will display the forecast after every 3 hours
            }
        }
        
        if (!found){
        
            System.out.println("No forecast available for " + targetDate + " must be within the next 5 days.");
        }
        
      
    }

    public static String getApiKey() {
        
        String envKey = System.getenv("API_KEY");
        if (envKey != null && !envKey.isEmpty()) {
            return envKey.trim();
        }

        //read directly from your local .env file
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(".env")) {
            props.load(fis);
            String fileKey = props.getProperty("API_KEY");
            if (fileKey != null && !fileKey.isEmpty()) {
                return fileKey.trim();
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not find .env file in project root.", e);
        }

        throw new RuntimeException("API_KEY was not found in .env or environment variables.");
    }
}
