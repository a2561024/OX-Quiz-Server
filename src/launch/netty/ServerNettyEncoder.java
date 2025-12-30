package launch.netty;

import java.util.concurrent.locks.Lock;

import client.OxClient;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import tools.HexTool;

public class ServerNettyEncoder extends MessageToByteEncoder<byte[]> {

	@Override
	protected void encode(ChannelHandlerContext ctx, byte[] msg, ByteBuf buffer) throws Exception {
		final OxClient client = ctx.channel().attr(OxClient.CLIENTKEY).get();
		if (client == null) {
			return;
		}

		final Lock mutex = client.getLock();
		try {
			mutex.lock();

			buffer.writeInt(msg.length); // packetLength
			buffer.writeBytes(msg);
			ctx.flush();

			System.out.println("보낸 패킷 : " + HexTool.toString(msg));
		} finally {
			mutex.unlock();
		}
	}
}