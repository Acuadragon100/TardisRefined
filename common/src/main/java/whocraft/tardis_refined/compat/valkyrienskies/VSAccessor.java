package whocraft.tardis_refined.compat.valkyrienskies;

import com.google.common.collect.Iterables;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.primitives.AABBd;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VS2ChunkAllocator;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;
import whocraft.tardis_refined.compat.SublevelAccessor;

import java.util.Optional;
import java.util.stream.Stream;

public class VSAccessor implements SublevelAccessor {

    private static final VSAccessor INSTANCE = new VSAccessor();

    public static class VSShip implements Sublevel {

        private final Ship ship;

        public VSShip(Ship ship) {
            this.ship = ship;
        }

        @Override
        public AABB toSublevelAABB(AABB aabb) {
            AABBd worldAABB = VectorConversionsMCKt.toJOML(aabb);
            return VectorConversionsMCKt.toMinecraft(worldAABB.transform(ship.getWorldToShip()));
        }

        @Override
        public Direction toSublevelDirection(Direction direction) {
            return SublevelAccessor.vectorToDirection(ship.getWorldToShip().transformDirection(SublevelAccessor.directionToVector(direction)));
        }

        @Override
        public BlockPos toMainLevelPos(BlockPos blockPos) {
	        Vector3d pos = SublevelAccessor.blockPosToVector(blockPos);
	        Vector3d worldPos = ship.getShipToWorld().transformPosition(pos);
	        return SublevelAccessor.vectorToBlockPos(worldPos);
        }

        @Override
        public Vec3 toMainLevelPos(Vec3 vector) {
	        Vector3d pos = VectorConversionsMCKt.toJOML(vector);
	        Vector3d worldPos = ship.getShipToWorld().transformPosition(pos);
	        return VectorConversionsMCKt.toMinecraft(worldPos);
        }

        @Override
        public Vector3d toMainLevelAccurateDirection(Direction direction) {
            return ship.getShipToWorld().transformDirection(SublevelAccessor.directionToVector(direction));
        }

        @Override
        public Stream<BlockPos> toSublevelPositions(AABB worldAABB) {
            var shypAABB = toSublevelAABB(worldAABB);
            return BlockPos.betweenClosedStream(shypAABB);
        }

        @Override
        public AABB toMainLevelAABB(AABB aabb) {
            Vector3d min = new Vector3d();
            Vector3d max = new Vector3d();
            ship.getShipToWorld().transformAab(
                    aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ,
                    min, max
            );
            return new AABB(min.x, min.y, min.z, max.x, max.y, max.z);
        }

        @Override
        public Quaternionf toMainLevelRotation(Quaternionf rotation) {
            return new Quaternionf().setFromNormalized(ship.getShipToWorld()).mul(rotation);
        }

        @Override
        public Vec3 toMainLevelRotation(Vec3 direction) {
            return SublevelAccessor.vectorToVector(ship.getShipToWorld().transformDirection(SublevelAccessor.vectorToVector(direction)));
        }

        @Override
        public boolean isHorizontalEnough() {
            var angles = ship.getTransform().getShipToWorldRotation().getEulerAnglesZYX(new Vector3d());
            return Math.abs(angles.x) < Math.PI / 2 || Math.abs(angles.z) < Math.PI / 2;
        }

        @Override
        public Optional<Component> description() {
            return Optional.of(
                    Component.literal(
                            "[Valkyrien Skies] " + Optional.ofNullable(ship.getSlug()).orElse(
                                    ship.getId() + ""
                            )
                    )
            );
        }

    }

    public static VSAccessor getInstance() {
        return INSTANCE;
    }

    @Override
    public boolean isChunkInSublevelSpace(Level level, ChunkPos pos) {
        return VS2ChunkAllocator.INSTANCE.isChunkInShipyardCompanion(pos.x, pos.z);
    }

    @Override
    public boolean isBlockInSublevelSpace(Level level, BlockPos pos) {
        return VSGameUtilsKt.isBlockInShipyard(level, pos);
    }

    @Override
    public boolean isBlockInSublevelSpace(Level level, Position pos) {
	    return VSGameUtilsKt.isBlockInShipyard(level, pos.x(), pos.y(), pos.z());
    }

    @Override
    public Iterable<Sublevel> getSublevelsIntersecting(Level level, AABB aabb) {
        return Iterables.transform(VSGameUtilsKt.getShipsIntersecting(level, aabb), VSShip::new);
    }

    @Override
    public boolean collidesWithSublevel(Level level, BlockPos pos) {
        return collidesWithSublevel(level, AABB.of(new BoundingBox(pos)));
    }

    @Override
    public boolean collidesWithSublevel(Level level, AABB boundingBox) {
        // not an exact collision, because we use an axis-aligned bounding box, but good enough
        AABBd bb = VectorConversionsMCKt.toJOML(boundingBox);
        Ship currentShip = VSGameUtilsKt.getShipManagingPos(level, boundingBox.getCenter());
        if (currentShip != null) {
            bb.transform(currentShip.getShipToWorld());
        }

        for(Ship ship : VSGameUtilsKt.getShipsIntersecting(level, bb)) {
            if (ship == currentShip)
                continue;

            AABBd transformedBB = bb.transform(ship.getWorldToShip(), new AABBd());
            Stream<BlockPos> blocks = BlockPos.betweenClosedStream(VectorConversionsMCKt.toMinecraft(transformedBB));
            boolean bbEmpty = blocks.allMatch(blockPos -> {
                BlockState state = level.getBlockState(blockPos);
                return state.getCollisionShape(level, blockPos).isEmpty() && state.getFluidState().isEmpty();
            });
            if (!bbEmpty)
                return true;
        }
        return false;
    }

    @Override
    public Optional<Sublevel> getContainingSublevelIfLoaded(Level level, Position position) {
        return Optional.ofNullable(VSGameUtilsKt.getShipManagingPos(level, position)).map(
                VSShip::new
        );
    }

    @Override
    public Optional<LoadablePositionReference> getPositionReference(Level level, BlockPos pos) {
        if (VSGameUtilsKt.getShipManagingPos(level, pos) != null) {
            return Optional.of(new VSPos(level.dimension(), pos));
        }
        return Optional.empty();
    }

    // This does result in duplicate data being stored, but this is the easiest way to print the sublevel data in a way consistent with 1.21.1.
    public record VSPos(ResourceKey<Level> dimension, BlockPos pos) implements LoadablePositionReference {

        public static final MapCodec<VSPos> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                        Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(VSPos::dimension),
                        BlockPos.CODEC.fieldOf("position").forGetter(VSPos::pos)
                ).apply(instance, VSPos::new)
        );

        @Override
        public Optional<PositionReference> tryLoad(MinecraftServer server) {
            return Optional.ofNullable(
                    VSGameUtilsKt.getShipManagingPos(server.getLevel(dimension), pos)
            ).map(VSShip::new).map(
                    ship -> new PositionReference() {
                        @Override
                        public Sublevel sublevel() {
                            return ship;
                        }

                        @Override
                        public Vec3 pos() {
                            return Vec3.atBottomCenterOf(pos);
                        }
                    }
            );
        }

        @Override
        public MapCodec<? extends LoadablePositionReference> codec() {
            return CODEC;
        }
    }
}
