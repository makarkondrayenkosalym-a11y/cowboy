package ru.makarkondrayenkosalym.cowboy.client.renderer.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.client.model.CowboyHatModel;
import ru.makarkondrayenkosalym.cowboy.entity.BanditEntity;
import ru.makarkondrayenkosalym.cowboy.item.CowboyHatItem;

public class BanditHatLayer extends RenderLayer<BanditEntity, IllagerModel<BanditEntity>> {
    public BanditHatLayer(RenderLayerParent<BanditEntity, IllagerModel<BanditEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       BanditEntity bandit, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack headItem = bandit.getItemBySlot(EquipmentSlot.HEAD);
        if (!(headItem.getItem() instanceof CowboyHatItem hatItem)) {
            return;
        }

        CowboyHatModel hatModel = CowboyHatModel.getInstance(hatItem.getStyle());
        hatModel.setAllVisible(false);
        hatModel.head.copyFrom(getParentModel().getHead());
        hatModel.head.visible = true;

        ResourceLocation texture = new ResourceLocation(
                WildWestMod.MOD_ID,
                "textures/models/armor/" + hatItem.getStyle().id() + "_layer_1.png");

        hatModel.head.render(
                poseStack,
                buffer.getBuffer(RenderType.entityCutout(texture)),
                packedLight,
                OverlayTexture.NO_OVERLAY);
    }
}
