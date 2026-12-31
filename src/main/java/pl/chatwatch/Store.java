package pl.chatwatch;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Store {
    public static class Data {
        public List<String> watched = new ArrayList<>();
        public List<String> history = new ArrayList<>();
    }

    public static Data data = new Data();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chatwatch.json");

    /** Liczby (ceny, ilosci, godziny) zamieniane na #, zeby inna cena tez pasowala. */
    public static String normalize(String s) {
        return s.replaceAll("§.", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\d+([ .,:]\\d+)*(\\s?(k|m|mln|tys)\\b)?", "#")
                .replaceAll("\\s+", " ")
                .trim();
    }

    public static boolean add(String message) {
        String pattern = normalize(message);
        if (pattern.isEmpty() || data.watched.contains(pattern)) return false;
        data.watched.add(pattern);
        save();
        return true;
    }

    public static void onMessage(String message) {
        String text = normalize(message);
        if (data.watched.stream().noneMatch(text::contains)) return;
        if (!failed(message)) {
            Discord.send(message.replaceAll("§.", ""));
            return;
        }
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM HH:mm"));
        data.history.add(0, "[" + time + "] " + message.replaceAll("§.", ""));
        while (data.history.size() > 500) data.history.remove(data.history.size() - 1);
        save();
    }

    private static boolean failed(String message) {
        String t = message.replaceAll("§.", "").toLowerCase(Locale.ROOT).replace('ł', 'l');
        return t.contains("nie udalo") || t.contains("nie kupi");
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = new Gson().fromJson(Files.readString(FILE), Data.class);
                if (d != null) data = d;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(data));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
