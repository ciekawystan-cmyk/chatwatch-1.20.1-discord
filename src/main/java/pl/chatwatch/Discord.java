package pl.chatwatch;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Discord {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chatwatch-webhook.txt");
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static String url = "";
    private static String userId = "";

    /** Linia 1: adres webhooka, linia 2: Twoje ID uzytkownika (do pinga). */
    public static void load() {
        try {
            if (!Files.exists(FILE)) {
                Files.writeString(FILE, "");
                return;
            }
            List<String> lines = Files.readAllLines(FILE);
            if (lines.size() > 0) url = lines.get(0).trim();
            if (lines.size() > 1) userId = lines.get(1).trim();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void send(String message) {
        if (!url.startsWith("https://")) return;
        try {
            String content = userId.isEmpty() ? message : "<@" + userId + "> " + message;
            String body = new Gson().toJson(Map.of(
                    "content", content,
                    "allowed_mentions", Map.of("users", userId.isEmpty() ? List.of() : List.of(userId))));
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            // w tle, zeby gra sie nie zacinala
            HTTP.sendAsync(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
