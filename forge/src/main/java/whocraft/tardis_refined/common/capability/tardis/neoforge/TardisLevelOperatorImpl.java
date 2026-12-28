package whocraft.tardis_refined.common.capability.tardis.neoforge;

import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import whocraft.tardis_refined.TRConfig;
import whocraft.tardis_refined.TREarlyConfig;
import whocraft.tardis_refined.TardisRefined;
import whocraft.tardis_refined.common.capability.tardis.TardisLevelOperator;
import whocraft.tardis_refined.common.util.neoforge.DataFixerHelperImpl;
import whocraft.tardis_refined.registry.TRDimensionTypes;

import java.io.IOException;
import java.util.Optional;
import java.util.function.BiFunction;

@EventBusSubscriber(modid = TardisRefined.MODID)
public class TardisLevelOperatorImpl extends SavedData {

    public static final String DATA_NAME = TardisRefined.MODID + "_tardis_data";
    private final TardisLevelOperator operator;

    public TardisLevelOperatorImpl(ServerLevel level) {
        this.operator = new TardisLevelOperator(level);
    }

    public static TardisLevelOperatorImpl create(ServerLevel serverLevel) {
        return new TardisLevelOperatorImpl(serverLevel);
    }

    private static TardisLevelOperatorImpl createOrLoadLegacy(ServerLevel serverLevel) {
        if (TREarlyConfig.get().use_data_fixer) {
            try {
                final String capabilities = "capabilities";
                var root = serverLevel.getDataStorage().readTagFromDisk(
                        capabilities, null, SharedConstants.getCurrentVersion().getDataVersion().getVersion()
                );
                if (root.contains("data", CompoundTag.TAG_COMPOUND)) {
                    final String dataKey = "tardis_refined:tardis_data";
                    var data = root.getCompound("data");
                    if (data.contains(dataKey, CompoundTag.TAG_COMPOUND)) {
                        var tardisData = data.getCompound(dataKey);
                        var converted = new CompoundTag();
                        converted.put("data", tardisData.copy());
                        data.remove(dataKey);
                        converted = DataFixerHelperImpl.TARDIS_DATA_TYPE.update(
                                serverLevel.getServer().getFixerUpper(),
                                converted, NbtUtils.getDataVersion(root, 1343),
                                SharedConstants.getCurrentVersion().getDataVersion().getVersion()
                        );
                        return create(serverLevel).load(converted.getCompound("data"));
                    }
                }
            } catch (IOException ignored) {}
        }
        return create(serverLevel);
    }

    public static SavedData getSaveData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new Factory<>(() -> TardisLevelOperatorImpl.createOrLoadLegacy(level), new BiFunction<CompoundTag, HolderLookup.Provider, SavedData>() {
            @Override
            public SavedData apply(CompoundTag compoundTag, HolderLookup.Provider provider) {
                return TardisLevelOperatorImpl.create(level).load(compoundTag);
            }
        }, TREarlyConfig.get().use_data_fixer ? DataFixerHelperImpl.TARDIS_DATA_TYPE : null), DATA_NAME);
    }


    public static Optional<TardisLevelOperator> get(ServerLevel level) {
        if(level != null && TRDimensionTypes.isTARDISDimension(level) && getSaveData(level) instanceof TardisLevelOperatorImpl tardisLevelOperator){
            return Optional.of(tardisLevelOperator.operator);
        }
        return Optional.empty();
    }

    @Override
    public boolean isDirty() {
        return true;
    }

    public TardisLevelOperator getOperator() {
        return operator;
    }

    public TardisLevelOperatorImpl load(CompoundTag compoundTag) {
        operator.deserializeNBT(compoundTag);
        return this;
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Pre event) {
        if (event.getLevel() instanceof ServerLevel level) {
            if (TRDimensionTypes.isTARDISDimension(level)) {
                TardisLevelOperatorImpl data = (TardisLevelOperatorImpl) getSaveData(level);
                data.getOperator().tick(level);
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag arg, HolderLookup.Provider arg2) {
        return operator.serializeNBT();
    }
}
