package fr.quota.pvphq;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;
import java.util.*;

/** Little pixel-art black cat that wanders along the bottom of every menu.
 *  Hover = it jumps. Right-click it = meow + hearts (right-click so it never presses real buttons). */
public final class Chat {
    private static final String[] SPR = {
        "K......K", "KK....KK", "KKKKKKKK", "KYKKKKYK", "KKKPPKKK",
        ".KKKKKK.", "KKKKKKKK", "KKKKKKKK", "KK....KK" };
    private static int col(char c) {
        return switch (c) { case 'K' -> 0xFF141414; case 'Y' -> 0xFFFFE04D; case 'P' -> 0xFFFF8FA3; default -> 0; };
    }
    private static float x = 60, dir = 1, jump;
    private static boolean prevRight;
    private static long last = System.nanoTime();
    private static final List<float[]> hearts = new ArrayList<>(); // x,y,vy,life

    private static void px(GuiGraphics g, int x, int y, int s, int color) { g.fill(x, y, x + s, y + s, color); }

    static void render(Screen s, GuiGraphics g, int mx, int my, float td) {
        if (!QuotaConfig.INSTANCE.showCat) return;
        long n = System.nanoTime(); float dt = Math.min(0.1f, (n - last) / 1e9f); last = n;
        final int p = 3, wpx = 8 * p, hpx = 9 * p;
        x += dir * 16 * dt;
        if (x < 4) { x = 4; dir = 1; }
        if (x > s.width - wpx - 14) { x = s.width - wpx - 14; dir = -1; }
        float baseY = s.height - hpx - 3;
        boolean hover = mx >= x && mx <= x + wpx + 8 && my >= baseY - 14 && my <= baseY + hpx;
        if (hover && jump <= 0) jump = 0.01f;
        if (jump > 0) { jump += dt * 1.4f; if (jump > 1) jump = 0; }
        float jy = jump > 0 ? (float) Math.sin(jump * Math.PI) * 16 : 0;
        int ox = (int) x, oy = (int) (baseY - jy);

        // light outline so a black cat stays visible on dark menus
        for (int[] d : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}})
            for (int r = 0; r < SPR.length; r++) for (int c = 0; c < 8; c++)
                if (col(SPR[r].charAt(c)) != 0) px(g, ox + c * p + d[0], oy + r * p + d[1], p, 0xFF6A6A7A);
        for (int r = 0; r < SPR.length; r++) for (int c = 0; c < 8; c++) {
            int color = col(SPR[r].charAt(c));
            if (color != 0) px(g, ox + c * p, oy + r * p, p, color);
        }
        // wagging tail
        boolean up = Math.sin(n / 3e8) > 0;
        for (int i = 0; i < 4; i++) {
            int tx = ox + wpx + (i < 2 ? 0 : 3), ty = oy + (6 + (up ? -i : 0)) * p + (up ? 0 : (i == 3 ? 3 : 0));
            px(g, tx - 1, ty - 1, p + 2, 0xFF6A6A7A);
        }
        for (int i = 0; i < 4; i++) {
            int tx = ox + wpx + (i < 2 ? 0 : 3), ty = oy + (6 + (up ? -i : 0)) * p + (up ? 0 : (i == 3 ? 3 : 0));
            px(g, tx, ty, p, 0xFF141414);
        }

        boolean right = GLFW.glfwGetMouseButton(GLFW.glfwGetCurrentContext(), GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (right && !prevRight && hover) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CAT_AMBIENT, 1.0f));
            for (int i = 0; i < 6; i++) hearts.add(new float[]{ox + (float) Math.random() * wpx, oy - 4, -20 - (float) Math.random() * 20, 1.2f});
        }
        prevRight = right;
        for (Iterator<float[]> it = hearts.iterator(); it.hasNext();) {
            float[] h = it.next();
            h[1] += h[2] * dt; h[3] -= dt;
            if (h[3] <= 0) { it.remove(); continue; }
            int a = (int) (255 * Math.min(1f, h[3]));
            int hx = (int) h[0], hy = (int) h[1], c = (a << 24) | 0xFF4D6D;
            g.fill(hx, hy, hx + 2, hy + 2, c); g.fill(hx + 3, hy, hx + 5, hy + 2, c); g.fill(hx, hy + 2, hx + 5, hy + 4, c); g.fill(hx + 1, hy + 4, hx + 4, hy + 5, c);
        }
    }
}
