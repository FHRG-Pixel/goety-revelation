# 数据语义差异（原版 2.3.5 → 移植版）

## advancement\kill_ice_hermit.json
- `/criteria/kill_ice_hermit/conditions/entity/predicate/type`: 原版=revelationfix:ice_hermit  移植=goety_revelation:ice_hermit

## advancement\puzzle.json
- `/criteria/main/conditions/items/items`: 原版=<缺失>  移植=goety_revelation:puzzle_item
- `/criteria/main/trigger`: 原版=revelationfix:te_craft  移植=minecraft:inventory_changed

## advancement\servant_kill_apollyon.json
- `/display/icon/components/minecraft:enchantment_glint_override`: 原版=<缺失>  移植=False
- `/display/icon/nbt`: 原版={Damage:0,Enchantments:[{}],HideFlags:1}  移植=<缺失>

## loot_table\chests\church_bonus.json
- `/pools[0]/functions[0]/options`: 原版=<缺失>  移植=#minecraft:on_random_loot
- `/pools[0]/functions[0]/treasure`: 原版=False  移植=<缺失>

## loot_table\chests\church_goety_delight_food.json
- `/neoforge:conditions/modid`: 原版=<缺失>  移植=goetydelight
- `/neoforge:conditions/type`: 原版=<缺失>  移植=neoforge:mod_loaded
- `/pools/entries/items[0]`: 原版=goetydelight:rejected_dark_meat_soup  移植=<缺失>
- `/pools/entries/items[1]`: 原版=goetydelight:poached_nether_wart_egg  移植=<缺失>
- `/pools/entries/items[10]`: 原版=goetydelight:possible_holy_representative  移植=<缺失>
- `/pools/entries/items[11]`: 原版=goetydelight:boiling_blood_brew  移植=<缺失>
- `/pools/entries/items[2]`: 原版=goetydelight:spider_egg_bubble_tea  移植=<缺失>
- `/pools/entries/items[3]`: 原版=goetydelight:nether_style_fried_egg_sandwich  移植=<缺失>
- `/pools/entries/items[4]`: 原版=goetydelight:cooked_shark_fin  移植=<缺失>
- `/pools/entries/items[5]`: 原版=goetydelight:cooked_bream  移植=<缺失>
- `/pools/entries/items[6]`: 原版=goetydelight:obsidian_thick_soup  移植=<缺失>
- `/pools/entries/items[7]`: 原版=goetydelight:frenzied_fungus_pop_rocks  移植=<缺失>
- `/pools/entries/items[8]`: 原版=goetydelight:poached_spider_egg  移植=<缺失>
- `/pools/entries/items[9]`: 原版=goetydelight:roast_laowang_block  移植=<缺失>
- `/pools/entries/max_count`: 原版=4  移植=<缺失>
- `/pools/entries/min_count`: 原版=1  移植=<缺失>
- `/pools/entries/required_mod`: 原版=goetydelight  移植=<缺失>
- `/pools/entries/type`: 原版=revelationfix:distinct_items  移植=<缺失>
- `/pools/entries[0]/name`: 原版=<缺失>  移植=goetydelight:rejected_dark_meat_soup
- `/pools/entries[0]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[0]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[1]/name`: 原版=<缺失>  移植=goetydelight:poached_nether_wart_egg
- `/pools/entries[1]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[1]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[10]/name`: 原版=<缺失>  移植=goetydelight:possible_holy_representative
- `/pools/entries[10]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[10]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[11]/name`: 原版=<缺失>  移植=goetydelight:boiling_blood_brew
- `/pools/entries[11]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[11]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[2]/name`: 原版=<缺失>  移植=goetydelight:spider_egg_bubble_tea
- `/pools/entries[2]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[2]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[3]/name`: 原版=<缺失>  移植=goetydelight:nether_style_fried_egg_sandwich
- `/pools/entries[3]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[3]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[4]/name`: 原版=<缺失>  移植=goetydelight:cooked_shark_fin
- `/pools/entries[4]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[4]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[5]/name`: 原版=<缺失>  移植=goetydelight:cooked_bream
- `/pools/entries[5]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[5]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[6]/name`: 原版=<缺失>  移植=goetydelight:obsidian_thick_soup
- `/pools/entries[6]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[6]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[7]/name`: 原版=<缺失>  移植=goetydelight:frenzied_fungus_pop_rocks
- `/pools/entries[7]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[7]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[8]/name`: 原版=<缺失>  移植=goetydelight:poached_spider_egg
- `/pools/entries[8]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[8]/weight`: 原版=<缺失>  移植=1
- `/pools/entries[9]/name`: 原版=<缺失>  移植=goetydelight:roast_laowang_block
- `/pools/entries[9]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[9]/weight`: 原版=<缺失>  移植=1

