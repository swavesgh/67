package com.research.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.research.client.core.Category;
import com.research.client.core.Config;
import com.research.client.core.Module;
import com.research.client.core.ModuleManager;
import com.research.client.setting.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/**
 * Module controls:  left-click = toggle, right-click = show/hide settings, middle-click = bind key.
 * Setting controls: left-click = toggle / increase / next mode, right-click = decrease / previous mode.
 */
public class ClickGui extends Screen {
    private static final int PANEL_W = 130, ROW = 14, SROW = 12, TOP = 20, GAP = 10, LEFT = 15;
    private final Set<Module> expanded = new HashSet<>();
    private Module binding;

    public ClickGui() { super(Component.literal("Research Client")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        int x = LEFT;
        for (Category c : Category.values()) {
            int y = TOP;
            g.fill(x, y, x + PANEL_W, y + ROW, 0xFF2A2A5A);
            g.text(this.font, c.name(), x + 4, y + 3, 0xFFFFFFFF, true);
            y += ROW;
            for (Module m : ModuleManager.in(c)) {
                boolean hover = mx >= x && mx < x + PANEL_W && my >= y && my < y + ROW;
                int bg = m.isEnabled() ? 0xFF3C8D5A : (hover ? 0xFF3A3A3A : 0xFF222222);
                g.fill(x, y, x + PANEL_W, y + ROW, bg);
                String label = m.name;
                if (binding == m) label += " [press key]";
                else if (m.getKey() != -1)
                    label += " [" + InputConstants.Type.KEYSYM.getOrCreate(m.getKey()).getDisplayName().getString() + "]";
                g.text(this.font, label, x + 4, y + 3, 0xFFFFFFFF, false);
                y += ROW;
                if (expanded.contains(m)) {
                    for (Setting s : m.settings) {
                        g.fill(x, y, x + PANEL_W, y + SROW, 0xFF151515);
                        g.text(this.font, s.display(), x + 8, y + 2, 0xFFBBBBBB, false);
                        y += SROW;
                    }
                }
            }
            x += PANEL_W + GAP;
        }
        g.text(this.font, "L: toggle/+  R: settings/-  M: bind key",
                LEFT, this.height - 12, 0xFF888888, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button();
        int x = LEFT;
        for (Category c : Category.values()) {
            int y = TOP + ROW;
            for (Module m : ModuleManager.in(c)) {
                if (mx >= x && mx < x + PANEL_W && my >= y && my < y + ROW) {
                    if (button == 0) m.toggle();
                    else if (button == 1) { if (!expanded.remove(m)) expanded.add(m); }
                    else if (button == 2) binding = m;
                    return true;
                }
                y += ROW;
                if (expanded.contains(m)) {
                    for (Setting s : m.settings) {
                        if (mx >= x && mx < x + PANEL_W && my >= y && my < y + SROW) {
                            if (button == 0 || button == 1) s.click(button == 0);
                            return true;
                        }
                        y += SROW;
                    }
                }
            }
            x += PANEL_W + GAP;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (binding != null) {
            binding.setKey(event.key() == GLFW.GLFW_KEY_ESCAPE ? -1 : event.key());
            binding = null;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }
}
