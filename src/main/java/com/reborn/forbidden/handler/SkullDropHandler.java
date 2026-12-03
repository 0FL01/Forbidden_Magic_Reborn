package com.reborn.forbidden.handler;

import com.reborn.forbidden.ForbiddenReborn;
import com.reborn.forbidden.items.tools.ItemSkullAxe;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityWitherSkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Skull taking. Killing a supported mob with the Axe of the Skulltaker has a
 * chance to drop its head:
 *
 * <ul>
 *   <li>wither skeleton skull - 25.6%, the figure the original wiki lists;</li>
 *   <li>skeleton / zombie / creeper / player - 10%.</li>
 * </ul>
 *
 * Vanilla already drops wither skulls at 2.5%, so this stacks on top of it rather
 * than replacing it.
 */
@Mod.EventBusSubscriber(modid = ForbiddenReborn.MODID)
public final class SkullDropHandler {

    private static final float WITHER_SKULL_CHANCE = 0.256F;
    private static final float DEFAULT_CHANCE = 0.10F;

    private SkullDropHandler() {
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase victim = event.getEntityLiving();
        if (victim == null || victim.world == null || victim.world.isRemote) {
            return;
        }
        Entity killer = event.getSource().getTrueSource();
        if (!(killer instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) killer;
        if (!(player.getHeldItemMainhand().getItem() instanceof ItemSkullAxe)
                && !(player.getHeldItemOffhand().getItem() instanceof ItemSkullAxe)) {
            return;
        }
        ItemStack head = headOf(victim);
        if (head.isEmpty()) {
            return;
        }
        float chance = victim instanceof EntityWitherSkeleton ? WITHER_SKULL_CHANCE : DEFAULT_CHANCE;
        if (victim.world.rand.nextFloat() >= chance) {
            return;
        }
        event.getDrops().add(new EntityItem(
                victim.world,
                victim.posX,
                victim.posY + 0.5D,
                victim.posZ,
                head
        ));
    }

    private static ItemStack headOf(EntityLivingBase victim) {
        // Wither skeleton first: it must not fall through to the plain skeleton case.
        if (victim instanceof EntityWitherSkeleton) {
            return new ItemStack(Items.SKULL, 1, 1);
        }
        if (victim instanceof EntitySkeleton) {
            return new ItemStack(Items.SKULL, 1, 0);
        }
        if (victim instanceof EntityCreeper) {
            return new ItemStack(Items.SKULL, 1, 4);
        }
        if (victim instanceof EntityZombie) {
            return new ItemStack(Items.SKULL, 1, 2);
        }
        if (victim instanceof EntityPlayer) {
            return playerHead((EntityPlayer) victim);
        }
        return ItemStack.EMPTY;
    }

    /** Metadata 3 needs a SkullOwner tag, otherwise it renders as Steve. */
    private static ItemStack playerHead(EntityPlayer player) {
        ItemStack head = new ItemStack(Items.SKULL, 1, 3);
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagCompound owner = new NBTTagCompound();
        owner.setString("Name", player.getGameProfile().getName());
        tag.setTag("SkullOwner", owner);
        head.setTagCompound(tag);
        return head;
    }
}
