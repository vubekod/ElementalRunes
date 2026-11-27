package ru.elementalrunes.client.screen;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import ru.elementalrunes.game.SpellCatalog;
import ru.elementalrunes.game.SpellCatalog.SpellInfo;
import ru.elementalrunes.network.ModNetwork;
import ru.elementalrunes.network.SelectElementPacket;
import ru.elementalrunes.item.GrimoireItem;

public class GrimoireScreen extends Screen {
    private final InteractionHand hand;
    private String selected = "";
    private static final String[][] ELEMENTS = {
            {"earth","Земля"},{"fire","Огонь"},{"water","Вода"},{"wind","Ветер"},{"lightning","Молния"}};
    private static final int INK = 0xFF3B2A22;
    private static final int GOLD = 0xFFB88A42;

    public GrimoireScreen(InteractionHand hand) {
        super(Component.literal("Гримуар стихий"));
        this.hand = hand;
        if (Minecraft.getInstance().player != null) {
            ItemStack stack = Minecraft.getInstance().player.getItemInHand(hand);
            selected = GrimoireItem.getSelectedElement(stack);
        }
    }

    @Override protected void init() { rebuildButtons(); }

    private void rebuildButtons() {
        clearWidgets();
        int cx=width/2, top=height/2-48;
        if (selected.isEmpty()) {
            for (int i=0;i<ELEMENTS.length;i++) {
                final String id=ELEMENTS[i][0];
                addRenderableWidget(Button.builder(Component.literal(ELEMENTS[i][1]), b -> choose(id))
                        .bounds(cx-88+(i%2)*92, top+(i/2)*27, 86, 22).build());
            }
        } else {
            addRenderableWidget(Button.builder(Component.literal("Выбрать другую стихию"), b -> { selected=""; rebuildButtons(); })
                    .bounds(cx-125, height/2+89, 118, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Прочесть заклинание"), b -> Minecraft.getInstance().setScreen(new DrawingScreen(selected, false, hand)))
                    .bounds(cx+7, height/2+89, 118, 20).build());
        }
    }

    private void choose(String element) {
        selected=element;
        if (Minecraft.getInstance().player != null) {
            GrimoireItem.setSelectedElement(Minecraft.getInstance().player.getItemInHand(hand), element);
        }
        ModNetwork.CHANNEL.sendToServer(new SelectElementPacket(element, hand));
        rebuildButtons();
    }

    @Override public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        int cx=width/2, panelW=300, panelH=272, left=cx-panelW/2, top=height/2-panelH/2;
        gui.fill(left,top,left+panelW,top+panelH,0xF0D8C49A);
        gui.fill(left+4,top+4,left+panelW-4,top+panelH-4,0xFFEADBB8);
        gui.fill(left+7,top+7,left+panelW-7,top+panelH-7,0xFFB99A6A);
        gui.fill(left+10,top+10,left+panelW-10,top+panelH-10,0xFFE9D9B6);
        gui.drawCenteredString(font,"ГРИМУАР СТИХИЙ",cx,top+17,INK);
        RunePreview.line(gui,left+26,top+34,left+panelW-26,top+34,GOLD);
        if (selected.isEmpty()) {
            gui.drawCenteredString(font,"Какой стихией хотите овладеть?",cx,top+48,INK);
            gui.drawCenteredString(font,"Выберите одну из пяти первостихий",cx,top+65,0xFF6D5540);
        } else {
            String title=elementName(selected);
            gui.drawCenteredString(font,"Стихия: "+title,cx,top+43,INK);
            gui.drawCenteredString(font,"Повторите один из знаков пером",cx,top+58,0xFF6D5540);
            List<SpellInfo> spells=SpellCatalog.forElement(selected);
            int rowY=top+75;
            for (SpellInfo spell:spells) {
                gui.fill(left+18,rowY,left+panelW-18,rowY+35,0xFFD8C39C);
                gui.fill(left+20,rowY+2,left+63,rowY+33,0xFFEDE0C3);
                RunePreview.draw(gui,left+22,rowY+3,39,29,spell.shape(),0xFF583A25);
                gui.drawString(font,spell.title(),left+72,rowY+4,INK,false);
                gui.drawString(font,spell.description(),left+72,rowY+17,0xFF6D5540,false);
                rowY+=39;
            }
            gui.drawCenteredString(font,"Горячая клавиша: R (можно изменить в Управлении)",cx,top+252,0xFF6D5540);
        }
        super.render(gui,mouseX,mouseY,partialTick);
    }

    private String elementName(String id) {
        for (String[] e:ELEMENTS) if(e[0].equals(id)) return e[1];
        return id;
    }

    @Override public boolean isPauseScreen() { return false; }
}
