package ru.elementalrunes.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import ru.elementalrunes.game.SpellCatalog.Shape;

public final class RunePreview {
    public static void draw(GuiGraphics gui, int x, int y, int w, int h, Shape shape, int color) {
        int left = x + 5, top = y + 4, right = x + w - 5, bottom = y + h - 4;
        int cx = (left + right) / 2, cy = (top + bottom) / 2;
        switch (shape) {
            case LINE -> line(gui, left + 5, bottom - 4, right - 5, top + 4, color);
            case WAVE -> {
                int px = left + 2, py = cy;
                for (int i = 1; i <= 24; i++) {
                    int nx = left + 2 + (right - left - 4) * i / 24;
                    int ny = cy + (int)(Math.sin(i * Math.PI * 4 / 24.0) * (h * 0.25));
                    line(gui, px, py, nx, ny, color); px = nx; py = ny;
                }
            }
            case ZIGZAG -> {
                int[] xs = {left + 5, left + (right-left)/3, left + 2*(right-left)/3, right - 5};
                int[] ys = {bottom - 4, top + 5, bottom - 5, top + 4};
                for (int i=0;i<3;i++) line(gui, xs[i], ys[i], xs[i+1], ys[i+1], color);
            }
            case CIRCLE -> {
                int rx = Math.max(5, (right-left)/2-2), ry = Math.max(5, (bottom-top)/2-2);
                int px = cx + rx, py = cy;
                for (int i=1;i<=40;i++) {
                    double a = i * Math.PI * 2 / 40.0;
                    int nx = cx + (int)(Math.cos(a)*rx), ny = cy + (int)(Math.sin(a)*ry);
                    line(gui, px, py, nx, ny, color); px=nx; py=ny;
                }
            }
            case SPIRAL -> {
                int px=cx, py=cy;
                for (int i=1;i<=90;i++) {
                    double a=i*Math.PI*4/90.0, r=2+(Math.min(w,h)*0.43)*i/90.0;
                    int nx=cx+(int)(Math.cos(a)*r), ny=cy+(int)(Math.sin(a)*r*0.65);
                    line(gui,px,py,nx,ny,color); px=nx; py=ny;
                }
            }
            case RECTANGLE -> {
                line(gui,left+8,top+7,right-8,top+7,color); line(gui,right-8,top+7,right-8,bottom-7,color);
                line(gui,right-8,bottom-7,left+8,bottom-7,color); line(gui,left+8,bottom-7,left+8,top+7,color);
            }
        }
    }

    public static void line(GuiGraphics gui, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2-x1), Math.abs(y2-y1));
        if (steps == 0) { gui.fill(x1-1,y1-1,x1+2,y1+2,color); return; }
        for (int i=0;i<=steps;i++) {
            int x=x1+(x2-x1)*i/steps, y=y1+(y2-y1)*i/steps;
            gui.fill(x-1,y-1,x+2,y+2,color);
        }
    }
    private RunePreview() {}
}
