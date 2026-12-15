package ru.makarkondrayenkosalym.cowboy.client.renderer;

import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.client.renderer.layer.BanditHatLayer;
import ru.makarkondrayenkosalym.cowboy.entity.BanditEntity;

public class BanditRenderer extends MobRenderer<BanditEntity, IllagerModel<BanditEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(WildWestMod.MOD_ID, "textures/entity/bandit.png");

    public BanditRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerModel<>(context.bakeLayer(ModelLayers.PILLAGER)), 0.5F);
        this.addLayer(new BanditHatLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(BanditEntity entity) {
        return TEXTURE;
    }
}
