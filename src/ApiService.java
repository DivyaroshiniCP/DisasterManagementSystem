import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import org.json.JSONArray;
import org.json.JSONObject;

public class ApiService {

    public static void fetchEarthquakeData() {

        try {
            URL url = new URL(
                "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson"
            );

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(conn.getInputStream()));

            String line;
            StringBuilder response = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();

            // Convert response to JSON
            JSONObject jsonObject = new JSONObject(response.toString());
            JSONArray features = jsonObject.getJSONArray("features");

            for (int i = 0; i < features.length(); i++) {

                JSONObject quake = features.getJSONObject(i);
                JSONObject properties = quake.getJSONObject("properties");

                String type = "Earthquake";
                String location = properties.getString("place");
                double magnitude = properties.getDouble("mag");

                String severity;

                if (magnitude >= 6)
                    severity = "High";
                else if (magnitude >= 4)
                    severity = "Moderate";
                else
                    severity = "Low";

                String description = "Magnitude: " + magnitude;

                AlertDAO.insertAlert(type, severity, location, description);
            }

            System.out.println("Earthquake data stored successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}