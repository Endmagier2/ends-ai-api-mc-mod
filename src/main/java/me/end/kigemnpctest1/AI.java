package me.end.kigemnpctest1;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class AI {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public static CompletableFuture<String> ask(String npcRole, String playerMessage) {
        return askWithRetry(npcRole, playerMessage, 2);
    }

    private static CompletableFuture<String> askWithRetry(String npcRole, String playerMessage, int retriesLeft) {
        if (Config.apiKey == null || Config.apiKey.equals("HIER_API_KEY_EINTRAGEN") || Config.apiKey.isBlank()) {
            return CompletableFuture.completedFuture("§c[Fehler] Bitte trage zuerst deinen API-Key in der Config ein!");
        }

        String host = "generativelanguage" + "." + "googleapis" + "." + "com";
        String path = "/v1beta/models/" + Config.model + ":generateContent";
        String url = "https://" + host + path + "?key=" + Config.apiKey;

        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", npcRole + "\n\nSpieler sagt: " + playerMessage);

        JsonArray partsArray = new JsonArray();
        partsArray.add(textPart);

        JsonObject contentObj = new JsonObject();
        contentObj.add("parts", partsArray);

        JsonArray contentsArray = new JsonArray();
        contentsArray.add(contentObj);

        JsonObject requestBody = new JsonObject();
        requestBody.add("contents", contentsArray);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(15))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody.toString()))
                .build();

        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenCompose(response -> {
                    if (response.statusCode() == 503 && retriesLeft > 0) {
                        EndAIAPIServer.LOGGER.warn("Gemini überlastet (503), versuche erneut...");
                        return CompletableFuture.supplyAsync(() -> null, CompletableFuture.delayedExecutor(2, TimeUnit.SECONDS))
                                .thenCompose(v -> askWithRetry(npcRole, playerMessage, retriesLeft - 1));
                    }

                    if (response.statusCode() != 200) {
                        EndAIAPIServer.LOGGER.error("Gemini API Fehler ({}): {}", response.statusCode(), response.body());
                        return CompletableFuture.completedFuture("§c[KI-Fehler] Statuscode: " + response.statusCode());
                    }

                    return CompletableFuture.completedFuture(extractText(response.body()));
                })
                .exceptionally(ex -> {
                    EndAIAPIServer.LOGGER.error("Verbindungsfehler oder Timeout zur KI", ex);
                    return "§c[KI-Fehler] Zeitüberschreitung (Server antwortet nicht).";
                });
    }

    private static String extractText(String jsonResponse) {
        try {
            JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();
            return jsonObject.getAsJsonArray("candidates")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString().trim();
        } catch (Exception e) {
            EndAIAPIServer.LOGGER.error("Fehler beim Lesen der KI-Antwort: {}", jsonResponse, e);
            return "§c[KI-Fehler] Konnte Antwort nicht lesen.";
        }
    }
}
