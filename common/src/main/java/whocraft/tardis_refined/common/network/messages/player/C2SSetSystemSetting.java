package whocraft.tardis_refined.common.network.messages.player;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.NotNull;
import whocraft.tardis_refined.TardisRefined;
import whocraft.tardis_refined.common.capability.tardis.TardisLevelOperator;
import whocraft.tardis_refined.common.network.*;
import whocraft.tardis_refined.common.tardis.manager.SettingsHandler;
import whocraft.tardis_refined.registry.TRDimensionTypes;

public class C2SSetSystemSetting<T> implements CustomPacketPayload, NetworkManager.Handler<C2SSetSystemSetting<?>> {

    public static final CustomPacketPayload.Type<C2SSetSystemSetting<?>> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(TardisRefined.MODID, "set_system_setting")
    );

    public static final StreamCodec<FriendlyByteBuf, C2SSetSystemSetting<?>> STREAM_CODEC = StreamCodec.of(
            (buf, ref) -> ref.toBytes(buf),
		    C2SSetSystemSetting::new
    );

    private final SettingsHandler.SettingKey<T> key;
    private final T value;

    public C2SSetSystemSetting(SettingsHandler.SettingKey<T> key, T value) {
        this.key = key;
        this.value = value;
    }

    public C2SSetSystemSetting(FriendlyByteBuf byteBuf) {
        //noinspection unchecked
        this.key = (SettingsHandler.SettingKey<T>) SettingsHandler.SETTINGS_REGISTRY.byId(byteBuf.readVarInt());
        if (this.key != null) {
            this.value = this.key.readFromPacket(byteBuf);
        } else {
            this.value = null;
        }
    }

    private void toBytes(FriendlyByteBuf buf) {
        buf.writeVarInt(SettingsHandler.SETTINGS_REGISTRY.getId(key));
        key.writeToPacket(buf, value);
    }

    @Override
    public void receive(C2SSetSystemSetting<?> setting, NetworkManager.Context context) {
        if (!TRDimensionTypes.isTARDISDimension(context.getPlayer().level())) return;
        if (value == null) return;
        TardisLevelOperator.get((ServerLevel) context.getPlayer().level()).ifPresent(tardis -> {
            tardis.getSettingsManager().setSetting(key, value);
            tardis.tardisClientData().sync();
        });
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
