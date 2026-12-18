package com.goetyrevelation;

import com.goetyrevelation.structure.ModStructurePieceTypes;
import com.goetyrevelation.structure.ModStructurePlacementTypes;
import com.goetyrevelation.structure.ModStructureTypes;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

/**
 * 诡厄巫法：启示录 - 模组主类
 * <p>
 * 基于 Goety (诡厄巫法) 的启示录扩展移植，
 * 为 Minecraft 1.21.1 + NeoForge 提供启示录专属内容。
 */
@Mod(GoetyRevelation.MOD_ID)
public class GoetyRevelation {

    public static final String MOD_ID = "goetyrevelation";

    /**
     * 内容数据（结构与战利品表）沿用原作命名空间，方便直接复用模板路径与存档数据。
     */
    public static final String DATA_NAMESPACE = "goety_revelation";

    public static final Logger LOGGER = LogUtils.getLogger();

    public GoetyRevelation(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(com.goetyrevelation.config.EntityConfig::onConfigLoad);
        // 使徒刷怪蛋注入 Goety「仆从」创造页（等价原作 ModCreativeTabMixin；该事件在 MOD 总线）
        modEventBus.addListener(com.goetyrevelation.ModCreativeTabs::onBuildTabContents);
        modEventBus.addListener(this::registerIngredientTypes);
        modEventBus.addListener(this::registerEntityAttributes);
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(com.goetyrevelation.attribute.ModAttributes::modifyEntityAttributes);

        modContainer.registerConfig(
                net.neoforged.fml.config.ModConfig.Type.COMMON,
                com.goetyrevelation.config.ApollyonConfig.SPEC,
                "goety_revelation-common.toml");
        modContainer.registerConfig(
                net.neoforged.fml.config.ModConfig.Type.COMMON,
                com.goetyrevelation.config.RuneReactorConfig.SPEC,
                "goety_revelation-rune_reactor-common.toml");
        modContainer.registerConfig(
                net.neoforged.fml.config.ModConfig.Type.COMMON,
                com.goetyrevelation.config.BowConfig.SPEC,
                "goety_revelation-bow-common.toml");
        modContainer.registerConfig(
                net.neoforged.fml.config.ModConfig.Type.COMMON,
                com.goetyrevelation.config.EntityConfig.SPEC,
                "goety_revelation-entity-common.toml");
        modContainer.registerConfig(
                net.neoforged.fml.config.ModConfig.Type.CLIENT,
                com.goetyrevelation.config.ClientConfig.SPEC,
                "goety_revelation-client.toml");

        RevelationItems.ITEMS.register(modEventBus);
        RevelationLegacyItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        com.goetyrevelation.item.ModArmorMaterials.ARMOR_MATERIALS.register(modEventBus);
        com.goetyrevelation.item.ModDataComponents.DATA_COMPONENTS.register(modEventBus);
        com.goetyrevelation.effect.ModEffects.EFFECTS.register(modEventBus);
        com.goetyrevelation.attribute.ModAttributes.ATTRIBUTES.register(modEventBus);
        com.goetyrevelation.loot.ModLootEntries.ENTRIES.register(modEventBus);
        com.goetyrevelation.loot.ModLootEntries.FUNCTIONS.register(modEventBus);
        com.goetyrevelation.loot.SpecialLootEntityModifier.SERIALIZERS.register(modEventBus);
        com.goetyrevelation.advancement.ModCriteriaTriggers.TRIGGER_TYPES.register(modEventBus);
        com.goetyrevelation.recipe.ModRecipes.SERIALIZERS.register(modEventBus);
        com.goetyrevelation.potion.ModPotions.POTIONS.register(modEventBus);
        com.goetyrevelation.entity.ModEntityTypes.ENTITY_TYPES.register(modEventBus);
        com.goetyrevelation.block.ModBlocks.BLOCKS.register(modEventBus);
        com.goetyrevelation.block.ModBlocks.ITEMS.register(modEventBus);
        com.goetyrevelation.block.ModBlocks.BLOCK_ENTITIES.register(modEventBus);
        modEventBus.addListener(com.goetyrevelation.network.ModNetwork::register);
        // 黑暗锭锻造锤交互：Tetra 的右键交互在被方块自身处理前就被拦截，需在通用总线监听
        if (net.neoforged.fml.ModList.get().isLoaded("tetra")) {
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(
                    com.goetyrevelation.compat.tetra.DarkIngotHammerHandler.class);
            // Tetra 自定义效果（弑神/流逝/神秘之刃/虚空回响），soul_repair 由 mixin 挂接
            com.goetyrevelation.compat.tetra.TetraEffects.init();
            // 客户端统计条/tooltip：等 Minecraft 字体就绪后在首个客户端 tick 注册，服务端不会加载该类
            if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                        com.goetyrevelation.compat.tetra.client.TetraClientEffects::onClientTick);
            }
        }
        com.goetyrevelation.sound.ModSounds.SOUNDS.register(modEventBus);
        com.goetyrevelation.particle.ModParticleTypes.PARTICLES.register(modEventBus);
        ModStructureTypes.STRUCTURE_TYPES.register(modEventBus);
        ModStructurePieceTypes.STRUCTURE_PIECE_TYPES.register(modEventBus);
        ModStructurePlacementTypes.STRUCTURE_PLACEMENT_TYPES.register(modEventBus);

        // 终末仪式类型（craftType = the_end）：需在末地陈列四枚封印之物
        com.Polarice3.Goety.api.ritual.RitualType.addRitualType(
                com.goetyrevelation.ritual.TheEndRitualType.NAME,
                new com.goetyrevelation.ritual.TheEndRitualType());
        // 原版 master_forge 类型的兼容别名（Goety 3.2.1 已移除该内置类型）
        com.Polarice3.Goety.api.ritual.RitualType.addRitualType(
                com.goetyrevelation.ritual.MasterForgeRitualType.NAME,
                new com.goetyrevelation.ritual.MasterForgeRitualType());
        // 原作 te_magic 类型（委托 goety 内置 magic），永恒怀表与四个神秘碎片配方使用
        com.Polarice3.Goety.api.ritual.RitualType.addRitualType(
                com.goetyrevelation.ritual.TeMagicRitualType.NAME,
                new com.goetyrevelation.ritual.TeMagicRitualType());
        // 原作 simple 类型（无结构门槛，图标为永恒路标）
        com.Polarice3.Goety.api.ritual.RitualType.addRitualType(
                com.goetyrevelation.ritual.SimpleRitualType.NAME,
                new com.goetyrevelation.ritual.SimpleRitualType());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.AMULET_OF_SLIME.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.AMULET_OF_SLIME.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.GOLD_FEATHER.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.GOLD_FEATHER.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.SOUL_OF_OBSIDIAN.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.SOUL_OF_OBSIDIAN.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.ICE_CHARM.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.ICE_CHARM.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.APOLLYON_HAT.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.APOLLYON_HAT.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.APOLLYON_ROBE.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.APOLLYON_ROBE.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.ASCENSION_HALO.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.ASCENSION_HALO.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.BROKEN_HALO.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.BROKEN_HALO.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.DIMENSIONAL_WILL.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.DIMENSIONAL_WILL.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.ETERNAL_WATCH.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.ETERNAL_WATCH.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.THE_NEEDLE.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.THE_NEEDLE.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.BLESSING_SCROLL.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.BLESSING_SCROLL.get());
            top.theillusivec4.curios.api.CuriosApi.registerCurio(
                    RevelationLegacyItems.HALO_OF_THE_END.get(),
                    (top.theillusivec4.curios.api.type.capability.ICurioItem) RevelationLegacyItems.HALO_OF_THE_END.get());
            // 注册启示录自定义研究：eden（伊甸卷轴）、lord（神锻卷轴）
            com.Polarice3.Goety.common.research.ResearchList.registerResearch(
                    com.goetyrevelation.item.EdenScrollItem.EDEN.getId(),
                    com.goetyrevelation.item.EdenScrollItem.EDEN);
            com.Polarice3.Goety.common.research.ResearchList.registerResearch(
                    com.goetyrevelation.item.GodForgingScrollItem.GOD_FORGING.getId(),
                    com.goetyrevelation.item.GodForgingScrollItem.GOD_FORGING);
        });
        LOGGER.info("=== Goety Revelation v0.1.0 (NeoForge) Loaded ===");
        LOGGER.info("依赖 Goety 主模组的 API 进行扩展移植...");
    }

    /**
     * 注册自定义配方原料类型 {@code goety_revelation:puzzle}。
     * <p>
     * 用于四个神秘碎片仪式配方：只匹配本世界为该封印抽取到的物品，
     * 从而按封印固定产出对应外观的碎片。
     */
    private void registerIngredientTypes(final net.neoforged.neoforge.registries.RegisterEvent event) {
        event.register(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.INGREDIENT_TYPES,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(DATA_NAMESPACE, "puzzle"),
                () -> com.goetyrevelation.puzzle.PuzzleIngredient.TYPE);
        event.register(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.INGREDIENT_TYPES,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(DATA_NAMESPACE, "mystery_fragment"),
                () -> com.goetyrevelation.puzzle.MysteryFragmentIngredient.TYPE);
        event.register(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.INGREDIENT_TYPES,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(DATA_NAMESPACE, "te_craft"),
                () -> com.goetyrevelation.puzzle.TerminalCraftIngredient.TYPE);
    }

    /** 注册自定义实体属性。 */
    private void registerEntityAttributes(final net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent event) {
        event.put(com.goetyrevelation.entity.ModEntityTypes.PHANTOM_SERVANT.get(),
                com.goetyrevelation.entity.PhantomServant.setCustomAttributes().build());
        event.put(com.goetyrevelation.entity.ModEntityTypes.WITHER_SERVANT.get(),
                net.minecraft.world.entity.boss.wither.WitherBoss.createAttributes().build());
        event.put(com.goetyrevelation.entity.ModEntityTypes.ICE_HERMIT.get(),
                com.goetyrevelation.entity.IceHermitEntity.createAttributes().build());
        event.put(com.goetyrevelation.entity.ModEntityTypes.HERMIT_GLACIAL_WALL.get(),
                com.Polarice3.Goety.common.entities.neutral.GlacialWall.setCustomAttributes().build());
        event.put(com.goetyrevelation.entity.ModEntityTypes.APOSTLE_SERVANT.get(),
                com.goetyrevelation.entity.ApostleServant.setCustomAttributes().build());
        event.put(com.goetyrevelation.entity.ModEntityTypes.REACTOR_CASTER.get(),
                com.goetyrevelation.entity.ReactorCaster.createAttributes().build());
        event.put(com.goetyrevelation.entity.ModEntityTypes.SHADOW_PLAYER.get(),
                com.goetyrevelation.entity.ShadowPlayerEntity.createAttributes().build());
    }

    /**
     * 为自定义法杖补注册 Goety 的灵魂/法器容器能力。
     * <p>
     * Goety 只在 {@code ModCapabilityEvents} 中给自家法杖注册
     * {@code Capabilities.ItemHandler.ITEM}（{@link com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler}），
     * 法杖在 {@code inventoryTick} 里读取焦点槽时如果找不到该能力会直接抛异常。
     */
    private void registerCapabilities(final net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerItem(
                net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.ITEM,
                (stack, context) -> new com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler(stack),
                RevelationLegacyItems.FROSTBLOOM_STAFF.get(),
                RevelationLegacyItems.APOLLYON_STAFF.get());
    }
}
