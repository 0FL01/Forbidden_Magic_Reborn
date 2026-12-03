package com.reborn.forbidden.tiles;

import com.reborn.forbidden.Config;
import com.reborn.forbidden.items.ItemMobCrystal;
import com.reborn.forbidden.registry.MobSpecies;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockRedstoneTorch;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.common.registry.EntityEntry;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.IAspectContainer;
import thaumcraft.api.aspects.IEssentiaTransport;

import java.lang.reflect.Constructor;

/**
 * Wrath cage spawner logic, following the original mod:
 *
 * <ul>
 *   <li>a mob crystal supplies the species, and the cage spawns 2-3 of it per
 *       cycle - faster than a vanilla spawner, but it needs fuel;</li>
 *   <li>fuel is essentia: one of the aspects tied to that species (primary /
 *       Ira / Desidia), cycled by right-clicking with the Diabolist Fork;</li>
 *   <li>essentia is pulled from an {@link IAspectContainer} directly below the
 *       cage (a jar needs no tubing), otherwise from any neighbouring
 *       {@link IEssentiaTransport};</li>
 *   <li>redstone is opt-in, see {@link Config#wrathCageRedstoneMode}. The default
 *       ignores redstone entirely, because "signal pauses it" made a lever look
 *       like it did nothing.</li>
 * </ul>
 *
 * Every failure path tells nearby players why nothing is happening, otherwise a
 * cage with a crystal but no fuel is indistinguishable from a broken block.
 */
public class TileWrathCage extends TileEntity implements ITickable {

    /** One spawn round every 3 seconds (60 ticks). */
    private static final int MIN_CYCLE = 60;
    private static final int MAX_CYCLE = 60;
    private static final int MIN_SPAWN = 2;
    private static final int MAX_SPAWN = 3;
    private static final int SPAWN_RANGE = 4;
    private static final int MAX_NEARBY = 12;

    private ItemStack crystal = ItemStack.EMPTY;
    private int aspectIndex = 0;
    private int cooldown = MIN_CYCLE;
    private long lastWarn = -200L;

    /** Client only: cached dummy entity the TESR spins inside the cage. */
    private net.minecraft.entity.Entity renderEntity;
    private String renderSpeciesId;

    public ItemStack getCrystal() {
        return crystal;
    }

    /**
     * Client-side helper for the cage renderer: builds (and caches) a dummy
     * entity of the caged species, rebuilding it whenever the species changes.
     */
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public net.minecraft.entity.Entity getRenderEntity(
            net.minecraftforge.fml.common.registry.EntityEntry entry) {
        String id = String.valueOf(entry.getRegistryName());
        if (renderEntity == null || !id.equals(renderSpeciesId)) {
            try {
                renderEntity = entry.newInstance(getWorld());
                renderSpeciesId = id;
            } catch (Exception e) {
                renderEntity = null;
                renderSpeciesId = id;
            }
        }
        return renderEntity;
    }

    public void setCrystal(ItemStack stack) {
        this.crystal = stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
        if (!this.crystal.isEmpty()) {
            this.crystal.setCount(1);
        }
        this.aspectIndex = 0;
        if (cooldown <= 0) {
            cooldown = MIN_CYCLE;
        }
        markDirty();
        sync();
    }

    /** Cycles through the species' aspects; the sheep has four, most have three. */
    public void cycleAspect() {
        Aspect[] choices = MobSpecies.aspectsFor(ItemMobCrystal.speciesEntry(crystal));
        int size = Math.max(1, choices.length);
        this.aspectIndex = Math.floorMod(this.aspectIndex + 1, size);
        markDirty();
        sync();
    }

