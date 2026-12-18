package com.goetyrevelation.item.spell;

import com.Polarice3.Goety.common.magic.EverChargeSpell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.api.magic.SpellType;
import com.goetyrevelation.entity.ModEntityTypes;
import com.goetyrevelation.entity.RevelationCageEntity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 启示法器法术（原作 RevelationSpell）：持续施法时在自身周围生成炼狱结界。
 */
public class RevelationSpell extends EverChargeSpell {

    @Override
    public int defaultSoulCost() {
        return 4500;
    }

    @Override
    public int Cooldown() {
        return 120;
    }

    @Override
    public SpellType getSpellType() {
        return SpellType.NETHER;
    }

    @Override
    public List<ResourceKey<Enchantment>> acceptedEnchantments() {
        return List.of();
    }

    @Override
    public void useSpell(ServerLevel level, LivingEntity living, ItemStack staff, int castTime, SpellStat stat) {
        if (!(living instanceof Player player)) {
            return;
        }
        boolean exists = !level.getEntitiesOfClass(RevelationCageEntity.class,
                new AABB(player.blockPosition()).inflate(0.5),
                cage -> cage.getOwner() == player).isEmpty();
        if (!exists) {
            RevelationCageEntity cage = new RevelationCageEntity(
                    ModEntityTypes.REVELATION_CAGE.get(), level);
            cage.setOwner(player);
            cage.updatePositionAndRotation(player);
            level.addFreshEntity(cage);
        }
    }

    @Override
    public void stopSpell(ServerLevel level, LivingEntity living, ItemStack cast, ItemStack staff,
                          int castTime, SpellStat stat) {
        for (RevelationCageEntity cage : level.getEntitiesOfClass(RevelationCageEntity.class,
                new AABB(living.blockPosition()).inflate(0.5),
                entity -> entity.getOwner() == living)) {
            cage.endSpell();
        }
    }
}
