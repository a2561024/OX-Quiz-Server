package launch.netty;

import client.OxClient;
import handler.ServerPacketHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import packet.LittleEndianAccessor;
import packet.opcode.RecvOpcode;

public class ServerNettyHandler extends SimpleChannelInboundHandler<LittleEndianAccessor> {

	@Override
	public void channelActive(ChannelHandlerContext ctx) throws Exception {
		final String address = ctx.channel().remoteAddress().toString().split(":")[0];
		System.out.println(address + "에서 연결을 시도했습니다.");
		final OxClient client = new OxClient(ctx.channel());
		ctx.flush();
		ctx.channel().attr(OxClient.CLIENTKEY).set(client);
	}

	@Override
	public void channelInactive(ChannelHandlerContext ctx) throws Exception {

		OxClient client = ctx.channel().attr(OxClient.CLIENTKEY).get();

		if (client != null) {
			System.out.println(client.getIp() + " disconnected.");
			client.disconnect();
		}
		ctx.channel().attr(OxClient.CLIENTKEY).set(null);
	}

	@Override
	protected void channelRead0(ChannelHandlerContext ctx, LittleEndianAccessor slea) {
		final OxClient client = (OxClient) ctx.channel().attr(OxClient.CLIENTKEY).get();
		final short header = slea.readShort();
		System.out.println(slea.toString());
		for (RecvOpcode r : RecvOpcode.values()) {
			if (r.getValue() == header) {
				try {
					System.out.println(r);
					ServerPacketHandler.handlePacket(r, slea, client);
					break;
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		}
	}

	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
		// cause.printStackTrace();
		ctx.close(); // 채널 닫기
	}
}