    public Aspect currentAspect() {
        if (crystal.isEmpty()) {
            return null;
        }
        Aspect[] choices = MobSpecies.aspectsFor(ItemMobCrystal.speciesEntry(crystal));
        return choices[Math.floorMod(aspectIndex, choices.length)];
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) {
            return;
        }
        if (crystal.isEmpty()) {
            return;
        }
        EntityEntry entry = ItemMobCrystal.speciesEntry(crystal);
        if (entry == null) {
            // Crystal without usable NBT (e.g. one taken before the NBT rework).
            warn("chat.forbiddenmagicreborn.wrathcage.unsupported", null);
            return;
        }

        boolean powered = world.isBlockPowered(pos);
        if (Config.wrathCageRedstoneMode == 1 && !powered) {
            warn("chat.forbiddenmagicreborn.wrathcage.need_signal", null);
            return;
        }
        if (Config.wrathCageRedstoneMode == 2 && powered) {
            warn("chat.forbiddenmagicreborn.wrathcage.paused", null);
            return;
        }

        if (--cooldown > 0) {
            return;
        }
        cooldown = MIN_CYCLE + world.rand.nextInt(MAX_CYCLE - MIN_CYCLE + 1);

        int wanted = MIN_SPAWN + world.rand.nextInt(MAX_SPAWN - MIN_SPAWN + 1);
        AxisAlignedBB box = new AxisAlignedBB(pos).grow(SPAWN_RANGE + 2);
        Class<? extends EntityLiving> species = entry.getEntityClass().asSubclass(EntityLiving.class);
        int nearby = world.getEntitiesWithinAABB(species, box).size();
        boolean extendedSpecies = !MobSpecies.isDefaultSpecies(entry);

