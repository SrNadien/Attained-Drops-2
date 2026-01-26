package nadiendev.attained.util;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import nadiendev.attained.AttainedDrops;

public record ParticleMessage(BlockPos pos, int color, int particleType) implements CustomPacketPayload {

	public static final CustomPacketPayload.Type<ParticleMessage> TYPE = 
		new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "particles"));

	public static final StreamCodec<FriendlyByteBuf, ParticleMessage> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC, ParticleMessage::pos,
		ByteBufCodecs.INT, ParticleMessage::color,
		ByteBufCodecs.INT, ParticleMessage::particleType,
		ParticleMessage::new
	);

	public ParticleMessage(BlockPos pos, int color) {
		this(pos, color, 0);
	}

	public static void handle(ParticleMessage msg, IPayloadContext ctx) {
		ctx.enqueueWork(() -> {
			ParticleHandler.handle(msg);
		});
	}

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}