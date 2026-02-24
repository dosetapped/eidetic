package eidetic.modid.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import eidetic.modid.EideticRenderer;

@Mixin(LevelRenderer.class)
public class EideticLevelRendererMixin {

    // We inject at the exact same place ChestTracker does
    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void eidetic$onRenderLevelEnd(
            GraphicsResourceAllocator allocator,
            DeltaTracker tracker,
            boolean blockOutline,
            Camera cam,
            Matrix4f frustum,
            Matrix4f projection,
            Matrix4f culling,
            GpuBufferSlice fog,
            Vector4f fogCol,
            boolean sky,
            CallbackInfo ci) {
        
        // Pass the camera to our renderer every frame
        EideticRenderer.renderESP(cam);
    }
}