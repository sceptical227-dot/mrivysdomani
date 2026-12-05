package com.mrivys.domain.ui;

import com.mrivys.domain.module.DomainModule;
import com.mrivys.domain.module.DomainModules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

/** Searchable purple/black module menu. Right-click a module to assign a keybind. */
public final class DomainScreen extends Screen {
    private static final int PURPLE=0xFF9B63F5, LAVENDER=0xFFC9A7FF, PANEL=0xF0161220;
    private static final int ROW=0xFF211A2D, TEXT=0xFFF4EEFF, MUTED=0xFFB7A9C9;
    private DomainModule.Category selected=DomainModule.Category.RENDER;
    private String search="";
    private boolean searchFocused;
    private DomainModule bindingModule;
    private int scroll, panelX, panelY, panelW, panelH;

    public DomainScreen() { super(Component.literal("MrIvy's DOMAIN")); }

    @Override protected void init() {
        panelW=Math.min(680,width-24); panelH=Math.min(430,height-24);
        panelX=(width-panelW)/2; panelY=(height-panelH)/2;
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        g.fill(0,0,width,height,0xC9000000);
        g.fill(panelX,panelY,panelX+panelW,panelY+panelH,PANEL);
        g.fill(panelX,panelY,panelX+panelW,panelY+3,PURPLE);
        g.drawString(font,"MrIvy'S",panelX+20,panelY+15,LAVENDER,false);
        g.drawString(font,"DOMAIN",panelX+78,panelY+15,TEXT,false);
        g.drawString(font,"CLIENT  /  1.21.11  /  FABRIC",panelX+20,panelY+33,MUTED,false);

        int sx=panelX+panelW-196, sy=panelY+14;
        g.fill(sx,sy,sx+176,sy+23,searchFocused?0xFF493064:0xFF2A2236);
        g.drawString(font,search.isEmpty()?"Search modules...":search,sx+8,sy+8,search.isEmpty()?MUTED:TEXT,false);

        int nx=panelX+18, ny=panelY+60;
        for(DomainModule.Category c:DomainModule.Category.values()) {
            String label=title(c.name()); int w=Math.max(70,font.width(label)+18); boolean active=c==selected;
            g.fill(nx,ny,nx+w,ny+24,active?0xFF493064:0xFF211A2D);
            if(active) g.fill(nx,ny+22,nx+w,ny+24,PURPLE);
            g.drawCenteredString(font,label,nx+w/2,ny+8,active?TEXT:MUTED); nx+=w+5;
        }

        int lx=panelX+18, ly=panelY+98, lw=panelW-36, rowH=45, shown=0;
        for(DomainModule m:DomainModules.all()) {
            if(m.category()!=selected || (!search.isBlank()&&!matches(m,search))) continue;
            int y=ly+shown*(rowH+5)-scroll; shown++;
            if(y+rowH<ly || y>panelY+panelH-40) continue;
            g.fill(lx,y,lx+lw,y+rowH,ROW);
            g.drawString(font,m.name(),lx+12,y+7,TEXT,false);
            g.drawString(font,m.description(),lx+12,y+23,MUTED,false);
            String keyLabel=m.keyCode()<0?"NONE":GLFW.glfwGetKeyName(m.keyCode(),0);
            if(keyLabel==null && m.keyCode()>=0) keyLabel="KEY "+m.keyCode();
            String state= m==bindingModule?"PRESS A KEY":(keyLabel==null?"BIND":keyLabel.toUpperCase(Locale.ROOT));
            g.drawString(font,state,lx+lw-112,y+17,m==bindingModule?LAVENDER:MUTED,false);
            int tx=lx+lw-48; g.fill(tx,y+13,tx+36,y+31,m.enabled()?0xFF8250C7:0xFF51485D);
            int knob=m.enabled()?tx+20:tx+3; g.fill(knob,y+15,knob+13,y+29,0xFFFFFFFF);
        }
        if(shown==0) g.drawCenteredString(font,"No modules found.",panelX+panelW/2,ly+18,MUTED);
        g.fill(panelX+18,panelY+panelH-31,panelX+128,panelY+panelH-8,0xFF493064);
        g.drawCenteredString(font,"RESOURCE PACKS",panelX+73,panelY+panelH-23,TEXT);
        g.drawString(font,"RIGHT SHIFT / ESC: CLOSE  •  RIGHT-CLICK: KEYBIND",panelX+140,panelY+panelH-20,MUTED,false);
        g.drawString(font,"DOMAIN",panelX+panelW-65,panelY+panelH-20,LAVENDER,false);
    }

