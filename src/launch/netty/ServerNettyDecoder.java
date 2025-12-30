package launch.netty;

import java.util.List;
import java.util.concurrent.locks.Lock;

import client.OxClient;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import packet.ByteStream;
import packet.LittleEndianAccessor;
import tools.HexTool;

public class ServerNettyDecoder extends ByteToMessageDecoder {

	@Override
	protected void decode(ChannelHandlerContext ctx, ByteBuf buffer, List<Object> list) throws Exception {
		final OxClient client = ctx.channel().attr(OxClient.CLIENTKEY).get();
		if (client == null) {
			return;
		}
		if (buffer.readableBytes() < 4) {
			return;
		}
		final Lock mutex = client.getLock();
		try {
			mutex.lock();

			final int packetLength = buffer.readInt();

			if (buffer.readableBytes() < packetLength) {
				buffer.resetReaderIndex();
				return;
			}

			buffer.markReaderIndex();

			byte[] decoded = new byte[packetLength];
			buffer.readBytes(decoded);
			buffer.markReaderIndex();
			System.out.println("받은 패킷 : " + HexTool.toString(decoded));

			list.add(new LittleEndianAccessor(new ByteStream(decoded)));
		} finally {
			mutex.unlock();
		}
	}
}