## loot_table\chests\church_materials.json
- `/pools[12]/functions[0]/options`: 原版=<缺失>  移植=#minecraft:on_random_loot
- `/pools[12]/functions[0]/treasure`: 原版=False  移植=<缺失>
- `/pools[14]/functions/options`: 原版=<缺失>  移植=#minecraft:on_random_loot
- `/pools[14]/functions/treasure`: 原版=False  移植=<缺失>

## loot_table\chests\church_shade_block.json
- `/pools/entries/tag`: 原版=goety:shade_blocks  移植=<缺失>
- `/pools/entries/type`: 原版=revelationfix:random_block_tag_item  移植=<缺失>
- `/pools/entries[0]/name`: 原版=<缺失>  移植=goety:shade_stone
- `/pools/entries[0]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[1]/name`: 原版=<缺失>  移植=goety:shade_stone_polished
- `/pools/entries[1]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[10]/name`: 原版=<缺失>  移植=goety:shade_stone_polished_stairs
- `/pools/entries[10]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[11]/name`: 原版=<缺失>  移植=goety:shade_stone_bricks_slab
- `/pools/entries[11]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[12]/name`: 原版=<缺失>  移植=goety:shade_stone_bricks_stairs
- `/pools/entries[12]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[13]/name`: 原版=<缺失>  移植=goety:shade_stone_bricks_wall
- `/pools/entries[13]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[14]/name`: 原版=<缺失>  移植=goety:shade_bricks_slab
- `/pools/entries[14]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[15]/name`: 原版=<缺失>  移植=goety:shade_bricks_stairs
- `/pools/entries[15]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[16]/name`: 原版=<缺失>  移植=goety:shade_bricks_wall
- `/pools/entries[16]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[17]/name`: 原版=<缺失>  移植=goety:shade_tiles_slab
- `/pools/entries[17]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[18]/name`: 原版=<缺失>  移植=goety:shade_tiles_stairs
- `/pools/entries[18]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[19]/name`: 原版=<缺失>  移植=goety:dark_altar
- `/pools/entries[19]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[2]/name`: 原版=<缺失>  移植=goety:shade_stone_bricks
- `/pools/entries[2]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[20]/name`: 原版=<缺失>  移植=goety:pedestal
- `/pools/entries[20]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[21]/name`: 原版=<缺失>  移植=goety:shade_brazier
- `/pools/entries[21]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[22]/name`: 原版=<缺失>  移植=goety:shade_soul_brazier
- `/pools/entries[22]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[23]/name`: 原版=<缺失>  移植=goety:shade_throne
- `/pools/entries[23]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[24]/name`: 原版=<缺失>  移植=goety:soul_absorber
- `/pools/entries[24]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[25]/name`: 原版=<缺失>  移植=goety:ice_bouquet_trap
- `/pools/entries[25]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[26]/name`: 原版=<缺失>  移植=goety:wind_blower
- `/pools/entries[26]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[27]/name`: 原版=<缺失>  移植=goety:sculk_devourer
- `/pools/entries[27]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[28]/name`: 原版=<缺失>  移植=goety:shade_gravestone
- `/pools/entries[28]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[29]/name`: 原版=<缺失>  移植=goety:shade_ossuary
- `/pools/entries[29]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[3]/name`: 原版=<缺失>  移植=goety:shade_bricks
- `/pools/entries[3]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[30]/name`: 原版=<缺失>  移植=goety:shade_sarcophagus
- `/pools/entries[30]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[4]/name`: 原版=<缺失>  移植=goety:shade_stone_chiseled
- `/pools/entries[4]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[5]/name`: 原版=<缺失>  移植=goety:shade_tiles
- `/pools/entries[5]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[6]/name`: 原版=<缺失>  移植=goety:shade_pillar
- `/pools/entries[6]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[7]/name`: 原版=<缺失>  移植=goety:shade_stone_slab
- `/pools/entries[7]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[8]/name`: 原版=<缺失>  移植=goety:shade_stone_stairs
- `/pools/entries[8]/type`: 原版=<缺失>  移植=minecraft:item
- `/pools/entries[9]/name`: 原版=<缺失>  移植=goety:shade_stone_polished_slab
- `/pools/entries[9]/type`: 原版=<缺失>  移植=minecraft:item

