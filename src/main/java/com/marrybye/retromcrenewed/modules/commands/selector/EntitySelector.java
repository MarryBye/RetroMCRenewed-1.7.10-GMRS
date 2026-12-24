package com.marrybye.retromcrenewed.modules.commands.selector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.arguments.Bounds;
import com.marrybye.retromcrenewed.modules.commands.arguments.EntityArgument;

/** Finds the entities of a selector, a name or a UUID. */
public final class EntitySelector {

    interface Order {

        void sort(Vec3 at, List<? extends Entity> entities);
    }

    static final Order ARBITRARY = (at, entities) -> {};
    static final Order NEAREST = (at, entities) -> entities.sort(Comparator.comparingDouble(e -> distance(e, at)));
    static final Order FURTHEST = (at, entities) -> entities.sort(Comparator.comparingDouble(e -> -distance(e, at)));
    static final Order RANDOM = (at, entities) -> Collections.shuffle(entities);

    int maxResults;
    boolean includesEntities;
    boolean worldLimited;
    boolean currentEntity;
    boolean usesSelector;
    List<Predicate<Entity>> predicates;
    Bounds distance;
    Double x;
    Double y;
    Double z;
    AxisAlignedBB box;
    Order order = ARBITRARY;
    String playerName;
    UUID entityUuid;

    EntitySelector() {}

    private static double distance(Entity entity, Vec3 at) {
        double x = entity.posX - at.xCoord;
        double y = entity.posY - entity.yOffset - at.yCoord;
        double z = entity.posZ - at.zCoord;
        return x * x + y * y + z * z;
    }

    public int getMaxResults() {
        return this.maxResults;
    }

    public boolean includesEntities() {
        return this.includesEntities;
    }

    public boolean isSelfSelector() {
        return this.currentEntity;
    }

    private void checkPermissions(CommandSource source) throws CommandSyntaxException {
        if (this.usesSelector && !source.allowsSelectors()) throw EntityArgument.ERROR_SELECTORS_NOT_ALLOWED.create();
    }

    public Entity findSingleEntity(CommandSource source) throws CommandSyntaxException {
        List<? extends Entity> found = findEntities(source);
        if (found.isEmpty()) throw EntityArgument.NO_ENTITIES_FOUND.create();
        if (found.size() > 1) throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.create();
        return found.get(0);
    }

    public EntityPlayerMP findSinglePlayer(CommandSource source) throws CommandSyntaxException {
        List<EntityPlayerMP> found = findPlayers(source);
        if (found.size() != 1) throw EntityArgument.NO_PLAYERS_FOUND.create();
        return found.get(0);
    }

    public List<? extends Entity> findEntities(CommandSource source) throws CommandSyntaxException {
        if (!this.includesEntities) return findPlayers(source);
        checkPermissions(source);
        if (this.playerName != null) return single(CommandSource.getPlayer(this.playerName));
        if (this.entityUuid != null) return single(byUuid(this.entityUuid));
        Vec3 at = position(source);
        Predicate<Entity> predicate = predicate(at);
        if (this.currentEntity) {
            Entity self = source.getEntity();
            return self != null && predicate.test(self) ? single(self) : Collections.emptyList();
        }
        List<Entity> result = new ArrayList<>();
        WorldServer[] worlds = this.worldLimited ? new WorldServer[] { source.getWorld() }
            : source.getServer().worldServers;
        for (WorldServer world : worlds) {
            if (!collect(world, predicate, result)) break;
        }
        return sortAndLimit(at, result);
    }

    /** Returns false when there are enough. */
    private boolean collect(WorldServer world, Predicate<Entity> predicate, List<Entity> result) {
        int limit = this.order == ARBITRARY ? this.maxResults : Integer.MAX_VALUE;
        for (Object entity : world.loadedEntityList) {
            if (predicate.test((Entity) entity)) {
                result.add((Entity) entity);
                if (result.size() >= limit) return false;
            }
        }
        return true;
    }

    public List<EntityPlayerMP> findPlayers(CommandSource source) throws CommandSyntaxException {
        checkPermissions(source);
        if (this.playerName != null) return single(CommandSource.getPlayer(this.playerName));
        if (this.entityUuid != null)
            return single(byUuid(this.entityUuid) instanceof EntityPlayerMP player ? player : null);
        Vec3 at = position(source);
        Predicate<Entity> predicate = predicate(at);
        if (this.currentEntity)
            return source.getEntity() instanceof EntityPlayerMP player && predicate.test(player) ? single(player)
                : Collections.emptyList();
        List<EntityPlayerMP> result = new ArrayList<>();
        for (EntityPlayerMP player : CommandSource.getPlayers()) {
            if ((!this.worldLimited || player.worldObj == source.getWorld()) && predicate.test(player))
                result.add(player);
        }
        return sortAndLimit(at, result);
    }

    private static <T> List<T> single(T value) {
        return value == null ? Collections.emptyList() : Collections.singletonList(value);
    }

    public static Entity byUuid(UUID id) {
        for (WorldServer world : MinecraftServer.getServer().worldServers) {
            for (Object entity : world.loadedEntityList) {
                if (id.equals(((Entity) entity).getUniqueID())) return (Entity) entity;
            }
        }
        return null;
    }

    private Vec3 position(CommandSource source) {
        Vec3 at = source.getPosition();
        return Vec3.createVectorHelper(
            this.x == null ? at.xCoord : this.x,
            this.y == null ? at.yCoord : this.y,
            this.z == null ? at.zCoord : this.z);
    }

    private Predicate<Entity> predicate(Vec3 at) {
        AxisAlignedBB area = this.box == null ? null : this.box.getOffsetBoundingBox(at.xCoord, at.yCoord, at.zCoord);
        return entity -> {
            if (area != null && !area.intersectsWith(entity.boundingBox)) return false;
            if (this.distance != null && !this.distance.matchesSquare(distance(entity, at))) return false;
            for (Predicate<Entity> predicate : this.predicates) if (!predicate.test(entity)) return false;
            return true;
        };
    }

    private <T extends Entity> List<T> sortAndLimit(Vec3 at, List<T> result) {
        if (result.size() > 1) this.order.sort(at, result);
        return result.size() > this.maxResults ? result.subList(0, this.maxResults) : result;
    }
}
