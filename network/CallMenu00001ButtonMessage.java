package com.feyk.telephonemod.network;

import com.feyk.telephonemod.procedures.CallHangup000001Procedure;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.BlockPos;

import com.feyk.telephonemod.procedures.CallHangup001002Procedure;
import com.feyk.telephonemod.TelephonemodMod;

@EventBusSubscriber
public record CallMenu00001ButtonMessage(int buttonID, int x, int y, int z) implements CustomPacketPayload {

	public static final Type<CallMenu00001ButtonMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TelephonemodMod.MODID, "call_menu_00001_buttons"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CallMenu00001ButtonMessage> STREAM_CODEC = StreamCodec.of((RegistryFriendlyByteBuf buffer, CallMenu00001ButtonMessage message) -> {
		buffer.writeInt(message.buttonID);
		buffer.writeInt(message.x);
		buffer.writeInt(message.y);
		buffer.writeInt(message.z);
	}, (RegistryFriendlyByteBuf buffer) -> new CallMenu00001ButtonMessage(buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt()));
	@Override
	public Type<CallMenu00001ButtonMessage> type() {
		return TYPE;
	}

	public static void handleData(final CallMenu00001ButtonMessage message, final IPayloadContext context) {
		if (context.flow() == PacketFlow.SERVERBOUND) {
			context.enqueueWork(() -> handleButtonAction(context.player(), message.buttonID, message.x, message.y, message.z)).exceptionally(e -> {
				context.connection().disconnect(Component.literal(e.getMessage()));
				return null;
			});
		}
	}

	public static void handleButtonAction(Player entity, int buttonID, int x, int y, int z) {
		Level world = entity.level();
		// security measure to prevent arbitrary chunk generation
		if (!world.hasChunkAt(new BlockPos(x, y, z)))
			return;
		if (buttonID == 0) {

			CallHangup000001Procedure.execute(world, world, entity);
		}
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		TelephonemodMod.addNetworkMessage(CallMenu00001ButtonMessage.TYPE, CallMenu00001ButtonMessage.STREAM_CODEC, CallMenu00001ButtonMessage::handleData);
	}
}