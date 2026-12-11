package mekanism.common.entity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Makes robits that are following their owner go with them when the owner teleports (waystones, tpa, /tp, other dimensions...), like tamed animals do.
 * <p>
 * Instead of hooking into every teleport mod, a teleport is detected by the owner changing dimension or moving much further than anyone can move in a tick.
 */
public class RobitFollowHandler {

    /**
     * Distance a player has to move in a single tick to be considered to have teleported.
     */
    private static final double TELEPORT_DISTANCE_SQ = 16 * 16;
    /**
     * Distance around the position where the owner was that robits are looked for.
     */
    private static final double SEARCH_RADIUS = 16;

    private final Map<UUID, Snapshot> lastKnown = new HashMap<>();


    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Snapshot now = new Snapshot(player.level().dimension(), player.position());
        Snapshot before = lastKnown.put(player.getUUID(), now);
        if (before == null) {
            return;
        }
        boolean changedDimension = before.dimension != now.dimension;
        if (changedDimension || before.position.distanceToSqr(now.position) > TELEPORT_DISTANCE_SQ) {
            ServerLevel oldLevel = player.level().getServer().getLevel(before.dimension);
            if (oldLevel != null) {
                bringRobits(player, oldLevel, before.position);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
        lastKnown.remove(event.getEntity().getUUID());
    }

    private static void bringRobits(ServerPlayer player, ServerLevel oldLevel, Vec3 oldPosition) {
        List<EntityRobit> robits = oldLevel.getEntitiesOfClass(EntityRobit.class, AABB.ofSize(oldPosition, SEARCH_RADIUS * 2, SEARCH_RADIUS * 2, SEARCH_RADIUS * 2),
              robit -> robit.isAlive() && robit.getFollowing() && player.getUUID().equals(robit.getOwnerUUID()));
        if (robits.isEmpty()) {
            return;
        }
        ServerLevel level = player.level();
        BlockPos base = player.blockPosition();
        for (int i = 0; i < robits.size(); i++) {
            //Spread them around the player so that they do not end up inside each other
            double angle = 2 * Math.PI * i / robits.size();
            Vec3 target = new Vec3(base.getX() + 0.5 + Math.cos(angle) * 1.5, player.getY(), base.getZ() + 0.5 + Math.sin(angle) * 1.5);
            EntityRobit robit = robits.get(i);
            robit.teleport(new TeleportTransition(level, target, Vec3.ZERO, player.getYRot(), 0, TeleportTransition.DO_NOTHING));
        }
    }

    private record Snapshot(ResourceKey<Level> dimension, Vec3 position) {
    }
}
