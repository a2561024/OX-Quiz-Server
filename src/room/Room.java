package room;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

import client.OxClient;
import handler.ranking.Ranking;
import packet.creator.PacketCreator;
import quiz.Quiz;
import quiz.QuizFactory;

public class Room {

	private static Map<Integer, Room> rooms = new HashMap<>();

	private Map<Integer, OxClient> users = new HashMap<>();

	public static int lastId = 1;

	private int id;
	private String name;

	private OxClient superUser = null;

	private int quizCount = 20; // 출제될 문제 수
	private int maxCount = 10; // 방에 최대 입장 가능한 인원 수
	private boolean start;

	private Set<Integer> quizs = new HashSet<>(); // 이미 나왔던 문제

	public Room(int id, String name) {
		this.id = id;
		this.name = name;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public OxClient getSuperUser() {
		return superUser;
	}

	public void setSuperUser(OxClient superUser) {
		this.superUser = superUser;
	}

	public static Room getRoom(int roomId) {
		return rooms.get(roomId);
	}

	public boolean isStart() {
		return start;
	}

	public void setStart(boolean start) {
		this.start = start;
	}

	public int getQuizCount() {
		return quizCount;
	}

	public void setQuizCount(int quizCount) {
		this.quizCount = quizCount;
	}

	public int getMaxCount() {
		return maxCount;
	}

	public void setMaxCount(int maxCount) {
		this.maxCount = maxCount;
	}

	public static Room addRoom(String name) {
		Room room = new Room(lastId++, name);
		rooms.put(room.getId(), room);
		return room;
	}

	public static void addRoom(int roomId) {
		rooms.put(roomId, new Room(roomId, null));
	}

	public void addUser(OxClient client) {
		users.put(client.getId(), client);
		if (id == 0) { // 대기실에 들어온 유저에게 방목록 갱신
			client.sendPacket(PacketCreator.updateRoom(getRooms()));
		} else if (superUser == null) {
			superUser = client;
		}
	}

	public void removeUser(OxClient client) {
		users.remove(client.getId());
		if (this.id != 0) {
			if (users.size() > 0) {
				broadcast(PacketCreator.exitNotice(client.getNickname()));
				if (client == superUser) {
					superUser = users.values().stream().skip((int) (users.size() * Math.random())).findFirst().get(); // 방장
																														// 랜덤으로
																														// 지목
					broadcast(PacketCreator.changeSuperUser(superUser));
				}
			} else { // 대기실이 아닌 방일 때 유저 수가 0이 되면
				rooms.remove(this.id); // 방 삭제
				Room.getRoom(0).broadcast(PacketCreator.updateRoom(getRooms())); // 대기실에 있는 사람들에게 방갱신 패킷 송신
			}
		}
	}

	public void broadcast(byte[] p) {
		for (OxClient user : users.values()) {
			user.sendPacket(p);
		}
	}

	public void broadcast(OxClient c, byte[] p) {
		for (OxClient user : users.values()) {
			if (c != user) {
				user.sendPacket(p);
			}
		}
	}

	public Collection<OxClient> getUsers() {
		return users.values();
	}

	public static List<Room> getRooms() {
		return rooms.values().stream().filter(i -> i.getId() != 0 && !i.isStart()).toList();
	}

	private int time = 5;

	public void start() {
		this.start = true;
		Timer timer = new Timer();
		time = 5;
		TimerTask m_task = new TimerTask() {
			@Override
			public void run() {
				if (time >= -1) {
					broadcast(PacketCreator.timer(time--));
				} else {
					quizTimer();
					timer.cancel();
				}
			}
		};
		timer.schedule(m_task, 1000, 1000);
	}

	private int quizTime = 10;
	private int quizNumber = 0;
	private Quiz quiz = null;

	public void quizTimer() {
		Timer timer = new Timer();
		quizTime = 10;
		TimerTask m_task = new TimerTask() {
			@Override
			public void run() {
				if (quizTime == 10) {
					while (true) {
						quiz = QuizFactory.getQuiz(QuizFactory.getKeySet().stream()
								.skip((int) (QuizFactory.getKeySet().size() * Math.random())).findFirst().get());
						if (quizs.add(quiz.getId())) { // 출제 안 된 문제면 무한루프 탈출
							break;
						}
					}
					broadcast(PacketCreator.showQuiz(quiz, ++quizNumber));
				}
				if (quizTime >= 0) {
					broadcast(PacketCreator.timer(quizTime--));
				} else {
					for (OxClient client : users.values()) { // 정답 체크
						if ((client.getAnswer() == 1 && quiz.isAnswer())
								|| (client.getAnswer() == 0 && !quiz.isAnswer())) { // 답이 O일 때 O를 고르면 or 답이 X일 때 X를 고르면
							client.setCorrectCount(client.getCorrectCount() + 1);
							client.sendPacket(PacketCreator.correct(client.getCorrectCount()));
						}
					}
					waitTimer();
					broadcast(PacketCreator.shoWComment(quiz));
					timer.cancel();
				}
			}
		};
		timer.schedule(m_task, 0, 1000);
	}

	public void waitTimer() {
		Timer timer = new Timer();
		TimerTask m_task = new TimerTask() {
			@Override
			public void run() {
				if (quizCount > quizNumber) {
					for (OxClient client : users.values()) {
						client.setAnswer(-1);// 문제가 넘어갈 때 이전에 골랐던 O/X 값 초기화
					}
					quizTimer();
				} else {
					broadcast(PacketCreator.endTimer());
					endTimer();
				}
			}
		};
		timer.schedule(m_task, 7000);
	}

	public void endTimer() {
		// 게임 랭킹 정리
		List<OxClient> ranking = new ArrayList<>(users.values());
		Collections.sort(ranking, new Comparator<OxClient>() {
			@Override
			public int compare(OxClient o1, OxClient o2) {
				return o2.getCorrectCount() - o1.getCorrectCount();
			}
		});
		// 동점자 동일 순위로 정리
		int rank = 1;
		int prev_rank = rank;
		int prev_score = 0;
		List<Ranking> list = new ArrayList<>();
		for (OxClient client : ranking) {
			Ranking data = new Ranking(rank, client.getNickname(), client.getCorrectCount());
			if (prev_score == client.getCorrectCount()) {
				data.setRank(prev_rank);
			} else {
				prev_rank = rank;
			}
			if (rank == 1) { // 1위일 경우 승리 카운트 증가
				client.setWincount(client.getWincount() + 1);
				client.save();
			}
			rank++;
			prev_score = data.getScore();
			list.add(data);
		}
		Timer timer = new Timer();
		TimerTask m_task = new TimerTask() {
			@Override
			public void run() {
				broadcast(PacketCreator.showRanking(list));
				for (OxClient client : ranking) {
					client.setRoom(Room.getRoom(0)); // 대기실로
				}
				// 결과 발표 후 대기실로
			}
		};
		timer.schedule(m_task, 7000);
	}

	public void kick(String nickname) {
		for (OxClient client : users.values()) {
			if (client.getNickname().equals(nickname)) {
				client.setRoom(Room.getRoom(0)); // 대기실로 이동
				client.sendPacket(PacketCreator.kick());
				break;
			}
		}
	}

	public void giveSuperUser(String nickname) {
		for (OxClient client : users.values()) {
			if (client.getNickname().equals(nickname)) {
				superUser = client;
				broadcast(PacketCreator.changeSuperUser(client));
				break;
			}
		}
	}
}
