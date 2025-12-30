package handler.ranking;

public class Ranking {

	private int rank;
	private String nickname;
	private int score;

	public Ranking(int rank, String nickname, int score) {
		this.rank = rank;
		this.nickname = nickname;
		this.score = score;
	}

	public int getRank() {
		return rank;
	}

	public void setRank(int rank) {
		this.rank = rank;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}

}
