package mekanism.common.recipe.impl;

import java.util.Map;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.common.recipe.DataGenIngredients;
import mekanism.common.Mekanism;
import mekanism.common.recipe.ISubRecipeProvider;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismItems;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.resource.ResourceType;
import mekanism.common.tags.MekanismTags;
import mekanism.common.util.RegistryUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.neoforged.neoforge.common.Tags;

class EnrichingRecipeProvider implements ISubRecipeProvider {

    @Override
    public void addRecipes(RecipeOutput consumer, HolderLookup.Provider registries) {
        String basePath = "enriching/";
        addEnrichingConversionRecipes(consumer, basePath + "conversion/");
        addEnrichingDeoxidizingRecipes(consumer, basePath + "deoxidizing/");
        addEnrichingDyeRecipes(consumer, basePath + "dye/");
        addEnrichingEnrichedRecipes(consumer, basePath + "enriched/");
        //Charcoal
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(MekanismTags.Items.DUSTS_CHARCOAL),
              new ItemStack(Items.CHARCOAL)
        ).build(consumer, Mekanism.rl(basePath + "charcoal"));
        //Charcoal dust
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(MekanismTags.Items.DUSTS_WOOD, 8),
              MekanismItems.CHARCOAL_DUST.asStack()
        ).build(consumer, Mekanism.rl(basePath + "charcoal_dust"));
        //Clay ball
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CLAY),
              new ItemStack(Items.CLAY_BALL, 4)
        ).build(consumer, Mekanism.rl(basePath + "clay_ball"));
        //Glowstone dust
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.GLOWSTONE),
              new ItemStack(Items.GLOWSTONE_DUST, 4)
        ).build(consumer, Mekanism.rl(basePath + "glowstone_dust"));
        //HDPE Sheet
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(MekanismItems.HDPE_PELLET, 3),
              MekanismItems.HDPE_SHEET.asStack()
        ).build(consumer, Mekanism.rl(basePath + "hdpe_sheet"));
        //Salt
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(MekanismBlocks.SALT_BLOCK),
              MekanismItems.SALT.asStack(4)
        ).build(consumer, Mekanism.rl(basePath + "salt"));
        //String
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.COBWEB),
              new ItemStack(Items.STRING, 9)//Value based on bedrock crafting recipe
        ).build(consumer, Mekanism.rl(basePath + "string"));
    }

    private void addEnrichingConversionRecipes(RecipeOutput consumer, String basePath) {
        addEnrichingMudConversionRecipes(consumer, basePath + "mud/");
        addEnrichingStoneConversionRecipes(consumer, basePath + "stone/");
        addEnrichingTuffConversionRecipes(consumer, basePath + "tuff/");
        addEnrichingBlackstoneConversionRecipes(consumer, basePath + "blackstone/");
        addEnrichingDeepslateConversionRecipes(consumer, basePath + "deepslate/");
        addEnrichingQuartzRecipes(consumer, basePath + "quartz/");
        addEnrichingGraniteRecipes(consumer, basePath + "granite/");
        addEnrichingDioriteRecipes(consumer, basePath + "diorite/");
        addEnrichingAndesiteRecipes(consumer, basePath + "andesite/");
        addEnrichingMossyConversionRecipes(consumer, basePath + "mossy/");
        //Purpur Pillar -> Purpur Block
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.PURPUR_BLOCK),
              new ItemStack(Items.PURPUR_PILLAR)
        ).build(consumer, Mekanism.rl(basePath + "purpur_pillar_from_block"));
        //Gravel -> flint
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Tags.Items.GRAVELS),
              new ItemStack(Items.FLINT)
        ).build(consumer, Mekanism.rl(basePath + "gravel_to_flint"));
        //Gunpowder -> flint
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Tags.Items.GUNPOWDERS),
              new ItemStack(Items.FLINT)
        ).build(consumer, Mekanism.rl(basePath + "gunpowder_to_flint"));
        //Sand -> gravel
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Tags.Items.SANDS),
              new ItemStack(Items.GRAVEL)
        ).build(consumer, Mekanism.rl(basePath + "sand_to_gravel"));
        //Soul Sand -> soul soil
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.SOUL_SAND),
              new ItemStack(Items.SOUL_SOIL)
        ).build(consumer, Mekanism.rl(basePath + "soul_sand_to_soul_soil"));
        //Sulfur -> gunpowder
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(MekanismTags.Items.DUSTS_SULFUR),
              new ItemStack(Items.GUNPOWDER)
        ).build(consumer, Mekanism.rl(basePath + "sulfur_to_gunpowder"));
        //Basalt or Smooth -> polished basalt
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.BASALT,
                    Items.SMOOTH_BASALT
              ),
              new ItemStack(Items.POLISHED_BASALT)
        ).build(consumer, Mekanism.rl(basePath + "basalt_or_smooth_to_polished_basalt"));
        //Cracked nether bricks -> nether bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CRACKED_NETHER_BRICKS),
              new ItemStack(Items.NETHER_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "cracked_nether_bricks_to_nether_bricks"));
        //Nether bricks -> chiseled nether bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.NETHER_BRICKS),
              new ItemStack(Items.CHISELED_NETHER_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "nether_bricks_to_chiseled_nether_bricks"));
    }

    private void addEnrichingMudConversionRecipes(RecipeOutput consumer, String basePath) {
        //Mud -> clay
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MUD),
              new ItemStack(Items.CLAY)
        ).build(consumer, Mekanism.rl(basePath + "to_clay"));
        //Packed mud -> mud bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.PACKED_MUD),
              new ItemStack(Items.MUD_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "packed_to_bricks"));
    }

    private void addEnrichingStoneConversionRecipes(RecipeOutput consumer, String basePath) {
        //Stone -> cracked stone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.STONE),
              new ItemStack(Items.CRACKED_STONE_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "to_cracked_bricks"));
        //Cracked stone bricks -> stone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CRACKED_STONE_BRICKS),
              new ItemStack(Items.STONE_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "cracked_bricks_to_bricks"));
        //Stone bricks -> chiseled stone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.STONE_BRICKS),
              new ItemStack(Items.CHISELED_STONE_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "bricks_to_chiseled_bricks"));
    }

    private void addEnrichingTuffConversionRecipes(RecipeOutput consumer, String basePath) {
        //Tuff -> Polished Tuff
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.TUFF),
              new ItemStack(Items.POLISHED_TUFF)
        ).build(consumer, Mekanism.rl(basePath + "to_polished"));
        //Tuff Stairs -> Polished Tuff Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.TUFF_STAIRS),
              new ItemStack(Items.POLISHED_TUFF_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "stairs_to_polished"));
        //Tuff Slabs -> Polished Tuff Slabs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.TUFF_SLAB),
              new ItemStack(Items.POLISHED_TUFF_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "slabs_to_polished"));
        //Tuff Walls -> Polished Tuff Walls
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.TUFF_WALL),
              new ItemStack(Items.POLISHED_TUFF_WALL)
        ).build(consumer, Mekanism.rl(basePath + "wall_to_polished"));

        //Polished Tuff -> Tuff Bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_TUFF),
              new ItemStack(Items.TUFF_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "polished_to_brick"));
        //Polished Tuff Stairs -> Tuff Brick Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_TUFF_STAIRS),
              new ItemStack(Items.TUFF_BRICK_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "polished_stairs_to_brick"));
        //Polished Tuff Slabs -> Tuff Brick Slabs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_TUFF_SLAB),
              new ItemStack(Items.TUFF_BRICK_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "polished_slabs_to_brick"));
        //Polished Tuff Walls -> Tuff Brick Walls
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_TUFF_WALL),
              new ItemStack(Items.TUFF_BRICK_WALL)
        ).build(consumer, Mekanism.rl(basePath + "polished_wall_to_brick"));

        //Tuff Bricks -> Chiseled Tuff
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.TUFF_BRICKS),
              new ItemStack(Items.CHISELED_TUFF)
        ).build(consumer, Mekanism.rl(basePath + "brick_to_chiseled"));

        //Chiseled Tuff -> Tuff
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CHISELED_TUFF),
              new ItemStack(Items.TUFF)
        ).build(consumer, Mekanism.rl(basePath + "from_chiseled"));
        //Tuff Brick Stairs -> Tuff Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.TUFF_BRICK_STAIRS),
              new ItemStack(Items.TUFF_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "stairs_from_brick"));
        //Tuff Brick Slabs -> Tuff Slabs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.TUFF_BRICK_SLAB),
              new ItemStack(Items.TUFF_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "slab_from_brick"));
        //Tuff Brick Walls -> Tuff Walls
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.TUFF_BRICK_WALL),
              new ItemStack(Items.TUFF_WALL)
        ).build(consumer, Mekanism.rl(basePath + "wall_from_brick"));
    }

    private void addEnrichingDeepslateConversionRecipes(RecipeOutput consumer, String basePath) {
        //Cobbled Deepslate -> Deepslate
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Tags.Items.COBBLESTONES_DEEPSLATE),
              new ItemStack(Items.DEEPSLATE)
        ).build(consumer, Mekanism.rl(basePath + "from_cobbled"));
        //Cobbled Deepslate Stairs -> Polished Deepslate Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.COBBLED_DEEPSLATE_STAIRS),
              new ItemStack(Items.POLISHED_DEEPSLATE_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "cobbled_stairs_to_polished"));
        //Cobbled Deepslate Slabs -> Polished Deepslate Slabs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.COBBLED_DEEPSLATE_SLAB),
              new ItemStack(Items.POLISHED_DEEPSLATE_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "cobbled_slabs_to_polished"));
        //Cobbled Deepslate Wall -> Polished Deepslate Wall
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.COBBLED_DEEPSLATE_WALL),
              new ItemStack(Items.POLISHED_DEEPSLATE_WALL)
        ).build(consumer, Mekanism.rl(basePath + "cobbled_wall_to_polished"));

        //Deepslate -> Polished Deepslate
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DEEPSLATE),
              new ItemStack(Items.POLISHED_DEEPSLATE)
        ).build(consumer, Mekanism.rl(basePath + "to_polished"));
        //Polished Deepslate -> Chiseled Deepslate
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_DEEPSLATE),
              new ItemStack(Items.CHISELED_DEEPSLATE)
        ).build(consumer, Mekanism.rl(basePath + "polished_chiseled"));
        //Chiseled Deepslate -> Cracked Deepslate Tiles
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CHISELED_DEEPSLATE),
              new ItemStack(Items.CRACKED_DEEPSLATE_TILES)
        ).build(consumer, Mekanism.rl(basePath + "chiseled_to_cracked_tile"));
        //Cracked Deepslate Tiles -> Deepslate Tiles
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CRACKED_DEEPSLATE_TILES),
              new ItemStack(Items.DEEPSLATE_TILES)
        ).build(consumer, Mekanism.rl(basePath + "cracked_tile_to_tile"));
        //Deepslate Tiles -> Cracked Deepslate Bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DEEPSLATE_TILES),
              new ItemStack(Items.CRACKED_DEEPSLATE_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "tiles_to_cracked_bricks"));
        //Cracked Deepslate Bricks -> Deepslate Bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CRACKED_DEEPSLATE_BRICKS),
              new ItemStack(Items.DEEPSLATE_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "cracked_bricks_to_bricks"));

        //Deepslate Tile Stairs -> Deepslate Brick Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DEEPSLATE_TILE_STAIRS),
              new ItemStack(Items.DEEPSLATE_BRICK_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "tile_stairs_to_brick"));
        //Deepslate Tile Slabs -> Deepslate Brick Slabs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DEEPSLATE_TILE_SLAB),
              new ItemStack(Items.DEEPSLATE_BRICK_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "tile_slabs_to_brick"));
        //Deepslate Tile Wall -> Deepslate Brick Wall
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DEEPSLATE_TILE_WALL),
              new ItemStack(Items.DEEPSLATE_BRICK_WALL)
        ).build(consumer, Mekanism.rl(basePath + "tile_wall_to_brick"));

        //Polished Deepslate Stairs -> Deepslate Tile Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_DEEPSLATE_STAIRS),
              new ItemStack(Items.DEEPSLATE_TILE_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "polished_stairs_to_tile"));
        //Polished Deepslate Slabs -> Deepslate Tile Slabs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_DEEPSLATE_SLAB),
              new ItemStack(Items.DEEPSLATE_TILE_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "polished_slabs_to_tile"));
        //Polished Deepslate Wall -> Deepslate Tile Wall
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_DEEPSLATE_WALL),
              new ItemStack(Items.DEEPSLATE_TILE_WALL)
        ).build(consumer, Mekanism.rl(basePath + "polished_wall_to_tile"));
    }

    private void addEnrichingBlackstoneConversionRecipes(RecipeOutput consumer, String basePath) {
        //Polished blackstone -> cracked polished blackstone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_BLACKSTONE),
              new ItemStack(Items.CRACKED_POLISHED_BLACKSTONE_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "to_cracked_bricks"));
        //Cracked polished blackstone bricks -> polished blackstone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CRACKED_POLISHED_BLACKSTONE_BRICKS),
              new ItemStack(Items.POLISHED_BLACKSTONE_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "cracked_bricks_to_bricks"));
        //Polished blackstone bricks -> chiseled polished blackstone bricks
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.POLISHED_BLACKSTONE_BRICKS),
              new ItemStack(Items.CHISELED_POLISHED_BLACKSTONE)
        ).build(consumer, Mekanism.rl(basePath + "bricks_to_chiseled_bricks"));
    }

    private void addEnrichingGraniteRecipes(RecipeOutput consumer, String basePath) {
        //Granite -> Polished Granite
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.GRANITE),
              new ItemStack(Items.POLISHED_GRANITE)
        ).build(consumer, Mekanism.rl(basePath + "to_polished"));
        //Granite Stairs -> Polished Granite Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.GRANITE_STAIRS),
              new ItemStack(Items.POLISHED_GRANITE_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "stairs_to_polished_stairs"));
        //Granite Slab -> Polished Granite Slab
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.GRANITE_SLAB),
              new ItemStack(Items.POLISHED_GRANITE_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "slab_to_polished_slab"));
    }

    private void addEnrichingDioriteRecipes(RecipeOutput consumer, String basePath) {
        //Diorite -> Polished Diorite
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DIORITE),
              new ItemStack(Items.POLISHED_DIORITE)
        ).build(consumer, Mekanism.rl(basePath + "to_polished"));
        //Diorite Stairs -> Polished Granite Diorite
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DIORITE_STAIRS),
              new ItemStack(Items.POLISHED_DIORITE_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "stairs_to_polished_stairs"));
        //Diorite Slab -> Polished Diorite Slab
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DIORITE_SLAB),
              new ItemStack(Items.POLISHED_DIORITE_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "slab_to_polished_slab"));
    }

    private void addEnrichingAndesiteRecipes(RecipeOutput consumer, String basePath) {
        //Andesite -> Polished Andesite
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.ANDESITE),
              new ItemStack(Items.POLISHED_ANDESITE)
        ).build(consumer, Mekanism.rl(basePath + "to_polished"));
        //Polished Andesite Stairs -> Andesite Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.ANDESITE_STAIRS),
              new ItemStack(Items.POLISHED_ANDESITE_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "stairs_to_polished_stairs"));
        //Polished Andesite Slab -> Andesite Slab
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.ANDESITE_SLAB),
              new ItemStack(Items.POLISHED_ANDESITE_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "slab_to_polished_slab"));
    }

    private void addEnrichingQuartzRecipes(RecipeOutput consumer, String basePath) {
        //Quartz Block -> Quartz Item
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.QUARTZ_BLOCK,
                    Items.QUARTZ_BRICKS,
                    Items.CHISELED_QUARTZ_BLOCK,
                    Items.QUARTZ_PILLAR
              ),
              new ItemStack(Items.QUARTZ, 4)
        ).build(consumer, Mekanism.rl(basePath + "to_item"));
        //Smooth Quartz Block -> Quartz Block
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.SMOOTH_QUARTZ),
              new ItemStack(Items.QUARTZ_BLOCK)
        ).build(consumer, Mekanism.rl(basePath + "from_smooth_quartz"));
        //Smooth Quartz Slab -> Quartz Slab
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.SMOOTH_QUARTZ_SLAB),
              new ItemStack(Items.QUARTZ_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "smooth_slab_to_slab"));
        //Smooth Quartz Stairs -> Quartz Stairs
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.SMOOTH_QUARTZ_STAIRS),
              new ItemStack(Items.QUARTZ_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "smooth_stairs_to_stairs"));
    }

    private void addEnrichingMossyConversionRecipes(RecipeOutput consumer, String basePath) {
        //Mossy Stone Brick -> Stone Brick recipes
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MOSSY_STONE_BRICKS),
              new ItemStack(Items.STONE_BRICKS)
        ).build(consumer, Mekanism.rl(basePath + "stone_bricks"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MOSSY_STONE_BRICK_STAIRS),
              new ItemStack(Items.STONE_BRICK_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "stone_brick_stairs"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MOSSY_STONE_BRICK_SLAB),
              new ItemStack(Items.STONE_BRICK_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "stone_brick_slabs"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MOSSY_STONE_BRICK_WALL),
              new ItemStack(Items.STONE_BRICK_WALL)
        ).build(consumer, Mekanism.rl(basePath + "stone_brick_walls"));
        //Mossy Cobblestone -> Cobblestone recipes
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MOSSY_COBBLESTONE),
              new ItemStack(Items.COBBLESTONE)
        ).build(consumer, Mekanism.rl(basePath + "cobblestone"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MOSSY_COBBLESTONE_STAIRS),
              new ItemStack(Items.COBBLESTONE_STAIRS)
        ).build(consumer, Mekanism.rl(basePath + "cobblestone_stairs"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MOSSY_COBBLESTONE_SLAB),
              new ItemStack(Items.COBBLESTONE_SLAB)
        ).build(consumer, Mekanism.rl(basePath + "cobblestone_slabs"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.MOSSY_COBBLESTONE_WALL),
              new ItemStack(Items.COBBLESTONE_WALL)
        ).build(consumer, Mekanism.rl(basePath + "cobblestone_walls"));
    }

    private void addEnrichingDeoxidizingRecipes(RecipeOutput consumer, String basePath) {
        //Generate baseline recipes from weathering recipe set
        for (Map.Entry<Block, Block> entry : WeatheringCopper.PREVIOUS_BY_BLOCK.get().entrySet()) {
            Block result = entry.getValue();
            ItemStackToItemStackRecipeBuilder.enriching(
                  DataGenIngredients.item().from(entry.getKey()),
                  new ItemStack(result)
            ).build(consumer, Mekanism.rl(basePath + RegistryUtils.getPath(result)));
        }
    }

    private void addEnrichingDyeRecipes(RecipeOutput consumer, String basePath) {
        //Red
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.ROSE_BUSH),
              new ItemStack(Items.DYE.red(), 4)
        ).build(consumer, Mekanism.rl(basePath + "large_red"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.BEETROOT,
                    Items.POPPY,
                    Items.RED_TULIP
              ),
              new ItemStack(Items.DYE.red(), 2)
        ).build(consumer, Mekanism.rl(basePath + "small_red"));
        //Cyan
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.PITCHER_PLANT),
              new ItemStack(Items.DYE.cyan(), 4)
        ).build(consumer, Mekanism.rl(basePath + "large_cyan"));
        //Green
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.CACTUS),
              new ItemStack(Items.DYE.green(), 2)
        ).build(consumer, Mekanism.rl(basePath + "green"));
        //Light gray
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.OXEYE_DAISY,
                    Items.AZURE_BLUET,
                    Items.WHITE_TULIP
              ),
              new ItemStack(Items.DYE.lightGray(), 2)
        ).build(consumer, Mekanism.rl(basePath + "light_gray"));
        //Pink
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.PEONY),
              new ItemStack(Items.DYE.pink(), 4)
        ).build(consumer, Mekanism.rl(basePath + "large_pink"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.PINK_TULIP,
                    Items.PINK_PETALS
              ),
              new ItemStack(Items.DYE.pink(), 2)
        ).build(consumer, Mekanism.rl(basePath + "small_pink"));
        //Lime
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.SEA_PICKLE),
              new ItemStack(Items.DYE.lime(), 2)
        ).build(consumer, Mekanism.rl(basePath + "lime"));
        //Yellow
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.SUNFLOWER),
              new ItemStack(Items.DYE.yellow(), 4)
        ).build(consumer, Mekanism.rl(basePath + "large_yellow"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.DANDELION),
              new ItemStack(Items.DYE.yellow(), 2)
        ).build(consumer, Mekanism.rl(basePath + "small_yellow"));
        //Light blue
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.BLUE_ORCHID),
              new ItemStack(Items.DYE.lightBlue(), 2)
        ).build(consumer, Mekanism.rl(basePath + "light_blue"));
        //Magenta
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.LILAC),
              new ItemStack(Items.DYE.magenta(), 4)
        ).build(consumer, Mekanism.rl(basePath + "large_magenta"));
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.ALLIUM),
              new ItemStack(Items.DYE.magenta(), 2)
        ).build(consumer, Mekanism.rl(basePath + "small_magenta"));
        //Orange
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.ORANGE_TULIP,
                    Items.TORCHFLOWER
              ),
              new ItemStack(Items.DYE.orange(), 2)
        ).build(consumer, Mekanism.rl(basePath + "orange"));
        //Blue
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.CORNFLOWER,
                    Items.LAPIS_LAZULI
              ),
              new ItemStack(Items.DYE.blue(), 2)
        ).build(consumer, Mekanism.rl(basePath + "blue"));
        //Brown
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Items.COCOA_BEANS),
              new ItemStack(Items.DYE.brown(), 2)
        ).build(consumer, Mekanism.rl(basePath + "brown"));
        //Black
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.INK_SAC,
                    Items.WITHER_ROSE
              ),
              new ItemStack(Items.DYE.black(), 2)
        ).build(consumer, Mekanism.rl(basePath + "black"));
        //White
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(
                    Items.BONE_MEAL,
                    Items.LILY_OF_THE_VALLEY
              ),
              new ItemStack(Items.DYE.white(), 2)
        ).build(consumer, Mekanism.rl(basePath + "white"));
    }

    private void addEnrichingEnrichedRecipes(RecipeOutput consumer, String basePath) {
        //Carbon
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(ItemTags.COALS),
              MekanismItems.ENRICHED_CARBON.asStack()
        ).build(consumer, Mekanism.rl(basePath + "carbon"));
        //Diamond
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Tags.Items.GEMS_DIAMOND),
              MekanismItems.ENRICHED_DIAMOND.asStack()
        ).build(consumer, Mekanism.rl(basePath + "diamond"));
        //Redstone
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(Tags.Items.DUSTS_REDSTONE),
              MekanismItems.ENRICHED_REDSTONE.asStack()
        ).build(consumer, Mekanism.rl(basePath + "redstone"));
        //Refined Obsidian
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(MekanismTags.Items.DUSTS_REFINED_OBSIDIAN),
              MekanismItems.ENRICHED_OBSIDIAN.asStack()
        ).build(consumer, Mekanism.rl(basePath + "refined_obsidian"));
        //Gold
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(MekanismTags.Items.PROCESSED_RESOURCES.get(ResourceType.DUST, PrimaryResource.GOLD)),
              MekanismItems.ENRICHED_GOLD.asStack()
        ).build(consumer, Mekanism.rl(basePath + "gold"));
        //Tin
        ItemStackToItemStackRecipeBuilder.enriching(
              DataGenIngredients.item().from(MekanismTags.Items.PROCESSED_RESOURCES.get(ResourceType.DUST, PrimaryResource.TIN)),
              MekanismItems.ENRICHED_TIN.asStack()
        ).build(consumer, Mekanism.rl(basePath + "tin"));
    }
}