## loot_table\chests\church_supplies.json
- `/pools[2]/entries/functions/function`: 原版=revelationfix:single_enchanted_book  移植=minecraft:enchant_randomly
- `/pools[2]/entries/functions/options`: 原版=<缺失>  移植=#minecraft:on_random_loot

## loot_table\inject\entities\goety\brood_mother.json
- `/pools[0]/conditions[1]/chance`: 原版=0.5  移植=<缺失>
- `/pools[0]/conditions[1]/condition`: 原版=minecraft:random_chance_with_looting  移植=minecraft:random_chance_with_enchanted_bonus
- `/pools[0]/conditions[1]/enchanted_chance/base`: 原版=<缺失>  移植=0.6
- `/pools[0]/conditions[1]/enchanted_chance/per_level_above_first`: 原版=<缺失>  移植=0.1
- `/pools[0]/conditions[1]/enchanted_chance/type`: 原版=<缺失>  移植=minecraft:linear
- `/pools[0]/conditions[1]/enchantment`: 原版=<缺失>  移植=minecraft:looting
- `/pools[0]/conditions[1]/looting_multiplier`: 原版=0.1  移植=<缺失>
- `/pools[0]/conditions[1]/unenchanted_chance`: 原版=<缺失>  移植=0.5
- `/pools[0]/entries/functions[1]/enchantment`: 原版=<缺失>  移植=minecraft:looting
- `/pools[0]/entries/functions[1]/function`: 原版=minecraft:looting_enchant  移植=minecraft:enchanted_count_increase
- `/pools[1]/conditions[1]/chance`: 原版=0.5  移植=<缺失>
- `/pools[1]/conditions[1]/condition`: 原版=minecraft:random_chance_with_looting  移植=minecraft:random_chance_with_enchanted_bonus
- `/pools[1]/conditions[1]/enchanted_chance/base`: 原版=<缺失>  移植=0.6
- `/pools[1]/conditions[1]/enchanted_chance/per_level_above_first`: 原版=<缺失>  移植=0.1
- `/pools[1]/conditions[1]/enchanted_chance/type`: 原版=<缺失>  移植=minecraft:linear
- `/pools[1]/conditions[1]/enchantment`: 原版=<缺失>  移植=minecraft:looting
- `/pools[1]/conditions[1]/looting_multiplier`: 原版=0.1  移植=<缺失>
- `/pools[1]/conditions[1]/unenchanted_chance`: 原版=<缺失>  移植=0.5
- `/pools[1]/entries/functions[1]/enchantment`: 原版=<缺失>  移植=minecraft:looting
- `/pools[1]/entries/functions[1]/function`: 原版=minecraft:looting_enchant  移植=minecraft:enchanted_count_increase

## loot_table\inject\entities\goety\obsidian_monolith.json
- `/pools/conditions[1]/chance`: 原版=0.25  移植=<缺失>
- `/pools/conditions[1]/condition`: 原版=minecraft:random_chance_with_looting  移植=minecraft:random_chance_with_enchanted_bonus
- `/pools/conditions[1]/enchanted_chance/base`: 原版=<缺失>  移植=0.35
- `/pools/conditions[1]/enchanted_chance/per_level_above_first`: 原版=<缺失>  移植=0.1
- `/pools/conditions[1]/enchanted_chance/type`: 原版=<缺失>  移植=minecraft:linear
- `/pools/conditions[1]/enchantment`: 原版=<缺失>  移植=minecraft:looting
- `/pools/conditions[1]/looting_multiplier`: 原版=0.1  移植=<缺失>
- `/pools/conditions[1]/unenchanted_chance`: 原版=<缺失>  移植=0.25

## recipe\anchor_ritual.json
- `/ingredients[0]/fragment`: 原版=0  移植=<缺失>
- `/ingredients[0]/item`: 原版=<缺失>  移植=goety_revelation:mystery_fragment
- `/ingredients[0]/type`: 原版=goety_revelation:mystery_fragment  移植=<缺失>
- `/ingredients[1]/fragment`: 原版=1  移植=<缺失>
- `/ingredients[1]/item`: 原版=<缺失>  移植=goety_revelation:mystery_fragment
- `/ingredients[1]/type`: 原版=goety_revelation:mystery_fragment  移植=<缺失>
- `/ingredients[2]/fragment`: 原版=2  移植=<缺失>
- `/ingredients[2]/item`: 原版=<缺失>  移植=goety_revelation:mystery_fragment
- `/ingredients[2]/type`: 原版=goety_revelation:mystery_fragment  移植=<缺失>
- `/ingredients[3]/fragment`: 原版=3  移植=<缺失>
- `/ingredients[3]/item`: 原版=<缺失>  移植=goety_revelation:mystery_fragment
- `/ingredients[3]/type`: 原版=goety_revelation:mystery_fragment  移植=<缺失>

