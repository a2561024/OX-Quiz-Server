package packet.opcode;

public enum RecvOpcode {
	LOGIN(1),
	ID_CHECK(2),
	SIGNUP(3),
	PW_FIND(4),
	PW_CHANGE(5),
	CHAT(6),
	CREATE_ROOM(7),
	JOIN_ROOM(9),
	EXIT_ROOM(10),
	GAME_START(11),
	SELECT_ANSWER(12),
	REQUEST_RANKING(13),
	KICK(14),
	GIVE_SUPER_USER(15),;

	private final int value;

	RecvOpcode(int value) {
		this.value = value;
	}

	public int getValue() {
		return value;
	}
}
