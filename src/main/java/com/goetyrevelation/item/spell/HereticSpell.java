package com.goetyrevelation.item.spell;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.entities.ally.illager.cultist.HereticServant;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.MobUtil;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * 异端聚魔法器：召唤下界教团成员为你而战。
 * <p>
 * 参数沿用原作配置默认值：灵魂消耗 60、吟唱 120 tick、冷却 300 tick。
 */
public class HereticSpell implements ISpell {

    private static final ResourceLocation HERETIC_SERVANT_ID =
            ResourceLocation.fromNamespaceAndPath("goety", "heretic_servant");

    @Override
    public int defaultSoulCost() {
        return 60;
    }

    @Override
    public int defaultCastDuration() {
        return 120;
    }

    @Override
    public int defaultSpellCooldown() {
        return 300;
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
    public void SpellResult(ServerLevel level, LivingEntity caster, ItemStack stack, SpellStat stat) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(HERETIC_SERVANT_ID);
        int count = 2 + level.random.nextInt(2);
        BlockPos center = caster.blockPosition();
        for (int i = 0; i < count; i++) {
            if (!(type.create(level) instanceof HereticServant servant)) {
                continue;
            }
            BlockPos pos = center.offset(level.random.nextInt(7) - 3, 0, level.random.nextInt(7) - 3);
            servant.setTrueOwner(caster);
            servant.setLimitedLife(MobUtil.getSummonLifespan(level));
            servant.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    level.random.nextFloat() * 360.0F, 0.0F);
            servant.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null);
            LivingEntity target = caster.getLastHurtMob();
            if (target != null && target.isAlive()) {
                servant.setTarget(target);
            }
            level.addFreshEntity(servant);
        }
        level.playSound(null, center, SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