## recipe\apollyon_disc_convert_0.json
- `/result`: 原版=goety_revelation:disc_arch_illager_remix  移植=<缺失>
- `/result/count`: 原版=<缺失>  移植=1
- `/result/id`: 原版=<缺失>  移植=goety_revelation:disc_arch_illager_remix

## recipe\apollyon_disc_convert_1.json
- `/result`: 原版=goety_revelation:disc_decisive_moment_disc  移植=<缺失>
- `/result/count`: 原版=<缺失>  移植=1
- `/result/id`: 原版=<缺失>  移植=goety_revelation:disc_decisive_moment_disc

## recipe\apollyon_robe.json
- `/result`: 原版=goety_revelation:apollyon_robe  移植=<缺失>
- `/result/count`: 原版=<缺失>  移植=1
- `/result/id`: 原版=<缺失>  移植=goety_revelation:apollyon_robe

## recipe\apollyon_robe_reverse.json
- `/result`: 原版=goety:unholy_robe  移植=<缺失>
- `/result/count`: 原版=<缺失>  移植=1
- `/result/id`: 原版=<缺失>  移植=goety:unholy_robe

## recipe\arcane_debris.json
- `/conditions/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/neoforge:conditions/modid`: 原版=<缺失>  移植=irons_spellbooks
- `/neoforge:conditions/type`: 原版=<缺失>  移植=neoforge:mod_loaded
- `/result`: 原版=irons_spellbooks:arcane_debris  移植=<缺失>
- `/result/count`: 原版=<缺失>  移植=1
- `/result/id`: 原版=<缺失>  移植=irons_spellbooks:arcane_debris

## recipe\blessing_scroll.json
- `/activation_item/item`: 原版=<缺失>  移植=minecraft:paper
- `/conditions/modid`: 原版=enigmaticlegacy  移植=<缺失>
- `/conditions/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/craftType`: 原版=<缺失>  移植=sky
- `/duration`: 原版=<缺失>  移植=10
- `/ingredients[0]/item`: 原版=<缺失>  移植=minecraft:nautilus_shell
- `/ingredients[1]/item`: 原版=<缺失>  移植=minecraft:sunflower
- `/ingredients[2]/item`: 原版=<缺失>  移植=minecraft:feather
- `/ingredients[3]/item`: 原版=<缺失>  移植=minecraft:ink_sac
- `/ingredients[4]/item`: 原版=<缺失>  移植=minecraft:gold_ingot
- `/ingredients[5]/item`: 原版=<缺失>  移植=minecraft:heart_of_the_sea
- `/key/B/item`: 原版=minecraft:sunflower  移植=<缺失>
- `/key/F/item`: 原版=minecraft:feather  移植=<缺失>
- `/key/H/item`: 原版=enigmaticlegacy:earth_heart  移植=<缺失>
- `/key/I/item`: 原版=minecraft:ink_sac  移植=<缺失>
- `/key/M/item`: 原版=minecraft:nautilus_shell  移植=<缺失>
- `/key/R/item`: 原版=minecraft:gold_ingot  移植=<缺失>
- `/key/X/item`: 原版=enigmaticlegacy:darkest_scroll  移植=<缺失>
- `/pattern[0]`: 原版=MHM  移植=<缺失>
- `/pattern[1]`: 原版=IXF  移植=<缺失>
- `/pattern[2]`: 原版=RBR  移植=<缺失>
- `/ritual_type`: 原版=<缺失>  移植=goety:craft
- `/soulCost`: 原版=<缺失>  移植=20
- `/type`: 原版=minecraft:crafting_shaped  移植=goety:ritual

