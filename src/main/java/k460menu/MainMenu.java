package k460menu;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.Random;

public class MainMenu extends Screen {
    private static final String[] BUTTONS = {"single", "multi", "options", "quit"};
    private static final int ROW = 24, BUTTON_W = 150, LEFT = 28, PARTICLES = 70;

    private final float[] hover = new float[BUTTONS.length];
    private final float[][] particles = new float[PARTICLES][4];
    private long last = System.nanoTime();
    private float time, intro, parallaxX, parallaxY;

    public MainMenu() {
        super(Text.literal("460k's Client"));
        Random random = new Random(460);
        for (float[] p : particles) {
            p[0] = random.nextFloat();
            p[1] = random.nextFloat();
            p[2] = 0.01f + random.nextFloat() * 0.03f;
            p[3] = random.nextFloat() * 6.28f;
        }
    }

    private static Identifier texture(String name) {
        return Identifier.of("k460menu", "textures/" + name + ".png");
    }

    private void image(DrawContext ctx, String name, float x, float y, int w, int h, int color) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, texture(name), 0, 0, 0f, 0f, w, h, w, h, color);
        ctx.getMatrices().popMatrix();
    }

    private static int alpha(int rgb, float a) {
        return Math.round(Math.max(0, Math.min(1, a)) * 255) << 24 | rgb;
    }

    private static float ease(float t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    private int buttonY(int i) {
        return Math.max(100, height / 2 - 14) + i * ROW;
    }

    private boolean over(int i, double mx, double my) {
        return mx >= LEFT - 8 && mx < LEFT + BUTTON_W && my >= buttonY(i) && my < buttonY(i) + ROW - 2;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - last) / 1e9f);
        last = now;
        time += dt;
        intro += dt;

        // background follows the mouse slightly
        float follow = 1 - (float) Math.exp(-dt * 4);
        parallaxX += ((mouseX / (float) width - 0.5f) * -12 - parallaxX) * follow;
        parallaxY += ((mouseY / (float) height - 0.5f) * -8 - parallaxY) * follow;
        float cover = Math.max((width + 24) / 16f, (height + 24) / 9f);
        int bw = (int) Math.ceil(cover * 16), bh = (int) Math.ceil(cover * 9);
        image(ctx, "background", (width - bw) / 2f + parallaxX, (height - bh) / 2f + parallaxY, bw, bh, -1);
        image(ctx, "shade", 0, 0, Math.max(240, width / 2), height, -1);

        for (float[] p : particles) {
            float y = (p[1] - time * p[2]) % 1f;
            if (y < 0) y += 1;
            float x = p[0] * width + (float) Math.sin(time * 0.6f + p[3]) * 8;
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(x, y * height);
            ctx.fill(0, 0, 1, 1, alpha(0xC8D2FF, 0.25f + 0.25f * (float) Math.sin(time + p[3])));
            ctx.getMatrices().popMatrix();
        }

        float logoIn = ease(intro / 0.8f);
        int logoY = buttonY(0) - 82;
        image(ctx, "logo", LEFT - 24, logoY + (float) Math.sin(time * 1.4f) * 1.5f - (1 - logoIn) * 10, 180, 68, alpha(0xFFFFFF, logoIn));

        for (int i = 0; i < BUTTONS.length; i++) {
            boolean hovered = over(i, mouseX, mouseY);
            hover[i] += ((hovered ? 1 : 0) - hover[i]) * (1 - (float) Math.exp(-dt * 12));
            float h = hover[i], in = ease((intro - 0.15f - i * 0.08f) / 0.5f);
            if (in < 0.02f) continue;
            float x = LEFT - (1 - in) * 30, y = buttonY(i);
            if (h > 0.01f) {
                image(ctx, "glow", x - 8, y, BUTTON_W, ROW - 2, alpha(0x8C78FF, 0.55f * h * in));
                ctx.getMatrices().pushMatrix();
                ctx.getMatrices().translate(x - 8, y + 11);
                ctx.getMatrices().scale(1, h);
                ctx.fill(0, -11, 2, 11, alpha(0xB88CFF, in));
                ctx.getMatrices().popMatrix();
            }
            int color = mix(0xB4B9CE, 0xFFFFFF, h);
            image(ctx, BUTTONS[i], x + h * 8, y + 5, 96, 12, alpha(color, in));
        }

        // player chip and footer
        String name = client.getSession().getUsername();
        int chip = textRenderer.getWidth(name) + 30;
        ctx.fill(width - chip - 8, 8, width - 8, 28, 0x80080A18);
        ctx.fill(width - chip - 4, 12, width - chip + 8, 24, 0xFF8C78FF);
        ctx.drawTextWithShadow(textRenderer, Text.literal(name.substring(0, 1).toUpperCase()), width - chip - 1, 14, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal(name), width - chip + 14, 14, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, Text.literal("460k's Client  |  1.21.11"), 10, height - 14, 0x90FFFFFF);
        String legal = "Copyright Mojang AB. Do not distribute!";
        ctx.drawTextWithShadow(textRenderer, Text.literal(legal), width - textRenderer.getWidth(legal) - 10, height - 14, 0x90FFFFFF);

        // fade in from black
        if (intro < 0.6f) ctx.fill(0, 0, width, height, alpha(0x000000, 1 - ease(intro / 0.6f)));
    }

    private static int mix(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) ((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * t);
        int g = (int) ((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return r << 16 | g << 8 | bl;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        for (int i = 0; i < BUTTONS.length; i++) {
            if (!over(i, click.x(), click.y())) continue;
            ClickableWidget.playClickSound(client.getSoundManager());
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                default -> client.scheduleStop();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
