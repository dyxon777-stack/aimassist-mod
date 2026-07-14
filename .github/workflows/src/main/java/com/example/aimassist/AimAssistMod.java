package com.example.aimassist;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod("aimassist")
public class AimAssistMod {

    public static final Minecraft mc = Minecraft.getInstance();
    public static final Config config = new Config();

    public AimAssistMod() {
        config.load();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (mc.player == null || mc.screen != null) return;
        int key = event.getKey();
        int action = event.getAction();

        if (key == GLFW.GLFW_KEY_Z && action == GLFW.GLFW_PRESS) {
            config.aimEnabled = !config.aimEnabled;
            showMsg("AimAssist: " + (config.aimEnabled ? "§aON" : "§cOFF"));
        }
        if (key == GLFW.GLFW_KEY_R && action == GLFW.GLFW_PRESS) {
            config.triggerEnabled = !config.triggerEnabled;
            showMsg("TriggerBot: " + (config.triggerEnabled ? "§aON" : "§cOFF"));
        }
        if (key == GLFW.GLFW_KEY_P && action == GLFW.GLFW_PRESS) {
            mc.setScreen(new ConfigScreen());
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.level == null) return;

        if (config.aimEnabled && !mc.player.getMainHandItem().isEmpty()) {
            Entity target = findTarget();
            if (target != null) {
                Vector3d eye = mc.player.getEyePosition(1.0F);
                Vector3d tPos = target.getBoundingBox().getCenter().add(0, target.getEyeHeight() * 0.6, 0);
                double dx = tPos.x - eye.x;
                double dy = tPos.y - eye.y;
                double dz = tPos.z - eye.z;
                double distXZ = Math.sqrt(dx * dx + dz * dz);
                float tYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                float tPitch = (float) -Math.toDegrees(Math.atan2(dy, distXZ));
                float smooth = config.aimSmooth / 10.0f;
                mc.player.yRot = lerpAngle(mc.player.yRot, tYaw, smooth);
                mc.player.xRot = lerpAngle(mc.player.xRot, tPitch, smooth);
            }
        }

        if (config.triggerEnabled) {
            Entity target = rayTraceEntity();
            if (target != null && target.isAlive()) {
                long now = System.currentTimeMillis();
                float cd = mc.player.getAttackStrengthScale(0.5f);
                if (cd >= 0.95f && now - lastClick >= config.clickDelay && canCrit()) {
                    mc.gameMode.attack(mc.player, target);
                    mc.player.swing(mc.player.getUsedItemHand());
                    lastClick = now;
                }
            }
        }
    }

    private long lastClick = 0;

    private boolean canCrit() {
        if (!config.smartMode) return !mc.player.isOnGround() && mc.player.getDeltaMovement().y < 0;
        if (!mc.player.isOnGround()) return mc.player.getDeltaMovement().y < 0;
        if (mc.player.isSprinting()) { mc.player.jumpFromGround(); return true; }
        return false;
    }

    private Entity findTarget() {
        Entity best = null;
        double bestAngle = config.aimFov / 2.0;
        Vector3d eye = mc.player.getEyePosition(1.0f);
        Vector3d look = mc.player.getLookAngle();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof PlayerEntity) || e == mc.player || !e.isAlive()) continue;
            Vector3d ep = e.getBoundingBox().getCenter();
            if (mc.player.distanceToSqr(ep) > config.aimRange * config.aimRange) continue;
            Vector3d to = ep.subtract(eye).normalize();
            double angle = Math.toDegrees(Math.acos(Math.min(1.0, look.dot(to))));
            if (angle < bestAngle) { bestAngle = angle; best = e; }
        }
        return best;
    }

    private Entity rayTraceEntity() {
        Vector3d eye = mc.player.getEyePosition(1.0f);
        Vector3d look = mc.player.getLookAngle();
        Vector3d end = eye.add(look.x * config.triggerRange, look.y * config.triggerRange, look.z * config.triggerRange);
        Entity best = null;
        double bestDist = config.triggerRange;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof PlayerEntity) || e == mc.player || !e.isAlive()) continue;
            AxisAlignedBB bb = e.getBoundingBox().inflate(0.2);
            java.util.Optional<Vector3d> hit = bb.clip(eye, end);
            if (hit.isPresent()) {
                double d = eye.distanceToSqr(hit.get());
                if (d < bestDist * bestDist) { bestDist = Math.sqrt(d); best = e; }
            }
        }
        return best;
    }

    private void showMsg(String s) { mc.player.displayClientMessage(new StringTextComponent(s), true); }

    private float lerpAngle(float from, float to, float alpha) {
        float d = ((to - from + 540) % 360) - 180;
        return from + d * alpha;
    }
  }