## recipe\bow_of_revelation.json
- `/activation_item/item`: 原版=goety:hunters_bow  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=50  移植=<缺失>
- `/group`: 原版=<缺失>  移植=bow_of_revelation
- `/ingredients[0]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:mystic_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=minecraft:dragon_breath  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety_revelation:broken_halo  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:apocalyptium_ingot
- `/key/H/item`: 原版=<缺失>  移植=goety_revelation:haunted_whip_hilt
- `/key/M/item`: 原版=<缺失>  移植=goety_revelation:mystery_fragment
- `/key/S/item`: 原版=<缺失>  移植=minecraft:string
- `/pattern[0]`: 原版=<缺失>  移植= AS
- `/pattern[1]`: 原版=<缺失>  移植=MHS
- `/pattern[2]`: 原版=<缺失>  移植= AS
- `/result/count`: 原版=<缺失>  移植=1
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=20  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\eerie_axe.json
- `/activation_item/item`: 原版=minecraft:iron_axe  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/craftType`: 原版=forge  移植=<缺失>
- `/duration`: 原版=10  移植=<缺失>
- `/group`: 原版=<缺失>  移植=eerie_axe
- `/ingredients[0]/item`: 原版=goety:ectoplasm  移植=<缺失>
- `/ingredients[1]/tag`: 原版=forge:ender_pearls  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:cursed_ingot  移植=<缺失>
- `/ingredients[3]/tag`: 原版=forge:gems/diamond  移植=<缺失>
- `/ingredients[4]/tag`: 原版=goety:haunted_logs  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:apocalyptium_ingot
- `/key/D/item`: 原版=<缺失>  移植=goety_revelation:doom_icon
- `/key/H/item`: 原版=<缺失>  移植=goety_revelation:haunted_whip_hilt
- `/key/S/item`: 原版=<缺失>  移植=minecraft:stick
- `/pattern[0]`: 原版=<缺失>  移植=AD 
- `/pattern[1]`: 原版=<缺失>  移植=AS 
- `/pattern[2]`: 原版=<缺失>  移植= HS
- `/result/count`: 原版=<缺失>  移植=1
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=1  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\ender_keeper_sword.json
- `/activation_item/item`: 原版=goety_revelation:broken_ender_keeper  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/craftType`: 原版=end  移植=<缺失>
- `/duration`: 原版=32  移植=<缺失>
- `/group`: 原版=<缺失>  移植=ender_keeper
- `/ingredients[0]/item`: 原版=goety:void_flash_focus  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:thunderstorm_focus  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:blink_focus  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:end_walk_focus  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:philosophers_stone  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[6]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[7]/item`: 原版=goety:razor_wind_focus  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:apocalyptium_ingot
- `/key/N/item`: 原版=<缺失>  移植=minecraft:netherite_ingot
- `/key/S/item`: 原版=<缺失>  移植=minecraft:stick
- `/pattern[0]`: 原版=<缺失>  移植= A 
- `/pattern[1]`: 原版=<缺失>  移植=ANA
- `/pattern[2]`: 原版=<缺失>  移植= S 
- `/result/count`: 原版=<缺失>  移植=1
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=50  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\eternal_watch.json
- `/activation_item/item`: 原版=<缺失>  移植=goety_revelation:random_display
- `/activation_item/type`: 原版=goety_revelation:te_craft  移植=<缺失>

## recipe\eternal_waystone.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\eternal_waystone_clone.json
- `/category`: 原版=<缺失>  移植=misc

## recipe\gold_crown.json
- `/conditions/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/neoforge:conditions/modid`: 原版=<缺失>  移植=irons_spellbooks
- `/neoforge:conditions/type`: 原版=<缺失>  移植=neoforge:mod_loaded

## recipe\gungnir.json
- `/activation_item/item`: 原版=minecraft:trident  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=10  移植=<缺失>
- `/group`: 原版=<缺失>  移植=gungnir
- `/ingredients[0]/item`: 原版=goety_revelation:apocalyptium_ingot  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety_revelation:apocalyptium_ingot  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:fire_blast_focus  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:unholy_blood  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:entangling_focus  移植=<缺失>
- `/ingredients[5]/item`: 原版=minecraft:blaze_rod  移植=<缺失>
- `/ingredients[6]/item`: 原版=minecraft:blaze_rod  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:apocalyptium_ingot
- `/key/D/item`: 原版=<缺失>  移植=goety_revelation:doom_medal
- `/key/L/item`: 原版=<缺失>  移植=goety_revelation:the_tip_of_the_longinus
- `/pattern[0]`: 原版=<缺失>  移植= L 
- `/pattern[1]`: 原版=<缺失>  移植= A 
- `/pattern[2]`: 原版=<缺失>  移植= D 
- `/research`: 原版=lord  移植=<缺失>
- `/result/count`: 原版=<缺失>  移植=1
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=400  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\mystery_fragment_0.json
- `/result/components/minecraft:custom_model_data`: 原版=<缺失>  移植=0
- `/result/nbt`: 原版={"fragment": 0}  移植=<缺失>

