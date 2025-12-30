package handler;

import client.OxClient;
import handler.login.LoginHandler;
import handler.ranking.RankingHandler;
import handler.room.RoomHandler;
import packet.LittleEndianAccessor;
import packet.opcode.RecvOpcode;

public class ServerPacketHandler {

	public static void handlePacket(RecvOpcode r, LittleEndianAccessor lea, OxClient client) {
		switch (r) {
			case LOGIN:
				LoginHandler.login(client, lea);
				break;
			case ID_CHECK:
				LoginHandler.idCheck(client, lea);
				break;
			case SIGNUP:
				LoginHandler.signup(client, lea);
				break;
			case PW_FIND:
				LoginHandler.findPassword(client, lea);
				break;
			case PW_CHANGE:
				LoginHandler.changePassword(client, lea);
				break;
			case CHAT:
				RoomHandler.chat(client, lea);
				break;
			case CREATE_ROOM:
				RoomHandler.createRoom(client, lea);
				break;
			case JOIN_ROOM:
				RoomHandler.joinRoom(client, lea);
				break;
			case EXIT_ROOM:
				RoomHandler.exitRoom(client, lea);
				break;
			case GAME_START:
				RoomHandler.gameStart(client, lea);
				break;
			case SELECT_ANSWER:
				RoomHandler.selectAnswer(client, lea);
				break;
			case REQUEST_RANKING:
				RankingHandler.showRanking(client, lea);
				break;
			case KICK:
				RoomHandler.kick(client, lea);
				break;
			case GIVE_SUPER_USER:
				RoomHandler.giveSuperUser(client, lea);
				break;
			default:
				break;
		}
	}
}
