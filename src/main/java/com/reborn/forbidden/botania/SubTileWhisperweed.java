package com.reborn.forbidden.botania;

import java.util.List;

import com.reborn.forbidden.Config;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.AxisAlignedBB;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.Thaumcraft;
import thaumcraft.common.lib.capabilities.IPlayerKnowledge;
import thaumcraft.common.lib.network.PacketHandler;
import thaumcraft.common.lib.network.playerdata.PacketAspectPool;
import thaumcraft.common.lib.research.ResearchManager;
import vazkii.botania.api.subtile.SubTileFunctional;

/**
 * The original SubTileWhisperweed, 1:1: every 15 seconds, while bound to a
 * pool holding 6000 mana, a random player within 3 blocks gains 1-3 research
 * points of a random (92% primal, 8% compound) aspect. 20% of the bursts also
 * inflict temporary warp on that player.
 *
 * One deliberate guard the original lacked: before granting a point, the
 * player's current pool is checked. FOREVA's AspectList.add does not clamp,
 * so an unguarded +1 could wrap the serialized short past 32767 and turn a
 * huge research pool negative. Points are withheld once the pool passes
 * 30000, which the user requested explicitly.
 */
public class SubTileWhisperweed extends SubTileFunctional {

    private static final int COST = 6000;
    private static final int RANGE = 3;
    /** Research points past this cap stop being granted (overflow protection). */
    private static final int POOL_CAP = 30000;

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (redstoneSignal > 0) {
            return;
        }

        if (!supertile.getWorld().isRemote && mana >= COST && ticksExisted % 300 == 0) {
            List<EntityPlayer> players = supertile.getWorld().getEntitiesWithinAABB(EntityPlayer.class,
                    new AxisAlignedBB(getPos().add(new net.minecraft.util.math.Vec3i(-RANGE, -RANGE, -RANGE)),
                            getPos().add(new net.minecraft.util.math.Vec3i(RANGE + 1, RANGE + 1, RANGE + 1))));
            if (!players.isEmpty()) {
                EntityPlayer player = players.get(supertile.getWorld().rand.nextInt(players.size()));
                int amt = 1 + supertile.getWorld().rand.nextInt(3);
                if (supertile.getWorld().rand.nextInt(10) < 2) {
                    amt += 1 + supertile.getWorld().rand.nextInt(3);
                    Thaumcraft.addWarpToPlayer(player, 1 + supertile.getWorld().rand.nextInt(5), true);
                }

                IPlayerKnowledge knowledge = Thaumcraft.proxy.getPlayerKnowledge(player);
                for (int a = 0; a < amt; ++a) {
                    Aspect aspect;
                    if (supertile.getWorld().rand.nextInt(25) > 2) {
                        aspect = Aspect.getPrimalAspects().get(supertile.getWorld().rand.nextInt(6));
                    } else {
                        aspect = Aspect.getCompoundAspects()
                                .get(supertile.getWorld().rand.nextInt(Aspect.getCompoundAspects().size()));
                    }
                    if (knowledge.getAspectPoolFor(aspect) >= POOL_CAP) {
                        continue;
                    }
                    if (knowledge.addAspectPool(aspect, 1)) {
                        int total = knowledge.getAspectPoolFor(aspect);
                        PacketHandler.INSTANCE.sendTo(
                                new PacketAspectPool(aspect.getTag(), (short) 1, total),
                                (EntityPlayerMP) player);
                        ResearchManager.updateCache(player);
                    }
                }
                mana -= COST;
            }
        }
    }

    @Override
    public int getMaxMana() {
        return COST;
    }

    @Override
    public boolean acceptsRedstone() {
        return true;
    }

    @Override
    public int getColor() {
        return 0x745380;
    }
}
