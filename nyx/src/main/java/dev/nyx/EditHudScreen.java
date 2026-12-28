package dev.nyx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class EditHudScreen extends Screen {
    private final Screen parent;
    private String dragged;
    private int offsetX, offsetY;

    public EditHudScreen(Screen parent) {
        super(Text.literal("Edycja HUD"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        Config c = Config.get();
        c.positions.forEach((name, p) -> {
            if (!c.on(name)) return;
            int[] s = Hud.size(name);
            ctx.drawBorder(p[0] - 1, p[1] - 1, s[0] + 2, s[1] + 2, c.accent());
            Hud.draw(ctx, client, name);
        });
        ctx.drawCenteredTextWithShadow(textRenderer, "Przeciagnij elementy, ESC zapisuje", width / 2, height / 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Config c = Config.get();
        c.positions.forEach((name, p) -> {
            int[] s = Hud.size(name);
            if (c.on(name) && mouseX >= p[0] && mouseX <= p[0] + s[0] && mouseY >= p[1] && mouseY <= p[1] + s[1]) {
                dragged = name;
                offsetX = (int) mouseX - p[0];
                offsetY = (int) mouseY - p[1];
            }
        });
        return dragged != null || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragged == null) return false;
        int[] p = Config.get().positions.get(dragged);
        p[0] = Math.max(0, Math.min(width - 10, (int) mouseX - offsetX));
        p[1] = Math.max(0, Math.min(height - 10, (int) mouseY - offsetY));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragged = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        Config.get().save();
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
