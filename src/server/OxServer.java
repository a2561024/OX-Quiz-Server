package server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import launch.netty.ServerNettyDecoder;
import launch.netty.ServerNettyEncoder;
import launch.netty.ServerNettyHandler;

public class OxServer {
	public static final int PORT = 8123;
	private static OxServer instance = new OxServer();
	private ServerBootstrap bootstrap;

	public static OxServer getInstance() {
		return instance;
	}

	public void run() {
		EventLoopGroup bossGroup = new NioEventLoopGroup();
		EventLoopGroup workerGroup = new NioEventLoopGroup();

		try {
			bootstrap = new ServerBootstrap();
			bootstrap.group(bossGroup, workerGroup).channel(NioServerSocketChannel.class)
					.childHandler(new ChannelInitializer<SocketChannel>() {
						@Override
						public void initChannel(SocketChannel ch) throws Exception {
							ch.pipeline().addLast("decoder", new ServerNettyDecoder());
							ch.pipeline().addLast("encoder", new ServerNettyEncoder());
							ch.pipeline().addLast("handler", new ServerNettyHandler());
						}
					}).option(ChannelOption.SO_BACKLOG, 128).childOption(ChannelOption.SO_KEEPALIVE, true);
			bootstrap.bind(PORT).sync(); // (7)
			System.out.println(PORT + " 포트를 성공적으로 개방했습니다.");
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}
