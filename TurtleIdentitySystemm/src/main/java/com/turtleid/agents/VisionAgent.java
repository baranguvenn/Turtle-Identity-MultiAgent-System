package com.turtleid.agents;

import com.turtleid.models.TurtleContext;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;

public class VisionAgent implements ITurtleAgent {

    @Override
    public void process(TurtleContext context) {
        if (!context.isPreProcessed()) {
            throw new IllegalStateException("Hata: Resim henüz işlenmemiş!");
        }

        System.out.println("VisionAgent: Resim Python Yapay Zeka modeline gönderiliyor...");

        try {

            File uploadFile = new File("test_kaplumbaga.jpg");

            if (!uploadFile.exists()) {
                System.out.println("HATA: Gönderilecek resim bulunamadı! Lütfen proje klasörüne 'test_kaplumbaga.jpg' adında bir resim koyun.");
                return;
            }


            String boundary = "---Boundary" + System.currentTimeMillis();
            URL url = new URL("http://localhost:5000/predict");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoOutput(true);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);


            try (OutputStream outputStream = connection.getOutputStream();
                 PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, "UTF-8"), true)) {

                writer.append("--" + boundary).append("\r\n");
                writer.append("Content-Disposition: form-data; name=\"image\"; filename=\"" + uploadFile.getName() + "\"").append("\r\n");
                writer.append("Content-Type: image/jpeg").append("\r\n\r\n");
                writer.flush();

                Files.copy(uploadFile.toPath(), outputStream);
                outputStream.flush();

                writer.append("\r\n").append("--" + boundary + "--").append("\r\n");
                writer.flush();
            }


            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();



                String jsonResponse = response.toString();
                System.out.println("VisionAgent: Python API'den Gelen Cevap -> " + jsonResponse);


                String turtleId = jsonResponse.split("\"turtle_id\":\"")[1].split("\"")[0];
                String confString = jsonResponse.split("\"confidence\":")[1].split(",")[0].replace("}", "").trim();

                context.setTurtleId(turtleId);
                context.setConfidenceScore(Double.parseDouble(confString));

            } else {
                System.out.println("VisionAgent HATA: Python API " + responseCode + " kodu döndürdü.");
            }

        } catch (Exception e) {
            System.out.println("VisionAgent BÜYÜK HATA: Python'a ulaşılamadı. Python sunucusunun çalıştığından emin misin?");
        }
    }
}