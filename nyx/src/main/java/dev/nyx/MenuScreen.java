package dev.nyx;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.of("nyxvisuals", "icon.png");

    public MenuScreen() {
        super(Text.literal("Nyx Visuals"));
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int left = width / 2 - 154, top = height / 2 - 60;
        for (int i = 0; i < Config.MODULES.length; i++) {
            String m = Config.MODULES[i];
            addDrawableChild(ButtonWidget.builder(state(m), b -> {
                c.toggle(m);
                b.setMessage(state(m));
            }).dimensions(left + (i % 3) * 104, top + (i / 3) * 24, 100, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Zmien kolor"), b -> c.color = (c.color + 1) % Config.COLORS.length)
                .dimensions(left, top + 104, 152, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Przesun HUD"), b -> client.setScreen(new EditHudScreen(this)))
                .dimensions(left + 156, top + 104, 152, 20).build());
    }

    private static Text state(String m) {
        return Text.literal((Config.get().on(m) ? "§a" : "§7") + m);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int y = height / 2 - 104;
        ctx.drawTexture(RenderLayer::getGuiTextured, LOGO, width / 2 - 62, y, 0, 0, 32, 32, 32, 32);
        ctx.drawText(textRenderer, "NYX VISUALS", width / 2 - 24, y + 12, Config.get().accent(), true);
    }

    @Override
    public void removed() {
        Config.get().save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
