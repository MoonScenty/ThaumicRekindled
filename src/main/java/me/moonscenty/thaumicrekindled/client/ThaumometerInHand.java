package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

// original ItemThaumometerRenderer, first person: held up in both hands, the glass over the middle of the view
public final class ThaumometerInHand {
    private static final boolean HIDES_OFFHAND = ModList.get().isLoaded("punchy");

    private ThaumometerInHand() {
    }

    public static boolean raised(LocalPlayer player, ItemStack held) {
        return held.is(ModItems.THAUMOMETER.get()) && !player.isScoping() && LegacyScannerModel.legacy();
    }

    public static void sway(PoseStack pose, LocalPlayer player, float partialTick) {
        float pitch = player.getViewXRot(partialTick) - Mth.lerp(partialTick, player.xBobO, player.xBob);
        float yaw = player.getViewYRot(partialTick) - Mth.lerp(partialTick, player.yBobO, player.yBob);
        pose.mulPose(Axis.XP.rotationDegrees(pitch * 0.1F));
        pose.mulPose(Axis.YP.rotationDegrees(yaw * 0.1F));
    }

    public static void draw(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, ItemStack held,
            float swing, float partialTick) {
        pose.pushPose();
        swing(pose, player, swing);
        raise(pose, player, partialTick);
        if (!player.isInvisible()) {
            boolean free = player.getOffhandItem().isEmpty() || HIDES_OFFHAND;
            for (HumanoidArm side : HumanoidArm.values()) {
                if (free || side == player.getMainArm()) {
                    arm(pose, buffers, light, player, side);
                }
            }
        }
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
        pose.translate(0.4F, -0.4F, 0.0F);
        pose.scale(2.0F, 2.0F, 2.0F);
        LegacyScannerModel.fromModelSpace(pose);
        ThaumometerItemRenderer.INSTANCE.renderByItem(held,
                player.getMainArm() == HumanoidArm.RIGHT ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                        : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static void swing(PoseStack pose, LocalPlayer player, float swing) {
        float root = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        if (!player.isUsingItem()) {
            pose.translate(-root * 0.4F, Mth.sin(Mth.sqrt(swing) * Mth.TWO_PI) * 0.2F,
                    -Mth.sin(swing * Mth.PI) * 0.2F);
        }
        pose.translate(0.56F, -0.52F, -0.72F);
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));
        pose.mulPose(Axis.YP.rotationDegrees(-Mth.sin(swing * swing * Mth.PI) * 20.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(-root * 20.0F));
        pose.mulPose(Axis.XP.rotationDegrees(-root * 80.0F));
        pose.scale(0.4F, 0.4F, 0.4F);
        pose.translate(-0.5F, -0.5F, -0.5F);
    }

    private static void raise(PoseStack pose, LocalPlayer player, float partialTick) {
        pose.translate(1.0F, 0.75F, -1.0F);
        pose.mulPose(Axis.YN.rotationDegrees(135.0F));
        sway(pose, player, partialTick);
        pose.translate(-0.56F, 0.52F, 0.72F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        pose.translate(0.0F, 0.0F, -0.72F);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
    }

    private static void arm(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player,
            HumanoidArm side) {
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher()
                .<net.minecraft.client.player.AbstractClientPlayer>getRenderer(player);
        float way = side == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        pose.pushPose();
        pose.scale(5.0F, 5.0F, 5.0F);
        pose.translate(0.0F, -0.6F, 1.1F * way);
        pose.mulPose(Axis.XP.rotationDegrees(-45.0F * way));
        pose.mulPose(Axis.ZP.rotationDegrees(-31.0F));
        pose.mulPose(Axis.YP.rotationDegrees(-65.0F * way));
        if (side == HumanoidArm.RIGHT) {
            renderer.renderRightHand(pose, buffers, light, player);
        } else {
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            renderer.renderLeftHand(pose, buffers, light, player);
        }
        pose.popPose();
    }
}
