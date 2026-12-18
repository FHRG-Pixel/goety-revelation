package com.goetyrevelation.potion;

import com.Polarice3.Goety.common.items.ModItems;
import com.goetyrevelation.GoetyRevelation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

/**
 * 反制法术药水的酿造配方（等价于原作 ModPotions#registerMix）。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID)
public final class PotionEvents {

    private PotionEvents() {
    }

    @SubscribeEvent
    public static void onRegisterBrewingRecipes(RegisterBrewingRecipesEvent event) {
        PotionBrewing.Builder builder = event.getBuilder();
        builder.addMix(Potions.AWKWARD, ModItems.EMPTY_FOCUS.get(), ModPotions.COUNTERSPELL);
        builder.addMix(ModPotions.COUNTERSPELL, Items.REDSTONE, ModPotions.LONG_COUNTERSPELL);
        builder.addMix(ModPotions.COUNTERSPELL, Items.GLOWSTONE_DUST, ModPotions.STRONG_COUNTERSPELL);
    }
}
