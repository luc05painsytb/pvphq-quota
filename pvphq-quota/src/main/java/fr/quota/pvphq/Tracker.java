package fr.quota.pvphq;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import java.util.regex.Pattern;

/** Reads server system messages only. Sends nothing, automates nothing. */
public final class Tracker {
    private static QuotaConfig.Mode lastMode;
    private static long lastResult;

    static boolean active() {
        QuotaConfig c = QuotaConfig.INSTANCE;
        if (c.serverMatch == null || c.serverMatch.isBlank()) return true;
        ServerData sd = Minecraft.getInstance().getCurrentServer();
        return sd != null && sd.ip != null && sd.ip.toLowerCase().contains(c.serverMatch.toLowerCase());
    }

    static void onMessage(Component message) {
        QuotaConfig cfg = QuotaConfig.INSTANCE;
        if (!active()) return;
        String s = message.getString().replaceAll("§.", "");
        if (cfg.debugLog) System.out.println("[PVPHQQuota] " + s);
        String low = s.toLowerCase();
        for (QuotaConfig.Mode m : cfg.modes)
            for (String k : m.keywords) if (low.contains(k.toLowerCase())) lastMode = m;

        long now = System.currentTimeMillis();
        if (now - lastResult < 4000) return; // dedupe repeated end-of-match lines
        if (matches(cfg.winRegex, s)) { lastResult = now; result(true); }
        else if (matches(cfg.loseRegex, s)) { lastResult = now; result(false); }
    }

    private static boolean matches(java.util.List<String> regs, String s) {
        for (String r : regs) if (Pattern.compile(r, Pattern.CASE_INSENSITIVE).matcher(s).find()) return true;
        return false;
    }

    private static QuotaConfig.Mode resolveMode() {
        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.level != null) {
                Objective o = mc.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
                if (o != null) {
                    String t = o.getDisplayName().getString().toLowerCase();
                    for (QuotaConfig.Mode m : QuotaConfig.INSTANCE.modes)
                        for (String k : m.keywords) if (t.contains(k.toLowerCase())) return m;
                }
            }
        } catch (Throwable ignored) {}
        return lastMode;
    }

    static void result(boolean win) {
        QuotaConfig.Mode m = resolveMode();
        if (m == null) { Fx.banner(win ? "Game win" : "Game lose", win ? 0x55FF55 : 0xFF5555, "mode non détecté"); return; }
        boolean wasDone = m.done();
        if (win && !wasDone) m.wins++;
        QuotaConfig.save();
        String txt = (win ? "Game win " : "Game lose ") + m.wins + "/" + m.target;
        if (win && m.done() && !wasDone) {
            Fx.banner(txt, 0xFFD700, "Quota " + m.name + " terminé !");
        } else Fx.banner(txt, win ? 0x55FF55 : 0xFF5555, m.name);
        if (win && allDone() && !wasDone) Fx.celebrate();
    }

    static boolean allDone() {
        for (QuotaConfig.Mode m : QuotaConfig.INSTANCE.modes) if (!m.done()) return false;
        return !QuotaConfig.INSTANCE.modes.isEmpty();
    }
    static void resetProgress() {
        for (QuotaConfig.Mode m : QuotaConfig.INSTANCE.modes) m.wins = 0;
        QuotaConfig.save();
    }
}
