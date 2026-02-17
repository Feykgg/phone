package com.feyk.telephonemod.network;

import com.feyk.telephonemod.procedures.CallHangup000002Procedure;
import com.feyk.telephonemod.procedures.CallHangup001002Procedure;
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

import com.feyk.telephonemod.procedures.Hangup001002Procedure;
import com.feyk.telephonemod.TelephonemodMod;

@EventBusSubscriber
public record CallMenu000002ButtonMessage(int buttonID, int x, int y, int z) implements CustomPacketPayload {

	public static final Type<CallMenu000002ButtonMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TelephonemodMod.MODID, "call_menu_000002_buttons"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CallMenu000002ButtonMessage> STREAM_CODEC = StreamCodec.of((RegistryFriendlyByteBuf buffer, CallMenu000002ButtonMessage message) -> {
		buffer.writeInt(message.buttonID);
		buffer.writeInt(message.x);
		buffer.writeInt(message.y);
		buffer.writeInt(message.z);
	}, (RegistryFriendlyByteBuf buffer) -> new CallMenu000002ButtonMessage(buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt()));
	@Override
	public Type<CallMenu000002ButtonMessage> type() {
		return TYPE;
	}

	public static void handleData(final CallMenu000002ButtonMessage message, final IPayloadContext context) {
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

			CallHangup000002Procedure.execute(world, world, entity);
		}
	}

	@SubscribeEvent
	public static void registerMessage(FMLCommonSetupEvent event) {
		TelephonemodMod.addNetworkMessage(CallMenu000002ButtonMessage.TYPE, CallMenu000002ButtonMessage.STREAM_CODEC, CallMenu000002ButtonMessage::handleData);
	}
}