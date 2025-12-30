package launch;

import database.DatabaseConnection;
import quiz.QuizFactory;
import room.Room;
import server.OxServer;

public class Start {

	public static void main(String[] args) {
		DatabaseConnection.init();
		QuizFactory.loadData(); // 퀴즈 데이터 불러오기
		Room.addRoom(0); // 대기실 추가
		OxServer.getInstance().run();
	}
}
