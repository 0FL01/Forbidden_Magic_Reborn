package com.reborn.forbidden.items.tools;

import com.reborn.forbidden.registry.ModItems;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import thaumcraft.api.ThaumcraftApi;

/**
 * Riding Crop: whips mounts into a sprint, whips players into a rage, and in the
 * Nether occasionally shakes a shard of lust loose.
 */
public class ItemRidingCrop extends ItemSword {

    public ItemRidingCrop() {
        super(ThaumcraftApi.toolMatThaumium);
    }

    /** Mounts get 8 s of Speed II; players get 3 s of Speed II + Haste II. */
    private static final int MOUNT_TICKS = 160;
    private static final int PLAYER_TICKS = 60;

    @Override
    public float getAttackDamage() {
        return 4.0F;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase victim, EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        if (victim instanceof EntityPig || victim instanceof net.minecraft.entity.passive.AbstractHorse) {
            victim.addPotionEffect(new PotionEffect(MobEffects.SPEED, MOUNT_TICKS, 1));
        } else if (victim instanceof EntityPlayer || victim instanceof net.minecraft.entity.monster.EntityIronGolem) {
            victim.addPotionEffect(new PotionEffect(MobEffects.SPEED, PLAYER_TICKS, 1));
            victim.addPotionEffect(new PotionEffect(MobEffects.HASTE, PLAYER_TICKS, 1));
        }
        if (!attacker.getEntityWorld().isRemote
                && attacker.getEntityWorld().provider.getDimension() == -1
                && attacker.getEntityWorld().rand.nextInt(15) == 1) {
            victim.entityDropItem(new ItemStack(ModItems.shard, 1, ModItems.SHARD_LUST), 1.0F);
        }
        return true;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.getRidingEntity() instanceof EntityLivingBase) {
            EntityLivingBase mount = (EntityLivingBase) player.getRidingEntity();
            player.swingArm(hand);
            if (world.isRemote) {
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }
            stack.damageItem(1, player);
            mount.attackEntityFrom(DamageSource.GENERIC, 1.0F);
            mount.addPotionEffect(new PotionEffect(MobEffects.SPEED, MOUNT_TICKS, 1));
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        if (!repair.isEmpty() && repair.getItem() == Items.LEATHER) {
            return true;
        }
        return super.getIsRepairable(toRepair, repair);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        return 1.0F;
    }
}
