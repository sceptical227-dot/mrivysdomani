package com.mrivys.domain.hud;

import com.mrivys.domain.module.DomainModules;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

/** Optional information overlays; no combat automation or player-targeting features. */
@SuppressWarnings("deprecation")
public final class DomainHud {
    private static final int PURPLE=0xFFB783FF, PANEL=0xAA100D18;
    private DomainHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> render(graphics));
    }

    private static void render(GuiGraphics g) {
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.options.hideGui) return;
        int x=8, y=8;
        if(enabled("Mace Status")) {
            var player=mc.player;
            boolean hasMace=player.getMainHandItem().is(Items.MACE)||player.getOffhandItem().is(Items.MACE);
            String state=hasMace?String.format(java.util.Locale.ROOT,"MACE  EQUIPPED  /  FALL %.1f",player.fallDistance):"MACE  NOT EQUIPPED";
            drawLine(g,x,y,state); y+=19;
        }
        if(enabled("FPS Counter")) {
            drawLine(g,x,y,"FPS  "+mc.getFps()); y+=19;
        }
        if(enabled("Coordinates")) {
            var p=mc.player;
            drawLine(g,x,y,String.format(java.util.Locale.ROOT,"XYZ  %.1f  %.1f  %.1f",p.getX(),p.getY(),p.getZ())); y+=19;
        }
        if(enabled("Inventory Status")) {
            var stack=mc.player.getMainHandItem();
            String item=stack.isEmpty()?"Empty":stack.getHoverName().getString();
            drawLine(g,x,y,"HAND  "+item+"  x"+stack.getCount()); y+=19;
        }
        if(enabled("Movement HUD")) {
            double speed=mc.player.getDeltaMovement().horizontalDistance();
            drawLine(g,x,y,String.format(java.util.Locale.ROOT,"MOVE  %s  %.2f",mc.player.isSprinting()?"SPRINT":"WALK",speed)); y+=19;
        }
        if(enabled("Keystrokes")) {
            long window=mc.getWindow().getWindow();
            String keys=(pressed(window,GLFW.GLFW_KEY_W)?"[W]":" W ")+" "+(pressed(window,GLFW.GLFW_KEY_A)?"[A]":" A ")+" "+(pressed(window,GLFW.GLFW_KEY_S)?"[S]":" S ")+" "+(pressed(window,GLFW.GLFW_KEY_D)?"[D]":" D ");
            drawLine(g,x,y,"KEYS  "+keys); y+=19;
        }
        if(enabled("Armor HUD")) {
            StringBuilder armor=new StringBuilder("ARMOR  ");
            boolean any=false;
            for (var stack : mc.player.getArmorSlots()) {
                if (!stack.isEmpty()) {
                    if (any) armor.append("  ");
                    int remaining=stack.getMaxDamage()-stack.getDamageValue();
                    armor.append(remaining).append("/" ).append(stack.getMaxDamage());
                    any=true;
                }
            }
            drawLine(g,x,y,any?armor.toString():"ARMOR  EMPTY"); y+=19;
        }
        if(enabled("Facing Direction")) {
            drawLine(g,x,y,"FACING  "+mc.player.getDirection().getName().toUpperCase(java.util.Locale.ROOT)); y+=19;
        }
        if(enabled("Potion Status")) {
            var effects=mc.player.getActiveEffects();
            if (!effects.isEmpty()) {
                var effect=effects.iterator().next();
                String effectName=effect.getEffect().value().getDisplayName().getString();
                int seconds=Math.max(0,effect.getDuration()/20);
                drawLine(g,x,y,"EFFECT  "+effectName+"  "+(seconds/60)+":"+String.format(java.util.Locale.ROOT,"%02d",seconds%60));
                y+=19;
            } else {
                drawLine(g,x,y,"EFFECTS  NONE"); y+=19;
            }
        }
        if(enabled("World Info")&&mc.level!=null) {
            String dimension=mc.level.dimension().location().getPath();
            String biome=mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                    .map(key -> key.location().getPath()).orElse("unknown");
            drawLine(g,x,y,"WORLD  "+dimension+"  /  "+biome);
        }
    }

    private static boolean pressed(long window,int key) {
        return GLFW.glfwGetKey(window,key)==GLFW.GLFW_PRESS;
    }

    private static boolean enabled(String name) {
        var module=DomainModules.find(name);
        return module!=null&&module.enabled();
    }

    private static void drawLine(GuiGraphics g,int x,int y,String text) {
        int width=Minecraft.getInstance().font.width(text);
        g.fill(x-4,y-3,x+width+5,y+13,PANEL);
        g.fill(x-4,y-3,x-1,y+13,PURPLE);
        g.drawString(Minecraft.getInstance().font,text,x,y,0xFFF5F0FF,false);
    }
}
