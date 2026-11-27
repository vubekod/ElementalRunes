package ru.elementalrunes.client.screen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import ru.elementalrunes.game.SpellCatalog;
import ru.elementalrunes.game.SpellCatalog.Shape;
import ru.elementalrunes.game.SpellCatalog.SpellInfo;
import ru.elementalrunes.network.CastSpellPacket;
import ru.elementalrunes.network.ModNetwork;

public class DrawingScreen extends Screen {
    private final String element;
    private final boolean quickMode;
    private final InteractionHand returnHand;
    private final List<SpellRecognizer.Point> points = new ArrayList<>();
    private boolean drawing = false;
    private String message = "Нарисуйте знак внутри поля";
    private Shape recognized;
    private int canvasX, canvasY, canvasW=230, canvasH=112;

    public DrawingScreen(String element, boolean quickMode) {
        this(element, quickMode, null);
    }

    public DrawingScreen(String element, boolean quickMode, InteractionHand returnHand) {
        super(Component.literal("Рисование заклинания"));
        this.element=element;
        this.quickMode=quickMode;
        this.returnHand=returnHand;
    }

    @Override protected void init() {
        canvasX=width/2-canvasW/2; canvasY=height/2-62;
        int cx=width/2;
        addRenderableWidget(Button.builder(Component.literal("Очистить"),b->{points.clear();recognized=null;message="Нарисуйте знак внутри поля";})
                .bounds(cx-82,height/2+85,78,20).build());
        addRenderableWidget(Button.builder(Component.literal("Назад"),b->{
                    if (quickMode) Minecraft.getInstance().setScreen(null);
                    else Minecraft.getInstance().setScreen(new GrimoireScreen(returnHand == null ? InteractionHand.MAIN_HAND : returnHand));
                }).bounds(cx+4,height/2+85,78,20).build());
    }

    private void cast() {
        Shape shape=SpellRecognizer.recognize(points);
        SpellInfo spell=shape==null?null:SpellCatalog.byShape(element,shape);
        if (spell==null) {
            message="Знак не распознан. Попробуйте повторить один из примеров.";
            recognized=null;
            return;
        }
        recognized=shape;
        message="Заклинание: "+spell.title()+"!";
        ModNetwork.CHANNEL.sendToServer(new CastSpellPacket(element,spell.id()));
        points.clear();
    }

    @Override public void render(GuiGraphics gui,int mouseX,int mouseY,float partialTick) {
        renderBackground(gui);
        int cx=width/2, left=cx-160, top=height/2-125;
        gui.fill(left,top,left+320,top+250,0xF0D8C49A);
        gui.fill(left+4,top+4,left+316,top+246,0xFFEADBB8);
        gui.fill(left+8,top+8,left+312,top+242,0xFFB99A6A);
        gui.fill(left+11,top+11,left+309,top+239,0xFFE9D9B6);
        gui.drawCenteredString(font,"ЧТЕНИЕ РУНЫ",cx,top+17,0xFF3B2A22);
        gui.drawCenteredString(font,"Стихия: "+elementName(element),cx,top+33,0xFF6D5540);
        gui.drawCenteredString(font,"Знаки: "+shapeHints(),cx,top+45,0xFF8A765F);
        gui.fill(canvasX-3,canvasY-3,canvasX+canvasW+3,canvasY+canvasH+3,0xFF76583B);
        gui.fill(canvasX,canvasY,canvasX+canvasW,canvasY+canvasH,0xFFF9F1DF);
        gui.drawCenteredString(font,"Рисуйте мышью",cx,canvasY+canvasH+7,0xFF8A765F);
        for(int i=1;i<points.size();i++) {
            SpellRecognizer.Point a=points.get(i-1), b=points.get(i);
            RunePreview.line(gui,(int)a.x(),(int)a.y(),(int)b.x(),(int)b.y(),0xFF442B1B);
        }
        gui.drawCenteredString(font,message,cx,top+190,recognized==null?0xFF6D5540:0xFF3B6C35);
        super.render(gui,mouseX,mouseY,partialTick);
    }

    @Override public boolean mouseClicked(double mouseX,double mouseY,int button) {
        if(button==0 && insideCanvas(mouseX,mouseY)) {
            drawing=true; points.clear(); recognized=null;
            points.add(new SpellRecognizer.Point(mouseX,mouseY));
            return true;
        }
        return super.mouseClicked(mouseX,mouseY,button);
    }
    @Override public boolean mouseDragged(double mouseX,double mouseY,int button,double dragX,double dragY) {
        if(drawing && button==0) {
            addPoint(mouseX,mouseY);
            return true;
        }
        return super.mouseDragged(mouseX,mouseY,button,dragX,dragY);
    }
    @Override public boolean mouseReleased(double mouseX,double mouseY,int button) {
        if(button==0 && drawing) {
            addPoint(mouseX, mouseY);
            drawing = false;
            cast();
            return true;
        }
        return super.mouseReleased(mouseX,mouseY,button);
    }
    private void addPoint(double x,double y) {
        double clampedX=Math.max(canvasX,Math.min(canvasX+canvasW,x));
        double clampedY=Math.max(canvasY,Math.min(canvasY+canvasH,y));
        if (points.isEmpty()) {
            points.add(new SpellRecognizer.Point(clampedX, clampedY));
            return;
        }
        SpellRecognizer.Point previous = points.get(points.size() - 1);
        double distance = Math.hypot(previous.x() - clampedX, previous.y() - clampedY);
        int steps = Math.max(1, (int)Math.ceil(distance / 4.0));
        for (int i = 1; i <= steps; i++) {
            double t = i / (double)steps;
            points.add(new SpellRecognizer.Point(
                    previous.x() + (clampedX - previous.x()) * t,
                    previous.y() + (clampedY - previous.y()) * t));
        }
    }
    private boolean insideCanvas(double x,double y) { return x>=canvasX&&x<=canvasX+canvasW&&y>=canvasY&&y<=canvasY+canvasH; }
    private String shapeHints() {
        return SpellCatalog.forElement(element).stream().map(s -> switch (s.shape()) {
            case LINE -> "линия"; case WAVE -> "волна"; case ZIGZAG -> "зигзаг";
            case CIRCLE -> "круг"; case SPIRAL -> "спираль"; case RECTANGLE -> "прямоугольник";
        }).reduce((a,b) -> a+", "+b).orElse("—");
    }
    private String elementName(String id) {
        return switch(id){case "earth"->"Земля";case "fire"->"Огонь";case "water"->"Вода";case "wind"->"Ветер";case "lightning"->"Молния";default->id;};
    }
    @Override public boolean isPauseScreen() { return false; }
}
