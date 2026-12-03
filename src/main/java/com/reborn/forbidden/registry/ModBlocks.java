package com.reborn.forbidden.registry;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.blocks.BlockArcaneCake;
import com.reborn.forbidden.blocks.BlockInkFlower;
import com.reborn.forbidden.blocks.BlockRoseBush;
import com.reborn.forbidden.blocks.BlockStarBlock;
import com.reborn.forbidden.blocks.BlockTaintBrick;
import com.reborn.forbidden.blocks.BlockTaintLeaves;
import com.reborn.forbidden.blocks.BlockTaintLog;
import com.reborn.forbidden.blocks.BlockTaintPlanks;
import com.reborn.forbidden.blocks.BlockTaintSapling;
import com.reborn.forbidden.blocks.BlockTaintStone;
import com.reborn.forbidden.blocks.BlockWrathCage;
import com.reborn.forbidden.tiles.TileWrathCage;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistry;

@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class ModBlocks {

    public static Block wrathCage;
    public static Block arcaneCake;
    public static Block starBlock;
    public static Block taintLog;
    public static Block taintPlanks;
    public static Block taintLeaves;
    public static Block taintSapling;
    public static Block taintStone;
    public static Block taintBrick;
    public static Block roseBush;
    public static BlockInkFlower inkFlower;

    private ModBlocks() {
    }

    @SubscribeEvent
    public static void onRegisterBlocks(RegistryEvent.Register<Block> event) {
        IForgeRegistry<Block> reg = event.getRegistry();

        wrathCage = register(reg, new BlockWrathCage(), "wrath_cage");
        arcaneCake = register(reg, new BlockArcaneCake(), "arcane_cake");
        starBlock = register(reg, new BlockStarBlock(), "star_block");
        taintLog = register(reg, new BlockTaintLog(), "taint_log");
        taintPlanks = register(reg, new BlockTaintPlanks(), "taint_planks");
        taintLeaves = register(reg, new BlockTaintLeaves(), "taint_leaves");
        taintSapling = register(reg, new BlockTaintSapling(), "taint_sapling");
        taintStone = register(reg, new BlockTaintStone(), "taint_stone");
        taintBrick = register(reg, new BlockTaintBrick(), "taint_stone_brick");
        roseBush = register(reg, new BlockRoseBush(), "rose_bush");
        inkFlower = (BlockInkFlower) register(reg, new BlockInkFlower(), "ink_flower");

        GameRegistry.registerTileEntity(TileWrathCage.class,
                new ResourceLocation(ForbiddenReborn.MODID, "wrath_cage"));
    }

    private static Block register(IForgeRegistry<Block> reg, Block block, String name) {
        block.setRegistryName(ForbiddenReborn.MODID, name);
        block.setTranslationKey(ForbiddenReborn.MODID + "." + name);
        // ItemBlock.getCreativeTab() returns the *block's* tab, so setting it on
        // the ItemBlock is ignored. Block's default is null, which puts the item
        // in no tab at all - only the creative search tab would list it.
        block.setCreativeTab(ModItems.TAB);
        reg.register(block);
        return block;
    }

    @SubscribeEvent
    public static void onRegisterItemBlocks(RegistryEvent.Register<Item> event) {
        registerItemBlock(event, wrathCage);
        registerItemBlock(event, arcaneCake);
        registerItemBlock(event, starBlock);
        registerItemBlock(event, taintLog);
        registerItemBlock(event, taintPlanks);
        registerItemBlock(event, taintLeaves);
        registerItemBlock(event, taintSapling);
        registerItemBlock(event, taintStone);
        registerItemBlock(event, taintBrick);
        registerItemBlock(event, roseBush);
        registerItemBlock(event, inkFlower);
    }

    private static void registerItemBlock(RegistryEvent.Register<Item> event, Block block) {
        if (block == null) {
            return;
        }
        ItemBlock itemBlock = block == taintStone ? new BlockTaintStone.StoneItem(block) : new ItemBlock(block);
        itemBlock.setRegistryName(block.getRegistryName());
        // ItemBlock defaults to the block's tab (BUILDING_BLOCKS); pull it into ours.
        itemBlock.setCreativeTab(ModItems.TAB);
        event.getRegistry().register(itemBlock);
    }
}
