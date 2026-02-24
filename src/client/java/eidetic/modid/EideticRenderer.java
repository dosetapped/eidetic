package eidetic.modid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class EideticRenderer {

    public static void register() {
    }

    public static void renderESP(Camera camera) {
        if (EideticMemory.activeSearchTarget.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        List<BlockPos> targets = EideticMemory.findChestsWithItem(EideticMemory.activeSearchTarget);
        if (targets.isEmpty()) return;

        Vec3 camPos = camera.position();
        PoseStack pose = new PoseStack();

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        List<BlockPos> brokenChests = new ArrayList<>();

        long time = System.currentTimeMillis();
        int rainbowRGB = Color.HSBtoRGB((time % 2000L) / 2000f, 1.0f, 1.0f);
        
        // Extract RGB floats for the line outline
        float r = ((rainbowRGB >> 16) & 0xFF) / 255f;
        float g = ((rainbowRGB >> 8) & 0xFF) / 255f;
        float b = (rainbowRGB & 0xFF) / 255f;

        // Grab the lines buffer from Minecraft
        VertexConsumer lineBuffer = bufferSource.getBuffer(RenderType.lines());

        for (BlockPos pos : targets) {
            BlockEntity be = mc.level.getBlockEntity(pos);
            if (!(be instanceof Container)) {
                brokenChests.add(pos);
                continue;
            }

            // --- 1. DRAW THE OUTLINE ---
            // Calculate block bounding box offset by camera position
            AABB box = new AABB(pos).move(-camPos.x, -camPos.y, -camPos.z);
            LevelRenderer.renderLineBox(pose, lineBuffer, box, r, g, b, 1.0F);

            // --- 2. DRAW THE TEXT ---
            pose.pushPose();

            double xOffset = pos.getX() + 0.5 - camPos.x;
            double yOffset = pos.getY() + 1.25 - camPos.y; 
            double zOffset = pos.getZ() + 0.5 - camPos.z;
            pose.translate(xOffset, yOffset, zOffset);

            pose.mulPose(Axis.YP.rotationDegrees(-camera.yRot()));
            pose.mulPose(Axis.XP.rotationDegrees(camera.xRot()));

            float scale = 0.025f;
            pose.scale(-scale, -scale, scale);

            Matrix4f matrix = pose.last().pose();
            Font font = mc.font;
            
            Component text = Component.literal("★ FOUND ★");
            int width = font.width(text);
            float x = -width / 2f; 

            font.drawInBatch(
                text, 
                x, 0, 
                rainbowRGB, 
                true, 
                matrix, 
                bufferSource,
                Font.DisplayMode.SEE_THROUGH, // Renders through walls
                0, 
                LightTexture.FULL_BRIGHT 
            );

            pose.popPose();
        }

        // Send everything to the GPU to be drawn
        bufferSource.endBatch();

        // Cleanup broken chests
        for (BlockPos p : brokenChests) {
            EideticMemory.CHEST_CONTENTS.remove(p);
        }
    }
}