    private static boolean matches(DomainModule module,String query) {
        String q=query.toLowerCase(Locale.ROOT);
        return module.name().toLowerCase(Locale.ROOT).contains(q)||module.description().toLowerCase(Locale.ROOT).contains(q);
    }

    @Override public boolean mouseClicked(double mx,double my,int button) {
        int sx=panelX+panelW-196, sy=panelY+14;
        searchFocused=mx>=sx&&mx<=sx+176&&my>=sy&&my<=sy+23;
        if(searchFocused) return true;
        if(button==0 && mx>=panelX+18 && mx<=panelX+128 && my>=panelY+panelH-31 && my<=panelY+panelH-8) {
            minecraft.setScreen(new PackSelectionScreen(
                    minecraft.getResourcePackRepository(),
                    repository -> minecraft.reloadResourcePacks(),
                    minecraft.getResourcePackDirectory(),
                    Component.literal("MrIvy's DOMAIN - Resource Packs")));
            return true;
        }
        int nx=panelX+18, ny=panelY+60;
        for(DomainModule.Category c:DomainModule.Category.values()) {
            int w=Math.max(70,font.width(title(c.name()))+18);
            if(mx>=nx&&mx<=nx+w&&my>=ny&&my<=ny+24){selected=c;scroll=0;return true;} nx+=w+5;
        }
        int lx=panelX+18, ly=panelY+98, lw=panelW-36, rowH=45, shown=0;
        for(DomainModule m:DomainModules.all()) {
            if(m.category()!=selected||(!search.isBlank()&&!matches(m,search)))continue;
            int y=ly+shown*(rowH+5)-scroll; shown++;
            if(mx>=lx&&mx<=lx+lw&&my>=y&&my<=y+rowH) {
                if(button==1) bindingModule=m;
                else if(button==0) DomainModules.toggle(m);
                return true;
            }
        }
        return super.mouseClicked(mx,my,button);
    }

    @Override public boolean charTyped(char c,int modifiers) {
        if(searchFocused&&!Character.isISOControl(c)&&search.length()<32){search+=c;scroll=0;return true;}
        return super.charTyped(c,modifiers);
    }

    @Override public boolean keyPressed(int key,int scan,int modifiers) {
        if(bindingModule!=null) {
            if(key==GLFW.GLFW_KEY_ESCAPE) bindingModule.setKeyCode(-1);
            else if(key!=GLFW.GLFW_KEY_RIGHT_SHIFT) bindingModule.setKeyCode(key);
            DomainModules.save(); bindingModule=null; return true;
        }
        if(key==GLFW.GLFW_KEY_ESCAPE||key==GLFW.GLFW_KEY_RIGHT_SHIFT){onClose();return true;}
        if(searchFocused&&key==GLFW.GLFW_KEY_BACKSPACE&&!search.isEmpty()){search=search.substring(0,search.length()-1);return true;}
        if(key==GLFW.GLFW_KEY_DOWN){scroll+=30;return true;}
        if(key==GLFW.GLFW_KEY_UP){scroll=Math.max(0,scroll-30);return true;}
        return super.keyPressed(key,scan,modifiers);
    }

    private static String title(String value) {
        String lower=value.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0))+lower.substring(1);
    }

    @Override public boolean isPauseScreen(){return false;}
}
