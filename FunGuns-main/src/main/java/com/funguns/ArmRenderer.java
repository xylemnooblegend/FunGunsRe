package com.funguns;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

// draws both of the player's arms on the gun in first person
@Mod.EventBusSubscriber(modid = "funguns", value = Dist.CLIENT)
public class ArmRenderer {
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isInvisible() || event.getHand() != InteractionHand.MAIN_HAND) return;
        if (player.getMainArm() != HumanoidArm.RIGHT) return;
        net.minecraft.world.item.Item item = event.getItemStack().getItem();
        boolean flame = false;
        if (item instanceof GunItem gun) {
            if (gun.type() == GunType.FREEZE) return;
            flame = gun.type() == GunType.FLAME;
        } else if (!(item instanceof StormforgeItem)) {
            return;
        }
        // hand position, then where the arm comes from (x right, y up, z towards you)
        Vector3f rightHand = flame ? new Vector3f(0.26F, -0.52F, -0.55F) : new Vector3f(0.43F, -0.62F, -0.55F);
        Vector3f leftHand = flame ? new Vector3f(0.14F, -0.44F, -1.00F) : new Vector3f(0.30F, -0.50F, -1.15F);
        draw(event, player, true, rightHand, new Vector3f(0.75F, -1.15F, 0.1F));
        draw(event, player, false, leftHand, new Vector3f(-0.55F, -1.05F, -0.2F));
    }

    private static void draw(RenderHandEvent event, LocalPlayer player, boolean right, Vector3f hand, Vector3f from) {
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance()
                .getEntityRenderDispatcher().getRenderer(player);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(hand.x, hand.y, hand.z);
        Vector3f direction = new Vector3f(hand).sub(from).normalize();
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), direction));
        // move the end of the arm model onto the hand position
        pose.translate(right ? 0.375 : -0.375, -0.75, 0.0);
        if (right) {
            renderer.renderRightHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        } else {
            renderer.renderLeftHand(pose, event.getMultiBufferSource(), event.getPackedLight(), player);
        }
        pose.popPose();
    }
}
