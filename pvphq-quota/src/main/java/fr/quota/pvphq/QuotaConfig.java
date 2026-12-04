package fr.quota.pvphq;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

/** Config + progress, stored in config/pvphq-quota.json. Edit it freely. */
public final class QuotaConfig {
    public static class Mode {
        public String name; public int target; public int wins; public List<String> keywords;
        public Mode(String n, int t, String... k) { name = n; target = t; keywords = new ArrayList<>(Arrays.asList(k)); }
        public boolean done() { return wins >= target; }
    }
    /** Only active on servers whose address contains this text. Empty = everywhere (for testing). */
    public String serverMatch = "pvphq";
    /** Regexes tested (case-insensitive, find) against server system messages. ADAPT to the real PVPHQ messages. */
    public List<String> winRegex = new ArrayList<>(List.of("you won", "you win", "victory", "\\bwinner\\b"));
    public List<String> loseRegex = new ArrayList<>(List.of("you lost", "you lose", "defeat"));
    public boolean showCat = true;
    /** Logs every system message into logs/latest.log as "[PVPHQQuota] ..." to help you find the right regexes. */
    public boolean debugLog = false;
    public List<Mode> modes = new ArrayList<>(List.of(
        new Mode("Sword", 10, "sword"),
        new Mode("Spearmace", 10, "spearmace", "spear mace", "spear"),
        new Mode("Maps", 10, "maps")));

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("pvphq-quota.json"); }
    public static QuotaConfig INSTANCE = new QuotaConfig();

    public static void load() {
        try {
            if (Files.exists(path())) INSTANCE = GSON.fromJson(Files.readString(path()), QuotaConfig.class);
        } catch (Exception e) { e.printStackTrace(); }
        if (INSTANCE == null) INSTANCE = new QuotaConfig();
        save();
    }
    public static void save() {
        try { Files.writeString(path(), GSON.toJson(INSTANCE)); } catch (Exception e) { e.printStackTrace(); }
    }
}