## recipe\mystery_fragment_1.json
- `/result/components/minecraft:custom_model_data`: 原版=<缺失>  移植=1
- `/result/nbt`: 原版={"fragment": 1}  移植=<缺失>

## recipe\mystery_fragment_2.json
- `/result/components/minecraft:custom_model_data`: 原版=<缺失>  移植=2
- `/result/nbt`: 原版={"fragment": 2}  移植=<缺失>

## recipe\mystery_fragment_3.json
- `/result/components/minecraft:custom_model_data`: 原版=<缺失>  移植=3
- `/result/nbt`: 原版={"fragment": 3}  移植=<缺失>

## recipe\runestone_engraved_table.json
- `/result/count`: 原版=<缺失>  移植=1

## recipe\rune_reactor.json
- `/result/count`: 原版=<缺失>  移植=1

## recipe\spectre_boots.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\spectre_chestplate.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\spectre_darkmage_boots.json
- `/activation_item/item`: 原版=goety_revelation:spectre_boots  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/conditions/name/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/name/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/conditions/type`: 原版=forge:not  移植=<缺失>
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=30  移植=<缺失>
- `/group`: 原版=<缺失>  移植=spectre_darkmage_armor
- `/ingredients[0]/item`: 原版=minecraft:sculk_shrieker  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:hunger_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:spirit_fabric  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:spirit_fabric  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:spectre_boots
- `/key/F/item`: 原版=<缺失>  移植=minecraft:phantom_membrane
- `/pattern[0]`: 原版=<缺失>  移植= F 
- `/pattern[1]`: 原版=<缺失>  移植=FAF
- `/pattern[2]`: 原版=<缺失>  移植= F 
- `/result/count`: 原版=<缺失>  移植=1
- `/result/keepingNBT`: 原版=True  移植=<缺失>
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=25  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\spectre_darkmage_chestplate.json
- `/activation_item/item`: 原版=goety_revelation:spectre_chestplate  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/conditions/name/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/name/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/conditions/type`: 原版=forge:not  移植=<缺失>
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=30  移植=<缺失>
- `/group`: 原版=<缺失>  移植=spectre_darkmage_armor
- `/ingredients[0]/item`: 原版=minecraft:sculk_shrieker  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:hunger_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:spirit_fabric  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:spirit_fabric  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[6]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[7]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:spectre_chestplate
- `/key/F/item`: 原版=<缺失>  移植=minecraft:phantom_membrane
- `/pattern[0]`: 原版=<缺失>  移植= F 
- `/pattern[1]`: 原版=<缺失>  移植=FAF
- `/pattern[2]`: 原版=<缺失>  移植= F 
- `/result/count`: 原版=<缺失>  移植=1
- `/result/keepingNBT`: 原版=True  移植=<缺失>
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=25  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\spectre_darkmage_helmet.json
- `/activation_item/item`: 原版=goety_revelation:spectre_helmet  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/conditions/name/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/name/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/conditions/type`: 原版=forge:not  移植=<缺失>
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=30  移植=<缺失>
- `/group`: 原版=<缺失>  移植=spectre_darkmage_armor
- `/ingredients[0]/item`: 原版=minecraft:sculk_shrieker  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:hunger_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:spirit_fabric  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:spirit_fabric  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:spectre_helmet
- `/key/F/item`: 原版=<缺失>  移植=minecraft:phantom_membrane
- `/pattern[0]`: 原版=<缺失>  移植= F 
- `/pattern[1]`: 原版=<缺失>  移植=FAF
- `/pattern[2]`: 原版=<缺失>  移植= F 
- `/result/count`: 原版=<缺失>  移植=1
- `/result/keepingNBT`: 原版=True  移植=<缺失>
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=25  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\spectre_darkmage_leggings.json
- `/activation_item/item`: 原版=goety_revelation:spectre_leggings  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/conditions/name/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/name/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/conditions/type`: 原版=forge:not  移植=<缺失>
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=30  移植=<缺失>
- `/group`: 原版=<缺失>  移植=spectre_darkmage_armor
- `/ingredients[0]/item`: 原版=minecraft:sculk_shrieker  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:hunger_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:spirit_fabric  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:spirit_fabric  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:spectre_leggings
- `/key/F/item`: 原版=<缺失>  移植=minecraft:phantom_membrane
- `/pattern[0]`: 原版=<缺失>  移植= F 
- `/pattern[1]`: 原版=<缺失>  移植=FAF
- `/pattern[2]`: 原版=<缺失>  移植= F 
- `/result/count`: 原版=<缺失>  移植=1
- `/result/keepingNBT`: 原版=True  移植=<缺失>
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=25  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\spectre_helmet.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\spectre_leggings.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\spider_boots.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\spider_chestplate.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\spider_darkmage_boots.json
- `/activation_item/item`: 原版=goety_revelation:spider_boots  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/conditions/name/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/name/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/conditions/type`: 原版=forge:not  移植=<缺失>
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=30  移植=<缺失>
- `/group`: 原版=<缺失>  移植=spider_darkmage_armor
- `/ingredients[0]/item`: 原版=goety:spider_nest  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:mystic_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:occult_fabric  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:occult_fabric  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:spider_boots
- `/key/F/item`: 原版=<缺失>  移植=goety_revelation:spider_fang
- `/pattern[0]`: 原版=<缺失>  移植= F 
- `/pattern[1]`: 原版=<缺失>  移植=FAF
- `/pattern[2]`: 原版=<缺失>  移植= F 
- `/result/count`: 原版=<缺失>  移植=1
- `/result/keepingNBT`: 原版=True  移植=<缺失>
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=25  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\spider_darkmage_chestplate.json
- `/activation_item/item`: 原版=goety_revelation:spider_chestplate  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/conditions/name/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/name/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/conditions/type`: 原版=forge:not  移植=<缺失>
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=30  移植=<缺失>
- `/group`: 原版=<缺失>  移植=spider_darkmage_armor
- `/ingredients[0]/item`: 原版=goety:spider_nest  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:mystic_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:occult_fabric  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:occult_fabric  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[6]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[7]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:spider_chestplate
- `/key/F/item`: 原版=<缺失>  移植=goety_revelation:spider_fang
- `/pattern[0]`: 原版=<缺失>  移植= F 
- `/pattern[1]`: 原版=<缺失>  移植=FAF
- `/pattern[2]`: 原版=<缺失>  移植= F 
- `/result/count`: 原版=<缺失>  移植=1
- `/result/keepingNBT`: 原版=True  移植=<缺失>
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=25  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\spider_darkmage_helmet.json
- `/activation_item/item`: 原版=goety_revelation:spider_helmet  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/conditions/name/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/name/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/conditions/type`: 原版=forge:not  移植=<缺失>
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=30  移植=<缺失>
- `/group`: 原版=<缺失>  移植=spider_darkmage_armor
- `/ingredients[0]/item`: 原版=goety:spider_nest  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:mystic_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:occult_fabric  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:occult_fabric  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:spider_helmet
- `/key/F/item`: 原版=<缺失>  移植=goety_revelation:spider_fang
- `/pattern[0]`: 原版=<缺失>  移植= F 
- `/pattern[1]`: 原版=<缺失>  移植=FAF
- `/pattern[2]`: 原版=<缺失>  移植= F 
- `/result/count`: 原版=<缺失>  移植=1
- `/result/keepingNBT`: 原版=True  移植=<缺失>
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=25  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\spider_darkmage_leggings.json
- `/activation_item/item`: 原版=goety_revelation:spider_leggings  移植=<缺失>
- `/category`: 原版=<缺失>  移植=equipment
- `/conditions/name/modid`: 原版=irons_spellbooks  移植=<缺失>
- `/conditions/name/type`: 原版=forge:mod_loaded  移植=<缺失>
- `/conditions/type`: 原版=forge:not  移植=<缺失>
- `/craftType`: 原版=master_forge  移植=<缺失>
- `/duration`: 原版=30  移植=<缺失>
- `/group`: 原版=<缺失>  移植=spider_darkmage_armor
- `/ingredients[0]/item`: 原版=goety:spider_nest  移植=<缺失>
- `/ingredients[1]/item`: 原版=goety:mystic_core  移植=<缺失>
- `/ingredients[2]/item`: 原版=goety:occult_fabric  移植=<缺失>
- `/ingredients[3]/item`: 原版=goety:occult_fabric  移植=<缺失>
- `/ingredients[4]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/ingredients[5]/item`: 原版=goety:dark_ingot  移植=<缺失>
- `/key/A/item`: 原版=<缺失>  移植=goety_revelation:spider_leggings
- `/key/F/item`: 原版=<缺失>  移植=goety_revelation:spider_fang
- `/pattern[0]`: 原版=<缺失>  移植= F 
- `/pattern[1]`: 原版=<缺失>  移植=FAF
- `/pattern[2]`: 原版=<缺失>  移植= F 
- `/result/count`: 原版=<缺失>  移植=1
- `/result/keepingNBT`: 原版=True  移植=<缺失>
- `/ritual_type`: 原版=goety:craft  移植=<缺失>
- `/soulCost`: 原版=25  移植=<缺失>
- `/type`: 原版=goety:ritual  移植=minecraft:crafting_shaped

## recipe\spider_helmet.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\spider_leggings.json
- `/result/keepingNBT`: 原版=True  移植=<缺失>

## recipe\summon_apostle_servant.json
- `/entity_to_summon`: 原版=revelationfix:apostle_servant  移植=goety_revelation:apostle_servant
- `/ingredients[2]/item`: 原版=<缺失>  移植=minecraft:bow
- `/ingredients[2]/tag`: 原版=forge:tools/bows  移植=<缺失>

## recipe\the_end_ritual.json
- `/entity_to_sacrifice/tag`: 原版=revelationfix:player  移植=goety_revelation:player
- `/result/components/minecraft:enchantments/levels/minecraft:binding_curse`: 原版=<缺失>  移植=1

## recipe\valettein.json
- `/result/count`: 原版=<缺失>  移植=1

## recipe\enchant\reality_piercer.json
- `/activation_item/item`: 原版=<缺失>  移植=minecraft:book
- `/activation_item[0]/item`: 原版=minecraft:book  移植=<缺失>
- `/activation_item[1]/enchantment`: 原版=goety_revelation:reality_piercer  移植=<缺失>
- `/activation_item[1]/level/max`: 原版=2  移植=<缺失>
- `/activation_item[1]/level/min`: 原版=0  移植=<缺失>
- `/activation_item[1]/type`: 原版=goety_revelation:enchantment  移植=<缺失>
- `/enchant/level/max`: 原版=2  移植=<缺失>
- `/enchant/level/min`: 原版=0  移植=<缺失>
- `/ingredients[1]/components/minecraft:potion_contents/potion`: 原版=<缺失>  移植=goety_revelation:strong_counterspell
- `/ingredients[1]/item`: 原版=minecraft:potion  移植=<缺失>
- `/ingredients[1]/items`: 原版=<缺失>  移植=minecraft:potion
- `/ingredients[1]/nbt`: 原版={"Potion":"revelationfix:strong_counterspell"}  移植=<缺失>
- `/ingredients[1]/type`: 原版=forge:nbt  移植=neoforge:components

## recipe\enchant\reality_piercer_lvl4.json
- `/activation_item/components/minecraft:stored_enchantments/levels/goety_revelation:reality_piercer`: 原版=<缺失>  移植=3
- `/activation_item/enchantment`: 原版=goety_revelation:reality_piercer  移植=<缺失>
- `/activation_item/items`: 原版=<缺失>  移植=minecraft:enchanted_book
- `/activation_item/level`: 原版=3  移植=<缺失>
- `/activation_item/type`: 原版=goety_revelation:enchantment  移植=neoforge:components
- `/enchant/level`: 原版=3  移植=<缺失>
- `/enchantment`: 原版=goety_revelation:reality_piercer  移植=<缺失>
- `/result/components/minecraft:stored_enchantments/levels/goety_revelation:reality_piercer`: 原版=<缺失>  移植=4
- `/ritual_type`: 原版=goety:enchant  移植=goety:craft
- `/xpLevelCost`: 原版=10  移植=<缺失>

## recipe\enchant\reality_piercer_lvl5.json
- `/activation_item/components/minecraft:stored_enchantments/levels/goety_revelation:reality_piercer`: 原版=<缺失>  移植=4
- `/activation_item/enchantment`: 原版=goety_revelation:reality_piercer  移植=<缺失>
- `/activation_item/items`: 原版=<缺失>  移植=minecraft:enchanted_book
- `/activation_item/level`: 原版=4  移植=<缺失>
- `/activation_item/type`: 原版=goety_revelation:enchantment  移植=neoforge:components
- `/enchant/level`: 原版=4  移植=<缺失>
- `/enchantment`: 原版=goety_revelation:reality_piercer  移植=<缺失>
- `/result/components/minecraft:stored_enchantments/levels/goety_revelation:reality_piercer`: 原版=<缺失>  移植=5
- `/ritual_type`: 原版=goety:enchant  移植=goety:craft
- `/xpLevelCost`: 原版=10  移植=<缺失>

