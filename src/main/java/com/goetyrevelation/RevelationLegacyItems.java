package com.goetyrevelation;

import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.goetyrevelation.item.ApocalyptiumArmorItem;
import com.goetyrevelation.item.ApocalyptiumTemplateItem;
import com.goetyrevelation.item.ApollyonHatItem;
import com.goetyrevelation.item.ApollyonRobeItem;
import com.goetyrevelation.item.ApocalyptiumIngotItem;
import com.goetyrevelation.item.ApollyonStaffItem;
import com.goetyrevelation.item.AscensionHaloItem;
import com.goetyrevelation.item.AtonementVoucherItem;
import com.goetyrevelation.item.AscensionHardCandyItem;
import com.goetyrevelation.item.BlessingScrollItem;
import com.goetyrevelation.item.BrokenHaloItem;
import com.goetyrevelation.item.BowOfRevelationItem;
import com.goetyrevelation.item.CuriosStorageCrystalItem;
import com.goetyrevelation.item.EdenScrollItem;
import com.goetyrevelation.item.EerieAxeItem;
import com.goetyrevelation.item.DarkmageArmorItem;
import com.goetyrevelation.item.DisplayItem;
import com.goetyrevelation.item.EnderKeeperSwordItem;
import com.goetyrevelation.item.EternalWaystoneItem;
import com.goetyrevelation.item.FrostbloomStaffItem;
import com.goetyrevelation.item.GodForgingScrollItem;
import com.goetyrevelation.item.GungnirItem;
import com.goetyrevelation.item.HereticFocusItem;
import com.goetyrevelation.item.IceFocusItem;
import com.goetyrevelation.item.ModArmorMaterials;
import com.goetyrevelation.item.OdamaneHaloItem;
import com.goetyrevelation.item.QuietusStarItem;
import com.goetyrevelation.item.RevelationFocusItem;
import com.goetyrevelation.item.RevelationCurios;
import com.goetyrevelation.item.SpectreArmorItem;
import com.goetyrevelation.item.SpectreWhipItem;
import com.goetyrevelation.item.SpiderArmorItem;
import com.goetyrevelation.item.ValetteinItem;
import com.goetyrevelation.item.VenomousSpiderWhipItem;
import com.goetyrevelation.item.WitherQuietusFocusItem;
import com.goetyrevelation.sound.ModJukeboxSongs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tiers;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 原作 goety_revelation 命名空间下的物品注册。
 * <p>
 * 这些物品被绯红教堂的战利品表与结构模板直接引用，必须以原作命名空间注册才能被正确解析。
 * 当前先落地为可掉落、可堆叠的基础形态（护甲/武器保留原耐久，便于战利品表的 set_damage 生效），
 * 具体的护甲套装效果、法器施法与饰品能力留待后续步骤补完。
 */
