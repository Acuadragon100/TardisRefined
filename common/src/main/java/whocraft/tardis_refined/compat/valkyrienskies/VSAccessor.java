package whocraft.tardis_refined.compat.valkyrienskies;

import com.google.common.collect.Iterables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.primitives.AABBd;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VS2ChunkAllocator;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;
import whocraft.tardis_refined.compat.SublevelAccessor;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class VSAccessor implements SublevelAccessor {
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
            return SublevelAccessor.directionToVector(direction);
        }

        @Override
        public Stream<BlockPos> toSublevelPositions(AABB worldAABB) {
            var shypAABB = toSublevelAABB(worldAABB);
            return BlockPos.betweenClosedStream(shypAABB);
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
    public AABB toMainLevelAABB(Level level, BlockPos pos, AABB aabb) {
        Ship ship = VSGameUtilsKt.getShipManagingPos(level, pos);
        if (ship != null) {
            Vector3d min = new Vector3d();
            Vector3d max = new Vector3d();
            ship.getShipToWorld().transformAab(
                    aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ,
                    min, max
            );
            return new AABB(min.x, min.y, min.z, max.x, max.y, max.z);
        } else {
            return aabb;
        }
    }

    @Override
    public Quaternionf toMainLevelRotation(Level level, BlockPos position, Quaternionf rotation) {
        Ship ship = VSGameUtilsKt.getShipManagingPos(level, position);
        if (ship != null) {
            return new Quaternionf().setFromNormalized(ship.getShipToWorld()).mul(rotation);
        } else {
            return rotation;
        }
    }

    @Override
    public Vector3d toMainLevelRotation(Level level, BlockPos position, Direction direction) {
        Ship ship = VSGameUtilsKt.getShipManagingPos(level, position);
        if (ship != null) {
            return ship.getShipToWorld().transformDirection(SublevelAccessor.directionToVector(direction));
        } else {
            return SublevelAccessor.directionToVector(direction);
        }
    }

    @Override
    public Vec3 toMainLevelRotation(Level level, BlockPos position, Vec3 direction) {
        Ship ship = VSGameUtilsKt.getShipManagingPos(level, position);
        if (ship != null) {
            return SublevelAccessor.vectorToVector(ship.getShipToWorld().transformDirection(SublevelAccessor.vectorToVector(direction)));
        } else {
            return direction;
        }
    }

    @Override
    public BlockPos toMainLevelPosition(Level level, BlockPos blockPos) {
        Vector3d pos = SublevelAccessor.blockPosToVector(blockPos);
        Vector3d worldPos = VSGameUtilsKt.getWorldCoordinates(level, blockPos, pos);
        return SublevelAccessor.vectorToBlockPos(worldPos);
    }

    @Override
    public Vec3 toMainLevelPosition(Level level, BlockPos blockPos, Vec3 vector) {
        Vector3d pos = VectorConversionsMCKt.toJOML(vector);
        Vector3d worldPos = VSGameUtilsKt.getWorldCoordinates(level, blockPos, pos);
        return VectorConversionsMCKt.toMinecraft(worldPos);
    }

    @Override
    public Vec2 toMainLevelRotation(Level level, BlockPos blockPos, Vec2 rotation) {
        var ship = VSGameUtilsKt.getShipManagingPos(level, blockPos);
        if (ship != null) {
            return SublevelAccessor.vectorToRotation(ship.getShipToWorld().transformDirection(SublevelAccessor.rotationToVector(rotation)));
        }
        return rotation;
    }
}