        for (int i = 0; i < wanted && nearby < MAX_NEARBY; i++) {
            BlockPos target = findSpawnSpot();
            if (target == null) {
                warn("chat.forbiddenmagicreborn.wrathcage.no_space", null);
                break;
            }
            EntityLiving mob = instantiate(species, world);
            if (mob == null) {
                break;
            }
            mob.setPosition(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D);
            float x = (float) mob.posX;
            float y = (float) mob.posY;
            float z = (float) mob.posZ;
            // The original roster uses the cage's clear-space rule. Extra mobs
            // can impose their own spawning conditions and initialize equipment or variants.
            if (extendedSpecies && !ForgeEventFactory.canEntitySpawnSpawner(mob, world, x, y, z, null)) {
                continue;
            }
            if (!drainEssentia()) {
                break;
            }
            if (extendedSpecies && !ForgeEventFactory.doSpecialSpawn(mob, world, x, y, z, null)) {
                mob.onInitialSpawn(world.getDifficultyForLocation(target), null);
            }
            if (world.spawnEntity(mob)) {
                nearby++;
            }
        }
        markDirty();
    }

    /**
     * Pulls one charge of the selected aspect. A container straight below wins
     * (jar without pipes); otherwise neighbouring transports are asked.
     */
    private boolean drainEssentia() {
        Aspect aspect = currentAspect();
        if (aspect == null) {
            return false;
        }
        int need = Math.max(1, Config.wrathCageEssentiaPerSpawn);

        TileEntity below = world.getTileEntity(pos.down());
        if (below instanceof IAspectContainer) {
            IAspectContainer container = (IAspectContainer) below;
            if (container.doesContainerContainAmount(aspect, need)
                    && container.takeFromContainer(aspect, need)) {
                return true;
            }
        }

        for (EnumFacing facing : EnumFacing.values()) {
            TileEntity neighbour = world.getTileEntity(pos.offset(facing));
            if (!(neighbour instanceof IEssentiaTransport)) {
                continue;
            }
            IEssentiaTransport transport = (IEssentiaTransport) neighbour;
            EnumFacing side = facing.getOpposite();
            if (!transport.canOutputTo(side) || transport.getEssentiaType(side) != aspect) {
                continue;
            }
            if (transport.takeEssentia(aspect, need, side) > 0) {
                return true;
            }
        }
        warn("chat.forbiddenmagicreborn.wrathcage.no_essentia", aspect.getName());
        return false;
    }

    /**
     * Clear-space rule requested for the cage: the 3x3 column centred on it -
     * its own layer plus the two layers above - may hold nothing except the cage
     * itself and levers. No floor check any more, so a cage on a platform or in
     * mid-air is fine as long as that pocket of air is open.
     */
    private boolean isAreaClear() {
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0 && dy == 0) {
                        continue;
                    }
                    BlockPos p = pos.add(dx, dy, dz);
                    IBlockState state = world.getBlockState(p);
                    if (isAllowedControlBlock(state.getBlock())) {
                        continue;
                    }
                    if (!state.getBlock().isAir(state, world, p)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Redstone parts may sit inside the 3x3 pocket without blocking it, so the
     * cage can be wired up with levers, buttons, dust, torches or repeaters.
     */
    private static boolean isAllowedControlBlock(Block block) {
        return block instanceof BlockLever
                || block instanceof BlockButton
                || block instanceof BlockRedstoneWire
                || block instanceof BlockRedstoneTorch
                || block instanceof BlockRedstoneDiode;
    }

    /** Spawns inside the clear 3x3 pocket, one layer above the cage. */
    private BlockPos findSpawnSpot() {
        if (!isAreaClear()) {
            return null;
        }
        int dx = world.rand.nextInt(3) - 1;
        int dz = world.rand.nextInt(3) - 1;
        BlockPos p = pos.add(dx, 1, dz);
        if (world.isAirBlock(p) && world.isAirBlock(p.up())) {
            return p;
        }
        BlockPos fallback = pos.up();
        if (world.isAirBlock(fallback) && world.isAirBlock(fallback.up())) {
            return fallback;
        }
        return null;
    }

    private static EntityLiving instantiate(Class<? extends EntityLiving> species, World world) {
        try {
            Constructor<? extends EntityLiving> ctor = species.getConstructor(World.class);
            return ctor.newInstance(world);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private void sync() {
        if (world != null && !world.isRemote) {
            world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
        }
    }

    /**
     * Action-bar hint for nearby players, throttled so a stalled cage does not
     * spam the bar every cycle.
     */
    private void warn(String key, String arg) {
        long now = world.getTotalWorldTime();
        if (now - lastWarn < 200L) {
            return;
        }
        lastWarn = now;
        for (EntityPlayer player : world.getEntitiesWithinAABB(EntityPlayer.class,
                new AxisAlignedBB(pos).grow(8.0D))) {
            if (arg == null) {
                player.sendStatusMessage(new TextComponentTranslation(key), true);
            } else {
                player.sendStatusMessage(new TextComponentTranslation(key, arg), true);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("Cooldown", cooldown);
        compound.setInteger("AspectIndex", aspectIndex);
        if (!crystal.isEmpty()) {
            compound.setTag("Crystal", crystal.writeToNBT(new NBTTagCompound()));
        }
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        cooldown = compound.getInteger("Cooldown");
        aspectIndex = compound.getInteger("AspectIndex");
        crystal = compound.hasKey("Crystal")
                ? new ItemStack(compound.getCompoundTag("Crystal"))
                : ItemStack.EMPTY;
        // The species changed: force the client renderer to rebuild its dummy
        // entity on the next frame.
        renderEntity = null;
    }

    // --- client sync -------------------------------------------------------
    // The cage TESR reads the crystal species on the CLIENT, so the TE data
    // (not just the block) must travel with the update packets.

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Override
    public net.minecraft.network.play.server.SPacketUpdateTileEntity getUpdatePacket() {
        return new net.minecraft.network.play.server.SPacketUpdateTileEntity(pos, 1, getUpdateTag());
    }

    @Override
    public void onDataPacket(net.minecraft.network.NetworkManager net,
            net.minecraft.network.play.server.SPacketUpdateTileEntity pkt) {
        readFromNBT(pkt.getNbtCompound());
    }
}
