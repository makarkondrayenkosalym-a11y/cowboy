package ru.makarkondrayenkosalym.cowboy.client.model;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.item.CowboyHatItem;

import java.util.EnumMap;
import java.util.Map;

public class CowboyHatModel extends HumanoidModel<LivingEntity> {
    private static final Map<CowboyHatItem.Style, CowboyHatModel> MODELS =
            new EnumMap<>(CowboyHatItem.Style.class);

    private CowboyHatModel(ModelPart root) {
        super(root);
    }

    public static ModelLayerLocation layerLocation(CowboyHatItem.Style style) {
        return new ModelLayerLocation(
                new ResourceLocation(WildWestMod.MOD_ID, "cowboy_hat_" + style.id()), "main");
    }

    public static CowboyHatModel getInstance(CowboyHatItem.Style style) {
        return MODELS.computeIfAbsent(style, key -> new CowboyHatModel(
                Minecraft.getInstance().getEntityModels().bakeLayer(layerLocation(key))));
    }

    public static LayerDefinition createBodyLayer(CowboyHatItem.Style style) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);

        // The brim is intentionally broad and slightly overlaps the crown, like a classic western hat.
        head.addOrReplaceChild("brim",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-7.0F, -9.0F, -7.0F, 14.0F, 1.0F, 14.0F),
                PartPose.ZERO);

        float crownTop = switch (style) {
            case PROSPECTOR -> -12.0F;
            case MORGAN -> -14.0F;
            case SHERIFF -> -13.0F;
        };
        float crownHeight = switch (style) {
            case PROSPECTOR -> 3.0F;
            case MORGAN -> 5.0F;
            case SHERIFF -> 4.0F;
        };

        head.addOrReplaceChild("crown",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-4.0F, crownTop, -4.0F, 8.0F, crownHeight, 8.0F),
                PartPose.ZERO);

        // Exact 8x1x8 dimensions keep the UV island inside the 64x32 armour texture.
        head.addOrReplaceChild("band",
                CubeListBuilder.create().texOffs(32, 16)
                        .addBox(-4.0F, -10.0F, -4.0F, 8.0F, 1.0F, 8.0F),
                PartPose.ZERO);

        if (style == CowboyHatItem.Style.SHERIFF) {
            head.addOrReplaceChild("sheriff_badge",
                    CubeListBuilder.create().texOffs(56, 0)
                            .addBox(-1.5F, -11.4F, -4.55F, 3.0F, 3.0F, 0.8F),
                    PartPose.ZERO);
        }

        // HumanoidModel expects all of the standard part names, even though only the head is rendered.
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 32);
    }
}
