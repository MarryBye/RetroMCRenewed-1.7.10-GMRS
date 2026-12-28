package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.world.World;

import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.Widget;

/** A mob that looks at the mouse, as large as its place allows. */
final class MobPicture extends Widget {

    static final int WIDTH = 40;
    static final int HEIGHT = 50;
    private static final int LARGEST = 30;
    private static final int MARGIN = 3;

    private final Bounds bounds;
    private EntityLivingBase mob;

    MobPicture(int x, int y, Function<World, ? extends EntityLivingBase> maker) {
        this.bounds = new Bounds(x, y, WIDTH, HEIGHT);
        this.mob = maker.apply(Minecraft.getMinecraft().theWorld);
    }

    @Override
    public Bounds getBounds() {
        return this.bounds;
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        draw.fill(this.bounds.x(), this.bounds.y(), this.bounds.right(), this.bounds.bottom(), 0xFF8B8B8B);
        draw.fill(
            this.bounds.x() + 1,
            this.bounds.y() + 1,
            this.bounds.right() - 1,
            this.bounds.bottom() - 1,
            0xFF2B2B2B);
        if (this.mob == null) return;
        // Bosses show their bar whenever they are drawn.
        int bossTime = BossStatus.statusBarTime;
        float bossHealth = BossStatus.healthScale;
        String bossName = BossStatus.bossName;
        double scale = Math.min(
            LARGEST,
            Math.min(
                (WIDTH - 2 * MARGIN) / Math.max(0.3D, this.mob.width * 1.8D),
                (HEIGHT - 3 * MARGIN) / Math.max(0.3D, this.mob.height * 1.1D)));
        int x = this.bounds.x() + WIDTH / 2;
        int y = this.bounds.bottom() - 2 * MARGIN;
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LIGHTING_BIT);
        try {
            GL11.glColor4f(1, 1, 1, 1);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GuiInventory.func_147046_a(x, y, Math.max(1, (int) scale), x - mouseX, y - HEIGHT / 2 - mouseY, this.mob);
        } catch (RuntimeException e) {
            LogManager.getLogger("RetroMC Renewed")
                .debug("A mob cannot be drawn", e);
            this.mob = null;
        } finally {
            GL11.glPopAttrib();
            GL11.glPopMatrix();
            BossStatus.statusBarTime = bossTime;
            BossStatus.healthScale = bossHealth;
            BossStatus.bossName = bossName;
        }
    }
}
