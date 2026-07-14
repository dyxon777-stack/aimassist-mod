package com.example.aimassist;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class ConfigScreen extends Screen {

    public ConfigScreen() { super(new StringTextComponent("Config")); }

    @Override
    protected void init() {
        int cx = width / 2, w = 180, h = 20, y = 35;

        addButton(new Button(cx - w/2, y, w, h,
            txt("AimAssist: " + onOff(AimAssistMod.config.aimEnabled)), b -> {
                AimAssistMod.config.aimEnabled = !AimAssistMod.config.aimEnabled;
                b.setMessage(txt("AimAssist: " + onOff(AimAssistMod.config.aimEnabled)));
            })); y += 25;

        addButton(new Button(cx - w/2, y, w, h,
            txt("Range: " + String.format("%.1f", AimAssistMod.config.aimRange)), b -> {
                AimAssistMod.config.aimRange = AimAssistMod.config.aimRange >= 6.0 ? 1.0 : AimAssistMod.config.aimRange + 0.5;
                b.setMessage(txt("Range: " + String.format("%.1f", AimAssistMod.config.aimRange)));
            })); y += 25;

        addButton(new Button(cx - w/2, y, w, h,
            txt("FOV: " + (int)AimAssistMod.config.aimFov + "°"), b -> {
                AimAssistMod.config.aimFov = AimAssistMod.config.aimFov >= 120 ? 45 : AimAssistMod.config.aimFov + 15;
                b.setMessage(txt("FOV: " + (int)AimAssistMod.config.aimFov + "°"));
            })); y += 25;

        addButton(new Button(cx - w/2, y, w, h,
            txt("Smooth: " + (int)AimAssistMod.config.aimSmooth), b -> {
                AimAssistMod.config.aimSmooth = AimAssistMod.config.aimSmooth >= 10 ? 1 : AimAssistMod.config.aimSmooth + 1;
                b.setMessage(txt("Smooth: " + (int)AimAssistMod.config.aimSmooth));
            })); y += 30;

        addButton(new Button(cx - w/2, y, w, h,
            txt("TriggerBot: " + onOff(AimAssistMod.config.triggerEnabled)), b -> {
                AimAssistMod.config.triggerEnabled = !AimAssistMod.config.triggerEnabled;
                b.setMessage(txt("TriggerBot: " + onOff(AimAssistMod.config.triggerEnabled)));
            })); y += 25;

        addButton(new Button(cx - w/2, y, w, h,
            txt("Range: " + String.format("%.1f", AimAssistMod.config.triggerRange)), b -> {
                AimAssistMod.config.triggerRange = AimAssistMod.config.triggerRange >= 6.0 ? 3.0 : AimAssistMod.config.triggerRange + 0.5;
                b.setMessage(txt("Range: " + String.format("%.1f", AimAssistMod.config.triggerRange)));
            })); y += 25;

        addButton(new Button(cx - w/2, y, w, h,
            txt("SmartMode: " + onOff(AimAssistMod.config.smartMode)), b -> {
                AimAssistMod.config.smartMode = !AimAssistMod.config.smartMode;
                b.setMessage(txt("SmartMode: " + onOff(AimAssistMod.config.smartMode)));
            })); y += 25;

        addButton(new Button(cx - w/2, y, w, h,
            txt("ClickDelay: " + AimAssistMod.config.clickDelay + "ms"), b -> {
                AimAssistMod.config.clickDelay = AimAssistMod.config.clickDelay >= 300 ? 50 : AimAssistMod.config.clickDelay + 25;
                b.setMessage(txt("ClickDelay: " + AimAssistMod.config.clickDelay + "ms"));
            })); y += 30;

        addButton(new Button(cx - w/2 - 45, y, 90, h, txt("§aSave & Close"), b -> {
            AimAssistMod.config.save();
            minecraft.setScreen(null);
        }));
        addButton(new Button(cx - w/2 + 50, y, 90, h, txt("§cClose"), b -> minecraft.setScreen(null)));
    }

    private StringTextComponent txt(String s) { return new StringTextComponent(s); }
    private String onOff(boolean b) { return b ? "§aON" : "§cOFF"; }

    @Override
    public void render(MatrixStack stack, int mouseX, int mouseY, float p) {
        fill(stack, 0, 0, width, height, 0xCC000000);
        drawCenteredString(stack, font, "§f§lAimAssist Config", width / 2, 12, 0xFFFFFF);
        super.render(stack, mouseX, mouseY, p);
    }

    @Override public boolean isPauseScreen() { return false; }
}