public final class RevelationLegacyItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(GoetyRevelation.DATA_NAMESPACE);

    /** 史莱姆护符 */
    public static final DeferredItem<Item> AMULET_OF_SLIME =
            ITEMS.register("amulet_of_slime", RevelationCurios.AmuletOfSlimeItem::new);
    /** 金羽毛 */
    public static final DeferredItem<Item> GOLD_FEATHER =
            ITEMS.register("gold_feather", RevelationCurios.GoldFeatherItem::new);
    /** 黑曜石之魂 */
    public static final DeferredItem<Item> SOUL_OF_OBSIDIAN =
            ITEMS.register("soul_of_obsidian", RevelationCurios.SoulOfObsidianItem::new);
    /** 冰符咒：装备时免疫冻结 */
    public static final DeferredItem<Item> ICE_CHARM =
            ITEMS.register("ice_charm", RevelationCurios.IceCharmItem::new);

    /** 幽魂护甲（耐久沿用原作 SPECTRE 材质） */
    public static final DeferredItem<Item> SPECTRE_HELMET = spectre("spectre_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> SPECTRE_CHESTPLATE = spectre("spectre_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> SPECTRE_LEGGINGS = spectre("spectre_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> SPECTRE_BOOTS = spectre("spectre_boots", ArmorItem.Type.BOOTS);
    /** 幽魂长鞭（原作等价钻石级武器） */
    public static final DeferredItem<Item> SPECTRE_WHIP = ITEMS.register("spectre_whip", SpectreWhipItem::new);

    /** 蜘蛛护甲（耐久沿用原作 SPIDER 材质） */
    public static final DeferredItem<Item> SPIDER_HELMET = spider("spider_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> SPIDER_CHESTPLATE = spider("spider_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> SPIDER_LEGGINGS = spider("spider_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> SPIDER_BOOTS = spider("spider_boots", ArmorItem.Type.BOOTS);
    /** 蛛母之牙（可食用，3 点饥饿值，附加 2 秒酸毒） */
    public static final DeferredItem<Item> SPIDER_FANG = ITEMS.registerSimpleItem(
            "spider_fang",
            new Item.Properties().stacksTo(64)
                    .food(new FoodProperties.Builder()
                            .alwaysEdible()
                            .nutrition(3)
                            .saturationModifier(0.6F)
                            .effect(() -> new MobEffectInstance(GoetyEffects.ACID_VENOM, 40, 2), 1.0F)
                            .build()));
    /** 剧毒蜘蛛鞭 */
    public static final DeferredItem<Item> VENOMOUS_SPIDER_WHIP =
            ITEMS.register("venomous_spider_whip", VenomousSpiderWhipItem::new);

    /** 蜘蛛暗法师护甲 */
    public static final DeferredItem<Item> SPIDER_DARKMAGE_HELMET =
            spiderDarkmage("spider_darkmage_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> SPIDER_DARKMAGE_CHESTPLATE =
            spiderDarkmage("spider_darkmage_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> SPIDER_DARKMAGE_LEGGINGS =
            spiderDarkmage("spider_darkmage_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> SPIDER_DARKMAGE_BOOTS =
            spiderDarkmage("spider_darkmage_boots", ArmorItem.Type.BOOTS);

    /** 幽魂暗法师护甲 */
    public static final DeferredItem<Item> SPECTRE_DARKMAGE_HELMET =
            spectreDarkmage("spectre_darkmage_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> SPECTRE_DARKMAGE_CHESTPLATE =
            spectreDarkmage("spectre_darkmage_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> SPECTRE_DARKMAGE_LEGGINGS =
            spectreDarkmage("spectre_darkmage_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> SPECTRE_DARKMAGE_BOOTS =
            spectreDarkmage("spectre_darkmage_boots", ArmorItem.Type.BOOTS);

    /** 末影守卫剑（下界合金级 +20 伤害，命中附加虚空侵蚀） */
    public static final DeferredItem<Item> ENDER_KEEPER_SWORD =
            ITEMS.register("ender_keeper_sword", () -> new EnderKeeperSwordItem(Tiers.NETHERITE, 20.0F, false));
    /** 破碎的末影守卫（木剑级收藏品） */
    public static final DeferredItem<Item> BROKEN_ENDER_KEEPER =
            ITEMS.register("broken_ender_keeper", () -> new EnderKeeperSwordItem(Tiers.WOOD, 1.0F, true));

    /** 冈格尼尔（下界合金级长枪，命中召来落雷） */
    public static final DeferredItem<Item> GUNGNIR =
            ITEMS.register("gungnir", GungnirItem::new);
    /** 冈格尼尔·转化形态（独立的暗色长枪，功能与冈格尼尔相同） */
    public static final DeferredItem<Item> GUNGNIR_TRANSFORMED =
            ITEMS.register("gungnir_transformed", GungnirItem::new);
    /** 怪异斧（命中概率使目标凋零） */
    public static final DeferredItem<Item> EERIE_AXE =
            ITEMS.register("eerie_axe", EerieAxeItem::new);
    /** 启示录之弓（箭矢命中令目标发光） */
    public static final DeferredItem<Item> BOW_OF_REVELATION =
            ITEMS.register("bow_of_revelation", BowOfRevelationItem::new);
    /** 断曜流光（神灵金级长剑，挥砍突进与断曜效果） */
    public static final DeferredItem<Item> VALETTEIN =
            ITEMS.register("valettein", ValetteinItem::new);
    /** 神灵金升级锻造模板 */
    public static final DeferredItem<Item> APOCALYPTIUM_UPGRADE_SMITHING_TEMPLATE =
            ITEMS.register("apocalyptium_upgrade_smithing_template", ApocalyptiumTemplateItem::new);
    /** 寂灭之星（凋灵稀有掉落，生命凋谢的源头） */
    public static final DeferredItem<Item> QUIETUS_STAR =
            ITEMS.register("quietus_star", QuietusStarItem::new);
    /** 赎罪券：右键清除周围 72 格内的亚波伦使徒 */
    public static final DeferredItem<Item> ATONEMENT_VOUCHER = ITEMS.register("atonement_voucher",
            () -> new AtonementVoucherItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    /** 永恒指路石：跨维度群体传送仪式核心，仪式后不消耗 */
    public static final DeferredItem<Item> ETERNAL_WAYSTONE =
            ITEMS.register("eternal_waystone", EternalWaystoneItem::new);
    /** 末影启示法器：持续施法生成炼狱结界 */
    public static final DeferredItem<Item> REVELATION_FOCUS =
            ITEMS.register("revelation_focus", RevelationFocusItem::new);

    /** 次元意志（免死饰品） */
    public static final DeferredItem<Item> DIMENSIONAL_WILL =
            ITEMS.register("dimensional_will", RevelationCurios.DimensionalWillItem::new);
    /** 永恒怀表（免疫缓慢与挖掘疲劳） */
    public static final DeferredItem<Item> ETERNAL_WATCH =
            ITEMS.register("eternal_watch", RevelationCurios.EternalWatchItem::new);
    /** 针（提高攻击伤害与攻速） */
    public static final DeferredItem<Item> THE_NEEDLE =
            ITEMS.register("the_needle", RevelationCurios.TheNeedleItem::new);

    /** 升天硬糖（史诗食物） */
    public static final DeferredItem<Item> ASCENSION_HARD_CANDY =
            ITEMS.register("ascension_hard_candy", AscensionHardCandyItem::new);
    /** 神秘碎片（史诗收藏品） */
    public static final DeferredItem<Item> MYSTERY_FRAGMENT =
            ITEMS.register("mystery_fragment", com.goetyrevelation.item.MysteryFragmentItem::new);
    /** 幽灵鞭柄（合成材料） */
    public static final DeferredItem<Item> HAUNTED_WHIP_HILT = unique("haunted_whip_hilt");
    /** 朗基努斯之枪尖（合成材料） */
    public static final DeferredItem<Item> THE_TIP_OF_THE_LONGINUS = unique("the_tip_of_the_longinus");
    /** 埃格洛斯之尖（合成材料） */
    public static final DeferredItem<Item> THE_TIP_OF_THE_AEGLOS = unique("the_tip_of_the_aeglos");

    /** 天启护甲（耐久沿用原作 APOCALYPTIUM 材质） */
    public static final DeferredItem<Item> APOCALYPTIUM_HELMET =
            apocalyptium("apocalyptium_helmet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> APOCALYPTIUM_CHESTPLATE =
            apocalyptium("apocalyptium_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> APOCALYPTIUM_LEGGINGS =
            apocalyptium("apocalyptium_leggings", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> APOCALYPTIUM_BOOTS =
            apocalyptium("apocalyptium_boots", ArmorItem.Type.BOOTS);

    /** 饰品储存水晶 */
    public static final DeferredItem<Item> CURIOS_STORAGE_CRYSTAL =
            ITEMS.register("curios_storage_crystal", CuriosStorageCrystalItem::new);
    /** 神锻卷轴（研究卷轴，使用后解锁 lord 研究） */
    public static final DeferredItem<Item> GOD_FORGING_SCROLL =
            ITEMS.register("god_forging_scroll", GodForgingScrollItem::new);
    /** 异端聚魔法器 */
    public static final DeferredItem<Item> HERETIC_FOCUS =
            ITEMS.register("heretic_focus", HereticFocusItem::new);
    /** 终末启示之语（唯一史诗物品，可拉弓显示谜面） */
    public static final DeferredItem<Item> PUZZLE_ITEM =
            ITEMS.register("puzzle_item", com.goetyrevelation.item.PuzzleItem::new);
    /** 恩赐卷轴：scroll 槽饰品，所有增益按幸运值缩放 */
    public static final DeferredItem<Item> BLESSING_SCROLL =
            ITEMS.register("blessing_scroll", BlessingScrollItem::new);
    /** 伊甸卷轴：使用后解锁 eden 研究 */
    public static final DeferredItem<Item> EDEN_SCROLL =
            ITEMS.register("eden_scroll", EdenScrollItem::new);

    /** 升天光环（阿波利昂掉落，饰品） */
    public static final DeferredItem<Item> ASCENSION_HALO =
            ITEMS.register("ascension_halo", AscensionHaloItem::new);
    /** 终末之环（head 槽终局饰品，额外 +1 头槽） */
    public static final DeferredItem<Item> HALO_OF_THE_END =
            ITEMS.register("halo_of_the_end", OdamaneHaloItem::new);
    /** 阿波利昂之帽（head 饰品） */
    public static final DeferredItem<Item> APOLLYON_HAT =
            ITEMS.register("apollyon_hat", ApollyonHatItem::new);
    /** 阿波利昂长袍（body 饰品） */
    public static final DeferredItem<Item> APOLLYON_ROBE =
            ITEMS.register("apollyon_robe", ApollyonRobeItem::new);
    /** 天启锭（高阶合成材料） */
    public static final DeferredItem<Item> APOCALYPTIUM_INGOT =
            ITEMS.register("apocalyptium_ingot", ApocalyptiumIngotItem::new);
    /** 阿波利昂之杖（下界系二级法杖） */
    public static final DeferredItem<Item> APOLLYON_STAFF =
            ITEMS.register("apollyon_staff", ApollyonStaffItem::new);
    /** 破碎光环（普通使徒稀有掉落，饰品） */
    public static final DeferredItem<Item> BROKEN_HALO =
            ITEMS.register("broken_halo", BrokenHaloItem::new);
    /** 毁灭图标 */
    public static final DeferredItem<Item> DOOM_ICON = ITEMS.registerSimpleItem("doom_icon", new Item.Properties());
    /** 毁灭奖章（下界阿波利昂掉落） */
    public static final DeferredItem<Item> DOOM_MEDAL = ITEMS.registerSimpleItem("doom_medal", new Item.Properties());
    /** 天启七印（终局仪式材料，原作由 ModFocusItem 改名而来） */
    public static final DeferredItem<Item> REVELATION = ITEMS.registerSimpleItem(
            "revelation", new Item.Properties().rarity(Rarity.RARE));
    /** 凋灵静默法器（配合法杖施放寂灭光束） */
    public static final DeferredItem<Item> WITHER_QUIETUS_FOCUS =
            ITEMS.register("wither_quietus_focus", WitherQuietusFocusItem::new);
    /** 霜花法杖（冰霜系二级法杖） */
    public static final DeferredItem<Item> FROSTBLOOM_STAFF =
            ITEMS.register("frostbloom_staff", FrostbloomStaffItem::new);
    /** 绝对零度聚晶（持续施法展开冬痕领域） */
    public static final DeferredItem<Item> ICE_FOCUS =
            ITEMS.register("ice_focus", IceFocusItem::new);
    /** 摄魂领域聚晶（原作为占位空法术） */
    public static final DeferredItem<Item> DEMENTOR_FOCUS = ITEMS.register("dementor_focus",
            () -> new com.Polarice3.Goety.common.items.magic.MagicFocus(
                    new com.goetyrevelation.item.spell.EmptySpell()));
    /** 龙之涅槃聚晶（原作为占位空法术） */
    public static final DeferredItem<Item> DRAGON_NIRVANA_FOCUS = ITEMS.register("dragon_nirvana_focus",
            () -> new com.Polarice3.Goety.common.items.magic.MagicFocus(
                    new com.goetyrevelation.item.spell.EmptySpell()));
    /** 龙之腾跃聚晶（原作为占位空法术） */
    public static final DeferredItem<Item> DRAGON_SKYROCKET_FOCUS = ITEMS.register("dragon_skyrocket_focus",
            () -> new com.Polarice3.Goety.common.items.magic.MagicFocus(
                    new com.goetyrevelation.item.spell.EmptySpell()));
    /** 乱影聚晶（原作为占位空法术） */
    public static final DeferredItem<Item> SHADOW_CLONE_FOCUS = ITEMS.register("shadow_clone_focus",
            () -> new com.Polarice3.Goety.common.items.magic.MagicFocus(
                    new com.goetyrevelation.item.spell.EmptySpell()));
    /** 流星聚晶（原作为占位空法术） */
    public static final DeferredItem<Item> NETHER_METEOR_FOCUS = ITEMS.register("nether_meteor_focus",
            () -> new com.Polarice3.Goety.common.items.magic.MagicFocus(
                    new com.goetyrevelation.item.spell.EmptySpell()));
    /** 随机物品（原版物品展示占位） */
    public static final DeferredItem<Item> RANDOM_DISPLAY =
            ITEMS.register("random_display", () -> new DisplayItem("item.goety_revelation.random_display.desc"));
    /** 随机物品（谜题物品展示占位） */
    public static final DeferredItem<Item> PUZZLE_DISPLAY =
            ITEMS.register("puzzle_display", () -> new DisplayItem("item.goety_revelation.puzzle_display.desc"));
    /** 寒寂之心（冰霜隐士掉落） */
    public static final DeferredItem<Item> ICE_HEART =
            ITEMS.registerSimpleItem("ice_heart", new Item.Properties().rarity(Rarity.EPIC));
    /** 寒冰隐士刷怪蛋 */
    public static final DeferredItem<Item> ICE_HERMIT_SPAWN_EGG =
            ITEMS.register("ice_hermit_spawn_egg", () ->
                    new com.Polarice3.Goety.common.items.ModSpawnEggItem(
                            com.goetyrevelation.entity.ModEntityTypes.ICE_HERMIT,
                            13759231, 6861043, new Item.Properties()));
    /** 使徒仆从刷怪蛋 */
    public static final DeferredItem<Item> APOSTLE_SERVANT_SPAWN_EGG =
            ITEMS.register("apostle_servant_spawn_egg", () ->
                    new com.Polarice3.Goety.common.items.ModSpawnEggItem(
                            com.goetyrevelation.entity.ModEntityTypes.APOSTLE_SERVANT,
                            526344, 16112170, new Item.Properties()));
    /** 冰霜隐士唱片：可放入唱片机播放冰隐士主题曲 */
    public static final DeferredItem<Item> DISC_ICE_DISC = ITEMS.register("disc_ice_disc",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
                    .jukeboxPlayable(ModJukeboxSongs.ICE_HERMIT)));
    /** 音乐唱片：The Arch-Illager（亚波伦主世界击杀掉落） */
    public static final DeferredItem<Item> DISC_ARCH_ILLAGER = ITEMS.register("disc_arch_illager",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
                    .jukeboxPlayable(ModJukeboxSongs.ARCH_ILLAGER)));
    /** 音乐唱片：Arch-Illager's Revenge（亚波伦下界击杀掉落） */
    public static final DeferredItem<Item> DISC_ARCH_ILLAGER_REMIX = ITEMS.register("disc_arch_illager_remix",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
                    .jukeboxPlayable(ModJukeboxSongs.ARCH_ILLAGER_REMIX)));
    /** 音乐唱片：決戦の刻（诅咒注入器与混音版互转） */
    public static final DeferredItem<Item> DISC_DECISIVE_MOMENT = ITEMS.register("disc_decisive_moment_disc",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
                    .jukeboxPlayable(ModJukeboxSongs.DECISIVE_MOMENT)));

    private static DeferredItem<Item> simple(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }

    private static DeferredItem<Item> spectre(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new SpectreArmorItem(type));
    }

    private static DeferredItem<Item> spider(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new SpiderArmorItem(type));
    }

    private static DeferredItem<Item> apocalyptium(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ApocalyptiumArmorItem(type));
    }

    private static DeferredItem<Item> spiderDarkmage(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new DarkmageArmorItem(ModArmorMaterials.SPIDER_DARKMAGE, type,
                ModArmorMaterials.darkmageDurability(type, false), 6));
    }

    private static DeferredItem<Item> spectreDarkmage(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new DarkmageArmorItem(ModArmorMaterials.SPECTRE_DARKMAGE, type,
                ModArmorMaterials.darkmageDurability(type, true), 5));
    }

    private static DeferredItem<Item> unique(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    private RevelationLegacyItems() {
    }
}
