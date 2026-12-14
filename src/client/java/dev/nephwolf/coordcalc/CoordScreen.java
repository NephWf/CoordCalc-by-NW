package dev.nephwolf.coordcalc;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public class CoordScreen extends Screen {
    private final EditBox[] ow = new EditBox[3], ne = new EditBox[3];
    private boolean syncing;
    private String[] initOw = {"", "", ""}, initNe = {"", "", ""};
    private boolean firstInit = true;

    public CoordScreen() { super(Component.translatable("coordcalc.title")); }
    @Override public boolean isPauseScreen() { return false; }

    private static boolean valid(String s) { return s.matches("-?\\d*"); }

    @Override
    protected void init() {
        if (!firstInit) { for (int i = 0; i < 3; i++) { initOw[i] = ow[i].getValue(); initNe[i] = ne[i].getValue(); } }
        int labelW = 90, fw = 60, gap = 4, bw = 80;
        int total = labelW + 3 * (fw + gap) + bw;
        int x0 = (width - total) / 2, y0 = height / 2 - 20;
        makeRow(ow, x0 + labelW, y0, fw, gap, bw);
        makeRow(ne, x0 + labelW, y0 + 30, fw, gap, bw);
        syncing = true;
        for (int i = 0; i < 3; i++) { ow[i].setValue(initOw[i]); ne[i].setValue(initNe[i]); }
        syncing = false;
        if (firstInit) {
            firstInit = false;
            var p = minecraft.player;
            if (p != null) {
                int[] v = {(int) Math.floor(p.getX()), (int) Math.floor(p.getY()), (int) Math.floor(p.getZ())};
                EditBox[] t = p.level().dimension() == Level.NETHER ? ne : ow;
                for (int i = 0; i < 3; i++) t[i].setValue(Integer.toString(v[i]));
            }
        }
    }

    private void makeRow(EditBox[] row, int x, int y, int fw, int gap, int bw) {
        for (int i = 0; i < 3; i++) {
            EditBox b = new EditBox(font, x + i * (fw + gap), y, fw, 20, Component.literal("xyz".substring(i, i + 1))) {
                @Override public void insertText(String t) {
                    String old = getValue(); int cur = getCursorPosition();
                    boolean prev = syncing; syncing = true;
                    super.insertText(t);
                    syncing = prev;
                    if (!valid(getValue())) { syncing = true; setValue(old); setCursorPosition(cur); syncing = prev; }
                    else onEdit(row);
                }
            };
            b.setMaxLength(12);
            b.setResponder(s -> onEdit(row));
            row[i] = b;
            addRenderableWidget(b);
        }
        addRenderableWidget(Button.builder(Component.translatable("coordcalc.copy"), btn -> copy(row))
                .bounds(x + 3 * (fw + gap), y, bw, 20).build());
    }

    private void onEdit(EditBox[] src) {
        if (syncing || src[2] == null) return;
        boolean fromOw = src == ow;
        EditBox[] dst = fromOw ? ne : ow;
        if (dst[2] == null) return;
        syncing = true;
        for (int i = 0; i < 3; i++) {
            String s = src[i].getValue();
            String out = "";
            try {
                long v = Long.parseLong(s);
                if (i != 1) v = fromOw ? Math.floorDiv(v, 8) : v * 8;
                out = Long.toString(v);
            } catch (NumberFormatException ignored) {}
            dst[i].setValue(out);
        }
        syncing = false;
    }

    private void copy(EditBox[] row) {
        minecraft.keyboardHandler.setClipboard(row[0].getValue() + " " + row[1].getValue() + " " + row[2].getValue());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int mx = g.mouseX(); int my = g.mouseY(); float pt = g.partialTicks();
        super.extractRenderState(g);
        int labelW = 90, total = labelW + 3 * 64 + 80;
        int x0 = (width - total) / 2, y0 = height / 2 - 20;
        g.text(font, title, (width - font.width(title)) / 2, y0 - 25, 0xFFFFFFFF, true);
        g.text(font, Component.translatable("coordcalc.overworld"), x0, y0 + 6, 0xFF55FF55, true);
        g.text(font, Component.translatable("coordcalc.nether"), x0, y0 + 36, 0xFFFF5555, true);
        for (int i = 0; i < 3; i++) g.text(font, Component.literal("xyz".substring(i, i + 1)), x0 + labelW + i * 64 + 26, y0 - 10, 0xFFAAAAAA, true);
    }
}
