package pk.emtts.dispatchbag;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JOptionPane;

public class SupabaseImgUploader {
    // Replace with your Supabase project info
    private final String BUCKET = "articles";
    private final String SUPABASE_URL = "https://zuqfvgmngszispoqpvrk.supabase.co";
    private final String SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Inp1cWZ2Z21uZ3N6aXNwb3FwdnJrIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc1NTc5NzY5OSwiZXhwIjoyMDcxMzczNjk5fQ.eGXQTbHPCSH15lTW7GaKznygWXyPOVyvHQFb24RT88U";

    public String uploadFile(Path filePath, String fileNameInBucket) {
        try{
            byte[] fileBytes = Files.readAllBytes(filePath);

            String uploadUrl = SUPABASE_URL + "/storage/v1/object/" + BUCKET + "/" + fileNameInBucket;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(uploadUrl))
                    .header("apikey", SUPABASE_KEY)
                    .header("Authorization", "Bearer " + SUPABASE_KEY)
                    .header("Content-Type", "image/png")
                    .POST(HttpRequest.BodyPublishers.ofByteArray(fileBytes))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 201) {
                return BUCKET + "/" + fileNameInBucket;
            } else {
                JOptionPane.showMessageDialog(null, "Failed to upload images\n"+response.statusCode(), "", JOptionPane.ERROR_MESSAGE);
                return null;
            }

        }catch(IOException | InterruptedException e){
            JOptionPane.showMessageDialog(null, "Failed to upload images\n"+e.getMessage(), "", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}