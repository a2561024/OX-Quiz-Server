package packet.opcode;

public enum SendOpcode {
	LOGIN(1),
	SIGNUP(2),
	CHAT(3),
	UPDATE_ROOM(4),
	JOIN_ROOM(5),
	EXIT_ROOM(6),
	JOIN_NOTICE(7),
	EXIT_NOTICE(8),
	CHANGE_SUPER_USER(9),
	GAME_START(10),
	START_TIMER(11),
	TIMER(12),
	SHOW_QUIZ(13),
	SHOW_COMMENT(14),
	CORRECT(15),
	END_TIMER(16),
	END_RANKING(17),
	SHOW_RANKING(18),
	SHOW_NOTICE(19),
	KICK(20),;

	private final int value;

	SendOpcode(int value) {
		this.value = value;
	}

	public int getValue() {
		return value;
	}
}
