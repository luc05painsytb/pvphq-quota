package fr.quota.pvphq;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class QuotaScreen extends Screen {
    private final Screen parent;
    private EditBox nameBox;
    public QuotaScreen(Screen parent) { super(Component.literal("PVPHQ Quotas")); this.parent = parent; }

    @Override protected void init() {
        int cx = width / 2, y = 40;
        for (QuotaConfig.Mode m : QuotaConfig.INSTANCE.modes) {
            addRenderableWidget(Button.builder(Component.literal("-"), b -> { m.target = Math.max(1, m.target - 1); QuotaConfig.save(); }).bounds(cx + 20, y, 20, 20).build());
            addRenderableWidget(Button.builder(Component.literal("+"), b -> { m.target++; QuotaConfig.save(); }).bounds(cx + 44, y, 20, 20).build());
            addRenderableWidget(Button.builder(Component.literal("x"), b -> { QuotaConfig.INSTANCE.modes.remove(m); QuotaConfig.save(); rebuildWidgets(); }).bounds(cx + 72, y, 20, 20).build());
            y += 24;
        }
        nameBox = new EditBox(font, cx - 120, y + 4, 130, 20, Component.literal("Nouveau mode"));
        nameBox.setMaxLength(24); nameBox.setHint(Component.literal("Nouveau mode…"));
        addRenderableWidget(nameBox);
        addRenderableWidget(Button.builder(Component.literal("Ajouter"), b -> {
            String n = nameBox.getValue().trim();
            if (!n.isEmpty()) { QuotaConfig.INSTANCE.modes.add(new QuotaConfig.Mode(n, 10, n.toLowerCase())); QuotaConfig.save(); rebuildWidgets(); }
        }).bounds(cx + 14, y + 4, 60, 20).build());
        y += 34;
        addRenderableWidget(Button.builder(Component.literal("Reset progression"), b -> Tracker.resetProgress()).bounds(cx - 120, y, 118, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Tester une win"), b -> Tracker.result(true)).bounds(cx + 2, y, 118, 20).build());
        y += 24;
        addRenderableWidget(Button.builder(Component.literal("Feu d'artifice"), b -> Fx.celebrate()).bounds(cx - 120, y, 118, 20).build());
        addRenderableWidget(Button.builder(Component.literal(catLabel()), b -> {
            QuotaConfig.INSTANCE.showCat = !QuotaConfig.INSTANCE.showCat; QuotaConfig.save(); b.setMessage(Component.literal(catLabel()));
        }).bounds(cx + 2, y, 118, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Terminé"), b -> onClose()).bounds(cx - 100, height - 28, 200, 20).build());
    }
    private String catLabel() { return "Chat : " + (QuotaConfig.INSTANCE.showCat ? "ON" : "OFF"); }

    @Override public void onClose() { minecraft.setScreen(parent); }

    @Override public void render(GuiGraphics g, int mx, int my, float d) {
        super.render(g, mx, my, d);
        g.drawCenteredString(font, "Quotas PVPHQ (wins)", width / 2, 20, 0xFFFFFFFF);
        int y = 46;
        for (QuotaConfig.Mode m : QuotaConfig.INSTANCE.modes) {
            g.drawString(font, m.name, width / 2 - 120, y, 0xFFFFFFFF);
            g.drawString(font, m.wins + "/" + m.target, width / 2 - 20, y, m.done() ? 0xFF55FF55 : 0xFFFFFFFF);
            y += 24;
        }
    }
}
