package com.goetyrevelation.entity;

import com.goetyrevelation.GoetyRevelation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 启示录实体注册表。
 */
public final class ModEntityTypes {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, GoetyRevelation.DATA_NAMESPACE);

    /** 阿波利昂召唤动画 */
    public static final DeferredHolder<EntityType<?>, EntityType<SummonApollyonEntity>> SUMMON_APOLLYON =
            ENTITY_TYPES.register("summon_apollyon", () -> EntityType.Builder
                    .of(SummonApollyonEntity::new, MobCategory.MISC)
                    .sized(2.0F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "summon_apollyon").toString()));

    /** 魅影仆从（阿波利昂召唤的飞行仆从） */
    public static final DeferredHolder<EntityType<?>, EntityType<PhantomServant>> PHANTOM_SERVANT =
            ENTITY_TYPES.register("phantom_servant", () -> EntityType.Builder
                    .of(PhantomServant::new, MobCategory.MONSTER)
                    .sized(0.9F, 0.5F)
                    .clientTrackingRange(8)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "phantom_servant").toString()));

    /** 凋灵仆从（光环持有者死亡时召唤） */
    public static final DeferredHolder<EntityType<?>, EntityType<WitherServant>> WITHER_SERVANT =
            ENTITY_TYPES.register("wither_servant", () -> EntityType.Builder
                    .of(WitherServant::new, MobCategory.MONSTER)
                    .sized(0.9F, 3.5F)
                    .clientTrackingRange(8)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "wither_servant").toString()));

    /** 冰霜隐士（霜原竞技场 BOSS） */
    public static final DeferredHolder<EntityType<?>, EntityType<IceHermitEntity>> ICE_HERMIT =
            ENTITY_TYPES.register("ice_hermit", () -> EntityType.Builder
                    .of(IceHermitEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .fireImmune()
                    .clientTrackingRange(8)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "ice_hermit").toString()));

    /** 使徒仆从（继承 Goety 使徒 AI 的仆从） */
    public static final DeferredHolder<EntityType<?>, EntityType<ApostleServant>> APOSTLE_SERVANT =
            ENTITY_TYPES.register("apostle_servant", () -> EntityType.Builder
                    .of(ApostleServant::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "apostle_servant").toString()));

    /** 冰霜隐士的冰刺投射物 */
    public static final DeferredHolder<EntityType<?>, EntityType<HermitIceSpike>> HERMIT_ICE_SPIKE =
            ENTITY_TYPES.register("hermit_ice_spike", () -> EntityType.Builder
                    .<HermitIceSpike>of(HermitIceSpike::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "hermit_ice_spike").toString()));

    /** 冰霜隐士的冰川之墙（复用 Goety 的蓝冰碑体基类） */
    public static final DeferredHolder<EntityType<?>, EntityType<HermitGlacialWall>> HERMIT_GLACIAL_WALL =
            ENTITY_TYPES.register("hermit_glacial_wall", () -> EntityType.Builder
                    .of(HermitGlacialWall::new, MobCategory.MONSTER)
                    .sized(1.0F, 3.1F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "hermit_glacial_wall").toString()));

    /** 冰霜隐士的冰风暴（复用 Goety 的 IceStorm 基类与渲染） */
    public static final DeferredHolder<EntityType<?>, EntityType<HermitIceStorm>> HERMIT_ICE_STORM =
            ENTITY_TYPES.register("hermit_ice_storm", () -> EntityType.Builder
                    .of(HermitIceStorm::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "hermit_ice_storm").toString()));

    /** 冰霜隐士的冰雨云（悬浮在目标上空降下冰霰） */
    public static final DeferredHolder<EntityType<?>, EntityType<HermitHailCloud>> HERMIT_HAIL_CLOUD =
            ENTITY_TYPES.register("hermit_hail_cloud", () -> EntityType.Builder
                    .of(HermitHailCloud::new, MobCategory.MISC)
                    .fireImmune()
                    .sized(2.0F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "hermit_hail_cloud").toString()));

    /** 冰霜隐士的冰光束（竖直冰柱，预热后造成菱形截面伤害） */
    public static final DeferredHolder<EntityType<?>, EntityType<HermitIceBeam>> HERMIT_ICE_BEAM =
            ENTITY_TYPES.register("hermit_ice_beam", () -> EntityType.Builder
                    .of(HermitIceBeam::new, MobCategory.MISC)
                    .sized(1.5F, 4.0F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "hermit_ice_beam").toString()));

    /** 末影启示法器的炼狱结界（环绕施法者的持续伤害域） */
    public static final DeferredHolder<EntityType<?>, EntityType<RevelationCageEntity>> REVELATION_CAGE =
            ENTITY_TYPES.register("revelation_cage", () -> EntityType.Builder
                    .of(RevelationCageEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "revelation_cage").toString()));

    /** 冰霜隐士冰光束的预警线 */
    public static final DeferredHolder<EntityType<?>, EntityType<HermitIceBeamWarning>> HERMIT_ICE_BEAM_WARNING =
            ENTITY_TYPES.register("hermit_ice_beam_warning", () -> EntityType.Builder
                    .of(HermitIceBeamWarning::new, MobCategory.MISC)
                    .sized(1.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "hermit_ice_beam_warning").toString()));

    /** 符文反应堆的隐形施法者 */
    public static final DeferredHolder<EntityType<?>, EntityType<ReactorCaster>> REACTOR_CASTER =
            ENTITY_TYPES.register("reactor_caster", () -> EntityType.Builder
                    .of(ReactorCaster::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "reactor_caster").toString()));

    /** 冰霜隐士的冰锥（悬停追踪后砸落，复用 Goety IceChunk 模型与渲染） */
    public static final DeferredHolder<EntityType<?>, EntityType<HermitIceChunk>> HERMIT_ICE_CHUNK =
            ENTITY_TYPES.register("hermit_ice_chunk", () -> EntityType.Builder
                    .of(HermitIceChunk::new, MobCategory.MISC)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "hermit_ice_chunk").toString()));

    /** 展示用掉落物（时停等场合冻结物品） */
    public static final DeferredHolder<EntityType<?>, EntityType<FakeItemEntity>> FAKE_ITEM_ENTITY =
            ENTITY_TYPES.register("fake_item_entity", () -> EntityType.Builder
                    .<FakeItemEntity>of(FakeItemEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(16)
                    .updateInterval(20)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "fake_item_entity").toString()));

    /** 符文反应堆传送标记 */
    public static final DeferredHolder<EntityType<?>, EntityType<TeleportEntity>> TELEPORT_ENTITY =
            ENTITY_TYPES.register("teleport_entity", () -> EntityType.Builder
                    .<TeleportEntity>of(TeleportEntity::new, MobCategory.MISC)
                    .sized(0.001F, 0.001F)
                    .clientTrackingRange(32)
                    .updateInterval(2)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "teleport_entity").toString()));

    /** 终末狱火（终末之环持有者打出的狱火，压缩目标无敌帧） */
    public static final DeferredHolder<EntityType<?>, EntityType<TheEndHellfire>> THE_END_HELLFIRE =
            ENTITY_TYPES.register("the_end_hellfire", () -> EntityType.Builder
                    .<TheEndHellfire>of(TheEndHellfire::new, MobCategory.MISC)
                    .sized(0.8F, 1.0F)
                    .clientTrackingRange(10)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "the_end_hellfire").toString()));

    /** 寂灭光束虚拟实体（只负责在客户端铺粒子） */
    public static final DeferredHolder<EntityType<?>, EntityType<QuietusVirtualEntity>> QUIETUS_VIRTUAL_ENTITY =
            ENTITY_TYPES.register("quietus_virtual_entity", () -> EntityType.Builder
                    .<QuietusVirtualEntity>of(QuietusVirtualEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(64)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "quietus_virtual_entity").toString()));

    /** 方块震动虚影（终末仪式时祭坛/基座的震动表现） */
    public static final DeferredHolder<EntityType<?>, EntityType<BlockShakingEntity>> BLOCK_SHAKING_ENTITY =
            ENTITY_TYPES.register("block_shaking_entity", () -> EntityType.Builder
                    .<BlockShakingEntity>of(BlockShakingEntity::new, MobCategory.MISC)
                    .sized(0.001F, 0.001F)
                    .clientTrackingRange(6)
                    .updateInterval(2)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "block_shaking_entity").toString()));

    /** 星辰之矢（终末之环强化凋灵骷髅法术的追踪弹） */
    public static final DeferredHolder<EntityType<?>, EntityType<StarArrowEntity>> STAR_ARROW =
            ENTITY_TYPES.register("star_arrow", () -> EntityType.Builder
                    .<StarArrowEntity>of(StarArrowEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .clientTrackingRange(40)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "star_arrow").toString()));

    /** 冈格尼尔的投掷长枪 */
    public static final DeferredHolder<EntityType<?>, EntityType<GungnirSpearEntity>> GUNGNIR_SPEAR =
            ENTITY_TYPES.register("gungnir_spear", () -> EntityType.Builder
                    .<GungnirSpearEntity>of(GungnirSpearEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(20)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "gungnir_spear").toString()));

    /** 末影守卫剑的残影（绑定玩家姿势的静态快照） */
    public static final DeferredHolder<EntityType<?>, EntityType<ShadowPlayerEntity>> SHADOW_PLAYER =
            ENTITY_TYPES.register("shadow_player", () -> EntityType.Builder
                    .<ShadowPlayerEntity>of(ShadowPlayerEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.875F)
                    .clientTrackingRange(8)
                    .build(ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE, "shadow_player").toString()));

    private ModEntityTypes() {
    }
}
