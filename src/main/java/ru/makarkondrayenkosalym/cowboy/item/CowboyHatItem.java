package ru.makarkondrayenkosalym.cowboy.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import ru.makarkondrayenkosalym.cowboy.WildWestMod;
import ru.makarkondrayenkosalym.cowboy.client.model.CowboyHatModel;

import java.util.List;
import java.util.function.Consumer;

public class CowboyHatItem extends ArmorItem {
    private final Style style;

    public CowboyHatItem(Style style) {
        super(ArmorMaterials.LEATHER, ArmorItem.Type.HELMET, new Properties().stacksTo(1));
        this.style = style;
    }

    public Style getStyle() {
        return style;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return WildWestMod.MOD_ID + ":textures/models/armor/" + style.id + "_layer_1.png";
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.cowboy." + style.id)
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public net.minecraft.client.model.HumanoidModel<?> getHumanoidArmorModel(
                    LivingEntity entity,
                    ItemStack stack,
                    EquipmentSlot slot,
                    net.minecraft.client.model.HumanoidModel<?> original) {
                CowboyHatModel model = CowboyHatModel.getInstance();
                model.head.copyFrom(original.head);
                model.setAllVisible(false);
                model.head.visible = true;
                model.hat.visible = false;
                return model;
            }
        });
    }

    public enum Style {
        PROSPECTOR("prospector"),
        MORGAN("morgan"),
        SHERIFF("sheriff");

        private final String id;

        Style(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }
    }
}
