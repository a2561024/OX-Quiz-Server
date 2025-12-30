package handler.room;

import client.OxClient;
import packet.LittleEndianAccessor;
import packet.creator.PacketCreator;
import room.Room;

public class RoomHandler {

	public static void chat(OxClient client, LittleEndianAccessor lea) {
		String str = lea.readString();
		client.getRoom().broadcast(PacketCreator.chat(client.getNickname(), str));
	}

	public static void createRoom(OxClient client, LittleEndianAccessor lea) {
		String name = lea.readString();

		Room room = Room.addRoom(name);

		client.setRoom(room);

		client.sendPacket(PacketCreator.joinRoom(room));

		Room.getRoom(0).broadcast(PacketCreator.updateRoom(Room.getRooms()));
	}

	public static void joinRoom(OxClient client, LittleEndianAccessor lea) {
		int room_id = lea.readInt();

		Room room = Room.getRoom(room_id);

		client.setRoom(room);

		room.broadcast(PacketCreator.joinNotice(client.getNickname()));
		client.sendPacket(PacketCreator.joinRoom(room));

		Room.getRoom(0).broadcast(PacketCreator.updateRoom(Room.getRooms()));
	}

	public static void exitRoom(OxClient client, LittleEndianAccessor lea) {

		client.setRoom(Room.getRoom(0)); // 대기실로

		client.sendPacket(PacketCreator.exitRoom());

		Room.getRoom(0).broadcast(PacketCreator.updateRoom(Room.getRooms()));
	}

	public static void gameStart(OxClient client, LittleEndianAccessor lea) {
		if (client == client.getRoom().getSuperUser() && !client.getRoom().isStart()) {
			if (client.getRoom().getUsers().size() >= 2) { // 방에 2명 이상일 경우만 시작 가능
				client.getRoom().start();
				client.getRoom().broadcast(PacketCreator.gameStart());

				Room.getRoom(0).broadcast(PacketCreator.updateRoom(Room.getRooms()));
			} else {
				client.sendPacket(PacketCreator.showNotice(1));
			}
		}
	}

	public static void selectAnswer(OxClient client, LittleEndianAccessor lea) {
		boolean answer = lea.readBoolean();
		client.setAnswer(answer ? 1 : 0);
	}

	public static void kick(OxClient client, LittleEndianAccessor lea) {
		String nickname = lea.readString();
		if (client == client.getRoom().getSuperUser()) {
			if (!client.getNickname().equals(nickname)) {
				client.getRoom().kick(nickname);
				Room.getRoom(0).broadcast(PacketCreator.updateRoom(Room.getRooms()));
			} else {
				client.sendPacket(PacketCreator.showNotice(3));
			}
		} else {
			client.sendPacket(PacketCreator.showNotice(2));
		}
	}

	public static void giveSuperUser(OxClient client, LittleEndianAccessor lea) {
		String nickname = lea.readString();
		if (client == client.getRoom().getSuperUser()) {
			if (!client.getNickname().equals(nickname)) {
				client.getRoom().giveSuperUser(nickname);
			} else {
				client.sendPacket(PacketCreator.showNotice(3));
			}
		} else {
			client.sendPacket(PacketCreator.showNotice(2));
		}
	}
}
