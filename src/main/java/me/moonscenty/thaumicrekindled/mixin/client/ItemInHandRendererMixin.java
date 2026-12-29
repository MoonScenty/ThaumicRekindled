package me.moonscenty.thaumicrekindled.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.client.ThaumometerInHand;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;

// RenderHandEvent comes too late for mods that draw their own arms before the hands are asked for
@Mixin(value = ItemInHandRenderer.class, priority = 500)
abstract class ItemInHandRendererMixin {
    @Shadow
    private ItemStack mainHandItem;
    @Shadow
    private ItemStack offHandItem;
    @Shadow
    private float offHandHeight;
    @Shadow
    private float oOffHandHeight;

    @Shadow
    private void renderArmWithItem(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand,
            float swing, ItemStack stack, float equip, PoseStack pose, MultiBufferSource buffers, int light) {
    }

    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void thaumicrekindled$raiseThaumometer(float partialTick, PoseStack pose,
            MultiBufferSource.BufferSource buffers, LocalPlayer player, int light, CallbackInfo info) {
        if (!ThaumometerInHand.raised(player, mainHandItem)) {
            return;
        }
        info.cancel();
        float swing = player.getAttackAnim(partialTick);
        boolean offSwings = player.swingingArm == InteractionHand.OFF_HAND;
        pose.pushPose();
        ThaumometerInHand.sway(pose, player, partialTick);
        ThaumometerInHand.draw(pose, buffers, light, player, mainHandItem, offSwings ? 0.0F : swing, partialTick);
        if (!offHandItem.isEmpty()) {
            float pitch = Mth.lerp(partialTick, player.xRotO, player.getXRot());
            float equip = 1.0F - Mth.lerp(partialTick, oOffHandHeight, offHandHeight);
            float offSwing = offSwings ? swing : 0.0F;
            if (!ClientHooks.renderSpecificFirstPersonHand(InteractionHand.OFF_HAND, pose, buffers, light, partialTick,
                    pitch, offSwing, equip, offHandItem)) {
                renderArmWithItem(player, partialTick, pitch, InteractionHand.OFF_HAND, offSwing, offHandItem, equip,
                        pose, buffers, light);
            }
        }
        pose.popPose();
        buffers.endBatch();
    }
}
