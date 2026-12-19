package com.goetyrevelation.client;

import com.Polarice3.Goety.client.render.SummonApostleRenderer;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.entity.ModEntityTypes;
import com.goetyrevelation.entity.SummonApollyonEntity;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/**
 * 客户端注册：模型层、实体渲染器、玩家光环渲染层。
 */
@EventBusSubscriber(modid = GoetyRevelation.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    /** 覆盖下界天气渲染，接管血雨。 */
    @SubscribeEvent
    public static void registerDimensionEffects(
            net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent event) {
        event.register(net.minecraft.world.level.dimension.BuiltinDimensionTypes.NETHER_EFFECTS,
                new ScarletRainEffects());
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModLayerAndModels.PHANTOM_SERVANT_MODEL,
                com.goetyrevelation.client.model.PhantomServantModel::createBodyLayer);
        event.registerLayerDefinition(ModLayerAndModels.WITHER_SERVANT_MODEL,
                com.goetyrevelation.client.model.WitherServantModel::createBodyLayer);
        event.registerLayerDefinition(ModLayerAndModels.PLAYER_HEAD_MODEL,
                () -> com.goetyrevelation.client.model.PlayerHaloModel.createBodyLayer(CubeDeformation.NONE));
        event.registerLayerDefinition(com.goetyrevelation.client.model.IceHermitModel.LAYER_LOCATION,
                com.goetyrevelation.client.model.IceHermitModel::createBodyLayer);
        event.registerLayerDefinition(com.goetyrevelation.client.model.KeeperSwordItemModel.LAYER_LOCATION,
                com.goetyrevelation.client.model.KeeperSwordItemModel::createBodyLayer);
        // 天启护甲：自定义 3D 几何的空骨部层（几何数据在 ApocalyptiumArmorGeometry）
        event.registerLayerDefinition(com.goetyrevelation.client.model.armor.ApocalyptiumArmorModel.LAYER,
                com.goetyrevelation.client.model.armor.ApocalyptiumArmorModel::createLayer);
        // 蜘蛛 / 蜘蛛暗法师护甲：原作的自定义 128×128 人形层
        event.registerLayerDefinition(com.goetyrevelation.client.model.armor.SpiderArmorModel.LAYER,
                com.goetyrevelation.client.model.armor.SpiderArmorModel::createBodyLayer);
        event.registerLayerDefinition(com.goetyrevelation.client.model.armor.SpiderDarkmageArmorModel.LAYER,
                com.goetyrevelation.client.model.armor.SpiderDarkmageArmorModel::createBodyLayer);
        // 幽魂暗法师头盔：原作 64×64 帽子模型（仅 HEAD 槽，其余槽位走原版分层贴图）
        event.registerLayerDefinition(com.goetyrevelation.client.model.armor.SpectreDarkmageHatModel.LAYER,
                com.goetyrevelation.client.model.armor.SpectreDarkmageHatModel::createHatLayer);
        event.registerLayerDefinition(com.goetyrevelation.client.model.armor.SpectreDarkmageHatModel.LAYER_VILLAGER,
                com.goetyrevelation.client.model.armor.SpectreDarkmageHatModel::createHatLayer);
        // 亚波伦帽 / 袍：原作 Curios 佩戴模型
        event.registerLayerDefinition(com.goetyrevelation.client.model.curio.ApollyonHatModel.LAYER,
                com.goetyrevelation.client.model.curio.ApollyonHatModel::createBodyLayer);
        event.registerLayerDefinition(com.goetyrevelation.client.model.curio.ApollyonRobeModel.LAYER,
                com.goetyrevelation.client.model.curio.ApollyonRobeModel::createBodyLayer);
        // 传送标记：原作的单骨部 3D 模型
        event.registerLayerDefinition(com.goetyrevelation.client.model.entity.TeleportEntityModel.LAYER,
                com.goetyrevelation.client.model.entity.TeleportEntityModel::createBodyLayer);
        // 终末之环：原作的 5 骨部光环模型（64×64）
        event.registerLayerDefinition(com.goetyrevelation.client.model.entity.OdamaneHaloModel.LAYER,
                com.goetyrevelation.client.model.entity.OdamaneHaloModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.PHANTOM_SERVANT.get(),
                com.goetyrevelation.client.render.PhantomServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.WITHER_SERVANT.get(),
                com.goetyrevelation.client.render.WitherServantRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SUMMON_APOLLYON.get(), new SummonRendererProvider());
        event.registerEntityRenderer(ModEntityTypes.ICE_HERMIT.get(),
                com.goetyrevelation.client.render.IceHermitRenderer::new);
        // 使徒仆从复用 Goety 的使徒渲染器（实体是其子类，运行期类型安全）
        @SuppressWarnings("unchecked")
        EntityRendererProvider<com.goetyrevelation.entity.ApostleServant> apostleServantRenderer =
                new EntityRendererProvider<>() {
                    @Override
                    public EntityRenderer<com.goetyrevelation.entity.ApostleServant> create(
                            EntityRendererProvider.Context context) {
                        return (EntityRenderer<com.goetyrevelation.entity.ApostleServant>)
                                (EntityRenderer<?>) new com.Polarice3.Goety.client.render.ApostleRenderer(context);
                    }
                };
        event.registerEntityRenderer(ModEntityTypes.APOSTLE_SERVANT.get(), apostleServantRenderer);
        // 符文反应堆：方块实体渲染插入的法杖等物品
        event.registerBlockEntityRenderer(
                com.goetyrevelation.block.ModBlocks.RUNE_REACTOR_ENTITY.get(),
                com.goetyrevelation.client.render.RuneReactorRenderer::new);
        // 符文反应堆的隐形施法者不需要渲染
        event.registerEntityRenderer(ModEntityTypes.REACTOR_CASTER.get(),
                context -> new net.minecraft.client.renderer.entity.NoopRenderer<>(context));
        event.registerEntityRenderer(ModEntityTypes.HERMIT_ICE_SPIKE.get(),
                context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context));
        // 冰墙：Goety 蓝冰碑体 + 原作仪式冰柱贴图与锁链
        event.registerEntityRenderer(ModEntityTypes.HERMIT_GLACIAL_WALL.get(),
                com.goetyrevelation.client.render.HermitGlacialWallRenderer::new);
        // 复用 Goety 的冰风暴渲染器
        event.registerEntityRenderer(ModEntityTypes.HERMIT_ICE_STORM.get(), new IceStormRendererProvider());
        // 冰雹云：原作（RevelationFix ClientProxy）注册的就是 Goety 的 TrapRenderer，
        // 它只返回方块图集、不画任何几何，云体完全由 tick 里的云/雨粒子表现；
        // 这里保持同一注册以与原作一致。
        event.registerEntityRenderer(ModEntityTypes.HERMIT_HAIL_CLOUD.get(),
                com.Polarice3.Goety.client.render.TrapRenderer::new);
        // 冰光束：自定义双层冰柱几何；预警线：地面菱形警示环
        event.registerEntityRenderer(ModEntityTypes.HERMIT_ICE_BEAM.get(),
                com.goetyrevelation.client.render.HermitIceBeamRenderer::new);
        // 炼狱结界：旋转的红色半透明正二十面体
        event.registerEntityRenderer(ModEntityTypes.REVELATION_CAGE.get(),
                com.goetyrevelation.client.render.RevelationCageRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.HERMIT_ICE_BEAM_WARNING.get(),
                com.goetyrevelation.client.render.HermitIceBeamWarningRenderer::new);
        // 复用 Goety 的冰锥渲染器（泛型通过桥接适配）
        event.registerEntityRenderer(ModEntityTypes.HERMIT_ICE_CHUNK.get(), new IceChunkRendererProvider());
        // 星辰之矢：发光星芒 + 冲击波光环
        event.registerEntityRenderer(ModEntityTypes.STAR_ARROW.get(),
                com.goetyrevelation.client.render.StarArrowRenderer::new);
        // 终末狱火：复用 Goety 冰花模型 + 32 帧火焰贴图
        event.registerEntityRenderer(ModEntityTypes.THE_END_HELLFIRE.get(),
                com.goetyrevelation.client.render.TheEndHellfireRenderer::new);
        // 寂灭光束：紫白十字光带渲染
        event.registerEntityRenderer(ModEntityTypes.QUIETUS_VIRTUAL_ENTITY.get(),
                com.goetyrevelation.client.render.QuietusBeamRenderer::new);
        // 方块震动虚影：1.1 倍方块模型
        event.registerEntityRenderer(ModEntityTypes.BLOCK_SHAKING_ENTITY.get(),
                com.goetyrevelation.client.render.BlockShakingEntityRenderer::new);
        // 展示用掉落物
        event.registerEntityRenderer(ModEntityTypes.FAKE_ITEM_ENTITY.get(),
                com.goetyrevelation.client.render.FakeItemEntityRenderer::new);
        // 符文反应堆传送标记
        event.registerEntityRenderer(ModEntityTypes.TELEPORT_ENTITY.get(),
                com.goetyrevelation.client.render.TeleportEntityRenderer::new);
        // 末影守卫剑残影
        event.registerEntityRenderer(ModEntityTypes.SHADOW_PLAYER.get(),
                com.goetyrevelation.client.render.ShadowPlayerRenderer::new);
        // 冈格尼尔投掷长枪
        event.registerEntityRenderer(ModEntityTypes.GUNGNIR_SPEAR.get(),
                com.goetyrevelation.client.render.GungnirSpearRenderer::new);
    }

    /** 弓的拉弓模型属性（模型 JSON 中的 pulling/pull overrides 需要此注册）。 */
    @SubscribeEvent
    public static void registerItemProperties(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            net.minecraft.world.item.Item bow = com.goetyrevelation.RevelationLegacyItems.BOW_OF_REVELATION.get();
            net.minecraft.client.renderer.item.ItemProperties.register(bow,
                    net.minecraft.resources.ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem()
                            && entity.getUseItem() == stack ? 1.0F : 0.0F);
            net.minecraft.client.renderer.item.ItemProperties.register(bow,
                    net.minecraft.resources.ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, entity, seed) -> {
                        if (entity == null || entity.getUseItem() != stack) {
                            return 0.0F;
                        }
                        return entity.getTicksUsingItem() / 20.0F;
                    });
            // 装备外观转化状态：模型 JSON 通过 goety_revelation:transformed 谓词切换
            net.minecraft.resources.ResourceLocation transformed =
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                            com.goetyrevelation.GoetyRevelation.DATA_NAMESPACE, "transformed");
            for (net.minecraft.world.item.Item item : com.goetyrevelation.item.EquipmentAppearance.items()) {
                net.minecraft.client.renderer.item.ItemProperties.register(item, transformed,
                        (stack, level, entity, seed) ->
                                com.goetyrevelation.item.EquipmentAppearance.isTransformed(stack) ? 1.0F : 0.0F);
            }
            // Goety 聚晶图标覆盖：佩戴晋升之环并手持下界法杖 / 佩戴终末之环时切到本模组贴图。
            // 模型 JSON 位于 assets/goety/models/item/*_focus*.json，基础图标仍走 Goety 本体。
            net.minecraft.resources.ResourceLocation haloState =
                    net.minecraft.resources.ResourceLocation.withDefaultNamespace("owner_halo_state");
            net.minecraft.resources.ResourceLocation haloOdamane =
                    net.minecraft.resources.ResourceLocation.withDefaultNamespace("owner_halo_odamane");
            net.minecraft.client.renderer.item.ItemPropertyFunction ascension =
                    (stack, level, entity, seed) -> {
                        if (!(entity instanceof net.minecraft.world.entity.player.Player player)) {
                            return 0.0F;
                        }
                        boolean netherStaff = player.getMainHandItem().is(
                                com.Polarice3.Goety.common.items.ModItems.NETHER_STAFF.get())
                                || player.getOffhandItem().is(
                                com.Polarice3.Goety.common.items.ModItems.NETHER_STAFF.get());
                        return com.goetyrevelation.util.ATAHelper.hasHalo(player) && netherStaff ? 1.0F : 0.0F;
                    };
            for (net.minecraft.world.item.Item focus : new net.minecraft.world.item.Item[]{
                    com.Polarice3.Goety.common.items.ModItems.FIREBALL_FOCUS.get(),
                    com.Polarice3.Goety.common.items.ModItems.BARRICADE_FOCUS.get(),
                    com.Polarice3.Goety.common.items.ModItems.CYCLONE_FOCUS.get(),
                    com.Polarice3.Goety.common.items.ModItems.HAIL_FOCUS.get(),
                    com.Polarice3.Goety.common.items.ModItems.SKULL_FOCUS.get(),
                    com.Polarice3.Goety.common.items.ModItems.UPDRAFT_FOCUS.get()}) {
                net.minecraft.client.renderer.item.ItemProperties.register(focus, haloState, ascension);
            }
            net.minecraft.client.renderer.item.ItemProperties.register(
                    com.Polarice3.Goety.common.items.ModItems.WITHER_SKULL_FOCUS.get(),
                    haloOdamane,
                    (stack, level, entity, seed) ->
                            entity instanceof net.minecraft.world.entity.player.Player player
                                    && com.goetyrevelation.util.ATAHelper.hasOdamane(player) ? 1.0F : 0.0F);
        });
        // EpicFight 可选兼容：仅装 mod 时注册骨骼披风与动态碰撞分支
        if (net.neoforged.fml.ModList.get().isLoaded("epicfight")) {
            event.enqueueWork(com.goetyrevelation.client.compat.epicfight.EpicFightArmorCompat::register);
        }
        // 亚波伦帽/袍：Curios 佩戴渲染（Curios 会在 EntityRenderersEvent.AddLayers 时 load）
        event.enqueueWork(() -> {
            top.theillusivec4.curios.api.client.CuriosRendererRegistry.register(
                    com.goetyrevelation.RevelationLegacyItems.APOLLYON_HAT.get(),
                    com.goetyrevelation.client.render.curio.ApollyonHatCurioRenderer::new);
            top.theillusivec4.curios.api.client.CuriosRendererRegistry.register(
                    com.goetyrevelation.RevelationLegacyItems.APOLLYON_ROBE.get(),
                    com.goetyrevelation.client.render.curio.ApollyonRobeCurioRenderer::new);
        });
    }

    /** 天启长弓自定义渲染器所需的附加模型（物品栏图标与手持/拉弓帧）。 */
    @SubscribeEvent
    public static void registerAdditionalModels(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional event) {
        String namespace = com.goetyrevelation.GoetyRevelation.DATA_NAMESPACE;
        for (String path : new String[]{
                "item/bow_of_revelation_icon",
                "item/bow_of_revelation_held",
                "item/bow_of_revelation_pulling_0",
                "item/bow_of_revelation_pulling_1",
                "item/bow_of_revelation_pulling_2",
                "item/bow_of_revelation_pulling_full",
                "item/gungnir_gui",
                "item/gungnir_normal",
                "item/transform/gungnir_gui",
                "item/transform/gungnir_normal",
                "item/ender_keeper_sword_gui"}) {
            event.register(net.minecraft.client.resources.model.ModelResourceLocation.standalone(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(namespace, path)));
        }
    }

    /** 天启长弓的自定义物品渲染器（物品栏竖直图标 / 手持斜置长弓）。 */
    @SubscribeEvent
    public static void registerClientExtensions(
            net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new com.goetyrevelation.client.render.BowOfRevelationItemRenderer();
                }
                return this.renderer;
            }
        }, com.goetyrevelation.RevelationLegacyItems.BOW_OF_REVELATION);
        // 冈格尼尔：物品栏平面图标 + 手持立体长枪（转化形态使用暗色模型）
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new com.goetyrevelation.client.render.GungnirItemRenderer();
                }
                return this.renderer;
            }
        }, com.goetyrevelation.RevelationLegacyItems.GUNGNIR);
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new com.goetyrevelation.client.render.GungnirItemRenderer();
                }
                return this.renderer;
            }
        }, com.goetyrevelation.RevelationLegacyItems.GUNGNIR_TRANSFORMED);
        // 末影守卫剑：物品栏平面图标 + 手持 3D 模型
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            private net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer renderer;

            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new com.goetyrevelation.client.render.KeeperSwordItemRenderer();
                }
                return this.renderer;
            }
        }, com.goetyrevelation.RevelationLegacyItems.ENDER_KEEPER_SWORD);
        // 天启护甲：自定义 3D 几何（头盔/胸甲/护腿/靴共用同一模型与 UV 图集）
        event.registerItem(com.goetyrevelation.client.model.armor.ApocalyptiumArmorClient.INSTANCE,
                com.goetyrevelation.RevelationLegacyItems.APOCALYPTIUM_HELMET,
                com.goetyrevelation.RevelationLegacyItems.APOCALYPTIUM_CHESTPLATE,
                com.goetyrevelation.RevelationLegacyItems.APOCALYPTIUM_LEGGINGS,
                com.goetyrevelation.RevelationLegacyItems.APOCALYPTIUM_BOOTS);
        // 蜘蛛护甲 / 蜘蛛暗法师护甲：自定义 128×128 人形模型
        event.registerItem(com.goetyrevelation.client.model.armor.SpiderArmorClient.SPIDER,
                com.goetyrevelation.RevelationLegacyItems.SPIDER_HELMET,
                com.goetyrevelation.RevelationLegacyItems.SPIDER_CHESTPLATE,
                com.goetyrevelation.RevelationLegacyItems.SPIDER_LEGGINGS,
                com.goetyrevelation.RevelationLegacyItems.SPIDER_BOOTS);
        event.registerItem(com.goetyrevelation.client.model.armor.SpiderArmorClient.DARKMAGE,
                com.goetyrevelation.RevelationLegacyItems.SPIDER_DARKMAGE_HELMET,
                com.goetyrevelation.RevelationLegacyItems.SPIDER_DARKMAGE_CHESTPLATE,
                com.goetyrevelation.RevelationLegacyItems.SPIDER_DARKMAGE_LEGGINGS,
                com.goetyrevelation.RevelationLegacyItems.SPIDER_DARKMAGE_BOOTS);
        // 幽魂暗法师护甲：仅头盔换成自定义 64×64 帽子模型，其余槽位返回 null 走原版分层贴图
        event.registerItem(com.goetyrevelation.client.model.armor.SpectreDarkmageArmorClient.INSTANCE,
                com.goetyrevelation.RevelationLegacyItems.SPECTRE_DARKMAGE_HELMET,
                com.goetyrevelation.RevelationLegacyItems.SPECTRE_DARKMAGE_CHESTPLATE,
                com.goetyrevelation.RevelationLegacyItems.SPECTRE_DARKMAGE_LEGGINGS,
                com.goetyrevelation.RevelationLegacyItems.SPECTRE_DARKMAGE_BOOTS);
    }

    /** 资源重载后丢弃已烘焙的自定义护甲模型。 */
    @SubscribeEvent
    public static void registerReloadListeners(
            net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(
                (net.minecraft.server.packs.resources.ResourceManagerReloadListener) resources -> {
                    com.goetyrevelation.client.model.armor.ApocalyptiumArmorClient.INSTANCE.clearModel();
                    com.goetyrevelation.client.model.armor.SpiderArmorClient.SPIDER.clearModel();
                    com.goetyrevelation.client.model.armor.SpiderArmorClient.DARKMAGE.clearModel();
                    com.goetyrevelation.client.model.armor.SpectreDarkmageArmorClient.INSTANCE.clearModel();
                    com.goetyrevelation.client.render.curio.ApollyonHatCurioRenderer.clearModel();
                    com.goetyrevelation.client.render.curio.ApollyonRobeCurioRenderer.clearModel();
                });
    }

    /** 伊甸卷轴的发光渲染层（GUI 物品槽位）。 */
    @SubscribeEvent
    public static void registerItemDecorations(
            net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent event) {
        event.register(com.goetyrevelation.RevelationLegacyItems.EDEN_SCROLL.get(),
                new com.goetyrevelation.client.render.EdenScrollGlowDecorator());
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(com.goetyrevelation.particle.ModParticleTypes.VALETTEIN_GLOW.get(),
                com.goetyrevelation.client.particle.ValetteinGlowParticle.Provider::new);
        event.registerSpriteSet(com.goetyrevelation.particle.ModParticleTypes.HALO_END_SPARK.get(),
                com.goetyrevelation.client.particle.HaloEndSparkParticle.Provider::new);
        // 冰霜相关粒子（原作 frost_flower / hermit_death_snow / snow_gather / wind_gather）
        event.registerSpriteSet(com.goetyrevelation.particle.ModParticleTypes.FROST_FLOWER.get(),
                com.goetyrevelation.client.particle.FrostFlowerParticle.Provider::new);
        event.registerSpriteSet(com.goetyrevelation.particle.ModParticleTypes.HERMIT_DEATH_SNOW.get(),
                com.goetyrevelation.client.particle.IceHermitDeathSnowParticle.Provider::new);
        event.registerSpriteSet(com.goetyrevelation.particle.ModParticleTypes.SNOW_GATHER.get(),
                com.goetyrevelation.client.particle.FreeSnowGatherParticle.Provider::new);
        event.registerSpriteSet(com.goetyrevelation.particle.ModParticleTypes.WIND_GATHER.get(),
                com.goetyrevelation.client.particle.FreeWindGatherParticle.Provider::new);
    }

    @SubscribeEvent
    public static void addPlayerLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new com.goetyrevelation.client.layer.PlayerHaloLayer<>(renderer, event.getEntityModels()));
                renderer.addLayer(new com.goetyrevelation.client.layer.PlayerInvulLayer<>(renderer,
                        event.getEntityModels(), skin == PlayerSkin.Model.SLIM));
                renderer.addLayer(new com.goetyrevelation.client.layer.OdamaneHaloLayer<>(renderer,
                        event.getEntityModels()));
            }
        }
    }

    /** 复用 Goety 的冰风暴渲染器（泛型通过桥接适配）。 */
    private static final class IceStormRendererProvider
            implements EntityRendererProvider<com.goetyrevelation.entity.HermitIceStorm> {
        @Override
        @SuppressWarnings("unchecked")
        public EntityRenderer<com.goetyrevelation.entity.HermitIceStorm> create(Context context) {
            return (EntityRenderer<com.goetyrevelation.entity.HermitIceStorm>) (EntityRenderer<?>)
                    new com.Polarice3.Goety.client.render.IceStormRenderer(context);
        }
    }

    /** 复用 Goety 的召唤动画渲染器（泛型通过桥接适配）。 */
    private static final class SummonRendererProvider implements EntityRendererProvider<SummonApollyonEntity> {
        @Override
        @SuppressWarnings("unchecked")
        public EntityRenderer<SummonApollyonEntity> create(Context context) {
            return (EntityRenderer<SummonApollyonEntity>) (EntityRenderer<?>) new SummonApostleRenderer(context);
        }
    }

    /** 复用 Goety 的冰锥渲染器（泛型通过桥接适配）。 */
    private static final class IceChunkRendererProvider
            implements EntityRendererProvider<com.goetyrevelation.entity.HermitIceChunk> {
        @Override
        @SuppressWarnings("unchecked")
        public EntityRenderer<com.goetyrevelation.entity.HermitIceChunk> create(Context context) {
            return (EntityRenderer<com.goetyrevelation.entity.HermitIceChunk>) (EntityRenderer<?>)
                    new com.Polarice3.Goety.client.render.IceChunkRenderer(context);
        }
    }
}
