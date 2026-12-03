package com.reborn.forbidden.items.scribes;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import thaumcraft.api.IScribeTools;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.config.ConfigItems;
import thaumcraft.common.lib.capabilities.IPlayerKnowledge;
import thaumcraft.common.lib.network.PacketHandler;
import thaumcraft.common.lib.network.playerdata.PacketAspectPool;
import thaumcraft.common.lib.research.ResearchManager;

/**
 * Crystal Scribing Tools. Writes like an ordinary inkwell and soaks up knowledge
 * while doing it; once the ink runs out the crystal can be cracked open for
 * research points, turning back into plain scribing tools.
 */
public class ItemCrystalwell extends Item implements IScribeTools {

    public ItemCrystalwell() {
        setMaxStackSize(1);
        setMaxDamage(100);
        setNoRepair();
    }

    /** Drained crystals keep a permanent enchantment glint so they are obvious. */
    @Override
    public boolean hasEffect(ItemStack stack) {
        return isDrained(stack);
    }

    private static boolean isDrained(ItemStack stack) {
        return stack.getItemDamage() >= stack.getMaxDamage();
    }

    /**
     * Delegate the "two adjacent tables become a research table" interaction to
     * the vanilla inkwell, so the crystal tools behave exactly like it.
     */
    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        return ConfigItems.itemInkwell.onItemUseFirst(player, world, pos, side, hitX, hitY, hitZ, hand);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!isDrained(stack)) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }
        if (!world.isRemote) {
            IPlayerKnowledge knowledge = ResearchManager.getResearchData(player);
            if (knowledge != null) {
                // "usually one to four points of each aspect"
                for (Aspect aspect : Aspect.getPrimalAspects()) {
                    int amount = Math.min(1 + world.rand.nextInt(4), Short.MAX_VALUE - knowledge.getAspectPoolFor(aspect));
                    if (amount > 0 && knowledge.addAspectPool(aspect, amount) && player instanceof EntityPlayerMP) {
                        PacketHandler.INSTANCE.sendTo(new PacketAspectPool(aspect.getTag(), (short) amount,
                                knowledge.getAspectPoolFor(aspect)), (EntityPlayerMP) player);
                    }
                }
                ResearchManager.updateCache(player);
            }
            stack = new ItemStack(ConfigItems.itemInkwell);
            world.playSound(null, player.posX, player.posY, player.posZ,
                    net.minecraft.init.SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 0.7F, 1.1F);
            player.sendStatusMessage(
                    new TextComponentTranslation("chat.forbiddenmagicreborn.crystalwell.drained"), true);
        }
        player.swingArm(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
