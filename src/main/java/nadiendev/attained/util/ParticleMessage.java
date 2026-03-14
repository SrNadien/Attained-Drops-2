package nadiendev.attained.util;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import nadiendev.attained.AttainedDrops;

public record ParticleMessage(BlockPos pos, int color, int particleType) implements CustomPacketPayload {
	
	public static final CustomPacketPayload.Type<ParticleMessage> TYPE = 
		new CustomPacketPayload.Type<>(
			ResourceLocation.fromNamespaceAndPath(AttainedDrops.MODID, "particle_message")
		);
	
	public static final StreamCodec<FriendlyByteBuf, ParticleMessage> STREAM_CODEC = 
		new StreamCodec<FriendlyByteBuf, ParticleMessage>() {
			
			@Override
			public ParticleMessage decode(FriendlyByteBuf buf) {
				BlockPos pos = BlockPos.of(buf.readLong());
				int color = buf.readInt();
				int particleType = buf.readByte();
				return new ParticleMessage(pos, color, particleType);
			}
			
			@Override
			public void encode(FriendlyByteBuf buf, ParticleMessage msg) {
				buf.writeLong(msg.pos.asLong());
				buf.writeInt(msg.color);
				buf.writeByte(msg.particleType);
			}
		};
	
	public ParticleMessage(BlockPos pos, int color) {
		this(pos, color, 0);
	}
	
	@Override
	public CustomPacketPayload.Type<ParticleMessage> type() {
		return TYPE;
	}
	
	public static void handle(ParticleMessage msg, IPayloadContext ctx) {
		ctx.enqueueWork(() -> {
			ParticleHandler.handle(msg);
		});
	}
	
	public BlockPos getPos() {
		return pos;
	}
	
	public int getColor() {
		return color;
	}
	
	public int getParticleType() {
		return particleType;
	}
}