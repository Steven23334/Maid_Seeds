package com.github.steven23334.maid_seeds.network;

import com.github.steven23334.maid_seeds.MaidSeedsMod;
import com.github.steven23334.maid_seeds.item.MaidModelSelectionData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * 客户端请求打开女仆模型选择器。服务端收到后会读取该玩家已保存的模型选择，
 * 并通过 {@link OpenMaidModelSelectorS2CPacket} 把数据发回客户端并打开界面。
 */
public record RequestMaidModelSelectorC2SPacket() implements CustomPacketPayload {

    public static final Type<RequestMaidModelSelectorC2SPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MaidSeedsMod.MOD_ID, "request_maid_model_selector"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestMaidModelSelectorC2SPacket> STREAM_CODEC =
            StreamCodec.unit(new RequestMaidModelSelectorC2SPacket());

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(RequestMaidModelSelectorC2SPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            MaidModelSelectionData data = MaidModelSelectionData.get(player);
            PacketDistributor.sendToPlayer(player,
                    new OpenMaidModelSelectorS2CPacket(data.getSelectedModels(player)));
        });
    }
}
