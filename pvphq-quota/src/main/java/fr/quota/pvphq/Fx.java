package fr.quota.pvphq;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import java.util.*;

/** Banner shown only AFTER a match + fireworks. Draws nothing the rest of the time. */
public final class Fx {
    private static final class P { float x, y, vx, vy, life, max; int rgb; boolean rocket; float targetY; }
    private static final List<P> ps = new ArrayList<>();
    private static final Random R = new Random();
    private static final int[] PAL = {0xFF4D4D, 0xFFD700, 0x55FF55, 0x55FFFF, 0xFF66FF, 0xFFFFFF, 0xFFA500};
    private static long last = System.nanoTime();
    private static String text, sub; private static int color; private static long bannerEnd;
    private static long celebrateEnd, nextLaunch;

    static void banner(String t, int rgb, String s) { text = t; color = rgb; sub = s; bannerEnd = System.currentTimeMillis() + 3500; }
    static void celebrate() { celebrateEnd = System.currentTimeMillis() + 7000; nextLaunch = 0; }

    static void render(GuiGraphics g) {
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - last) / 1e9f); last = nowN;
        long now = System.currentTimeMillis();
        Minecraft mc = Minecraft.getInstance();
        int w = g.guiWidth(), h = g.guiHeight();

        if (now < celebrateEnd && now >= nextLaunch) {
            nextLaunch = now + 250 + R.nextInt(350);
            P r = new P(); r.rocket = true; r.x = w * (0.15f + 0.7f * R.nextFloat()); r.y = h;
            r.vy = -h * 0.8f; r.targetY = h * (0.15f + 0.3f * R.nextFloat()); r.rgb = 0xFFE9A0; r.life = r.max = 3;
            ps.add(r);
            if (mc.player != null) mc.player.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.6f, 1f);
        }
        List<P> add = new ArrayList<>();
        for (Iterator<P> it = ps.iterator(); it.hasNext();) {
            P p = it.next();
            p.x += p.vx * dt; p.y += p.vy * dt; p.life -= dt;
            if (p.rocket) {
                if (p.y <= p.targetY) {
                    it.remove();
                    int c = PAL[R.nextInt(PAL.length)], c2 = PAL[R.nextInt(PAL.length)];
                    for (int i = 0; i < 48; i++) {
                        double a = Math.PI * 2 * i / 48, sp = 50 + R.nextFloat() * 40;
                        P q = new P(); q.x = p.x; q.y = p.y; q.vx = (float) (Math.cos(a) * sp); q.vy = (float) (Math.sin(a) * sp);
                        q.rgb = (i % 2 == 0) ? c : c2; q.life = q.max = 1.1f + R.nextFloat() * 0.5f; add.add(q);
                    }
                    if (mc.player != null) mc.player.playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 0.7f, 0.9f + R.nextFloat() * 0.3f);
                    continue;
                }
                P t = new P(); t.x = p.x; t.y = p.y; t.rgb = 0xFFB040; t.life = t.max = 0.3f; add.add(t);
            } else p.vy += 70 * dt;
            if (p.life <= 0) { it.remove(); continue; }
            int a = Math.max(0, Math.min(255, (int) (255 * p.life / p.max)));
            g.fill((int) p.x, (int) p.y, (int) p.x + 2, (int) p.y + 2, (a << 24) | p.rgb);
        }
        ps.addAll(add);

        if (text != null && now < bannerEnd) {
            float left = (bannerEnd - now) / 3500f;
            int a = (int) (255 * Math.min(1f, left * 4f));
            if (a > 8) {
                g.pose().pushMatrix();
                g.pose().translate(w / 2f, h / 4f);
                g.pose().scale(2f, 2f);
                g.drawCenteredString(mc.font, text, 0, 0, (a << 24) | color);
                g.pose().popMatrix();
                if (sub != null) g.drawCenteredString(mc.font, sub, w / 2, h / 4 + 22, (a << 24) | 0xCCCCCC);
            }
        }
    }
}
