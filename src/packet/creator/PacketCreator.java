package packet.creator;

import java.util.Collection;
import java.util.List;

import client.OxClient;
import handler.ranking.Ranking;
import packet.PacketWriter;
import packet.opcode.SendOpcode;
import quiz.Quiz;
import room.Room;

public class PacketCreator {

	public static byte[] login(OxClient client) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.LOGIN.getValue());
		p.writeInt(1);
		p.writeInt(client.getId());
		p.writeString(client.getNickname());
		return p.getPacket();
	}

	public static byte[] login(int type) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.LOGIN.getValue());
		/*
		 * 1 : 로그인 성공
		 * 2 : 로그인 실패
		 * 3 : 회원가입 성공
		 * 4 : 사용할 수 있는 아이디입니다.
		 * 5 : 이미 사용중인 아이디입니다.
		 * 6 : 이미 사용중인 닉네임입니다.
		 * 7 : 일치하는 아이디를 찾을 수 없습니다.
		 * 8 : 비밀번호 변경 폼 띄움
		 * 9 : 비밀번호를 성공적으로 변경했습니다.
		 * 10 : 알 수 없는 오류가 발생했습니다.
		 */
		p.writeInt(type);
		return p.getPacket();
	}

	public static byte[] signup(String id, String pw, String nickname) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.SIGNUP.getValue());
		p.writeString(id);
		p.writeString(pw);
		p.writeString(nickname);
		return p.getPacket();
	}

	public static byte[] chat(String nickname, String str) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.CHAT.getValue());
		p.writeString(nickname);
		p.writeString(str);
		return p.getPacket();
	}

	public static byte[] updateRoom(Collection<Room> rooms) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.UPDATE_ROOM.getValue());
		p.writeInt(rooms.size());
		for (Room room : rooms) {
			p.writeInt(room.getId());
			p.writeString(room.getName());
			p.writeInt(room.getMaxCount());
			p.writeInt(room.getUsers().size());
		}
		return p.getPacket();
	}

	public static byte[] joinRoom(Room room) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.JOIN_ROOM.getValue());
		p.writeInt(room.getId());
		p.writeString(room.getName());
		p.writeInt(room.getSuperUser().getId());
		p.writeInt(room.getQuizCount());
		p.writeInt(room.getUsers().size());
		for (OxClient c : room.getUsers()) {
			p.writeInt(c.getId());
			p.writeString(c.getNickname());
		}
		return p.getPacket();
	}

	public static byte[] joinNotice(String nickname) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.JOIN_NOTICE.getValue());
		p.writeString(nickname);
		return p.getPacket();
	}

	public static byte[] exitRoom() {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.EXIT_ROOM.getValue());
		return p.getPacket();
	}

	public static byte[] exitNotice(String nickname) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.EXIT_NOTICE.getValue());
		p.writeString(nickname);
		return p.getPacket();
	}

	public static byte[] changeSuperUser(OxClient client) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.CHANGE_SUPER_USER.getValue());
		p.writeInt(client.getId());
		return p.getPacket();
	}

	public static byte[] gameStart() {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.GAME_START.getValue());
		return p.getPacket();
	}

	public static byte[] timer(int time) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.TIMER.getValue());
		p.writeInt(time);
		return p.getPacket();
	}

	public static byte[] showQuiz(Quiz quiz, int quizNumber) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.SHOW_QUIZ.getValue());
		p.writeInt(quizNumber);
		p.writeInt(quiz.getId());
		p.writeInt(quiz.getCategory());
		p.writeString(quiz.getDesc());
		return p.getPacket();
	}

	public static byte[] shoWComment(Quiz quiz) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.SHOW_COMMENT.getValue());
		p.writeInt(quiz.getId());
		p.writeInt(quiz.getCategory());
		p.writeString(quiz.getDesc());
		if (quiz.getComment() != null) {
			p.writeString(quiz.getComment());
		} else {
			p.writeString("");
		}
		p.writeBoolean(quiz.isAnswer());
		return p.getPacket();
	}

	public static byte[] endTimer() {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.END_TIMER.getValue());
		return p.getPacket();
	}

	public static byte[] showRanking(List<Ranking> ranking) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.END_RANKING.getValue());
		p.writeInt(ranking.size());
		for (Ranking data : ranking) {
			p.writeInt(data.getRank()); // 순위
			p.writeString(data.getNickname());
			p.writeInt(data.getScore());
		}
		return p.getPacket();
	}

	public static byte[] showAllRanking(List<Ranking> ranking) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.SHOW_RANKING.getValue());
		p.writeInt(ranking.size());
		for (Ranking data : ranking) {
			p.writeInt(data.getRank()); // 순위
			p.writeString(data.getNickname());
			p.writeInt(data.getScore());
		}
		return p.getPacket();
	}

	public static byte[] correct(int correct_count) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.CORRECT.getValue());
		p.writeInt(correct_count);
		return p.getPacket();
	}

	public static byte[] showNotice(int type) {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.SHOW_NOTICE.getValue());
		/*
		 * 1 : 게임을 시작혀려면 최소 2명 이상이 필요합니다.
		 * 2 : 방장만 할 수 있습니다.
		 * 3 : 자신에게는 할 수 없습니다.
		 */
		p.writeInt(type);
		return p.getPacket();
	}

	public static byte[] kick() {
		PacketWriter p = new PacketWriter();
		p.writeOpcode(SendOpcode.KICK.getValue());
		return p.getPacket();
	}
}
