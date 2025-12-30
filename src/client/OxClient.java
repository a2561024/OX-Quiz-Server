package client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import database.DatabaseConnection;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;
import room.Room;

public class OxClient {

	public final static AttributeKey<OxClient> CLIENTKEY = AttributeKey.valueOf("oxclient_netty");
	private Channel session;
	private final transient Lock mutex = new ReentrantLock(true);
	private int id;
	private String nickname;
	private Room room;
	private int answer = -1;
	private int correctCount = 0;
	private int wincount;

	public OxClient(Channel session) {
		this.session = session;
	}

	public final Lock getLock() {
		return mutex;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public int getWincount() {
		return wincount;
	}

	public void setWincount(int wincount) {
		this.wincount = wincount;
	}

	public String getIp() {
		return session.remoteAddress().toString().split(":")[0];
	}

	public void sendPacket(byte[] data) {
		if (data == null) {
			return;
		}
		session.writeAndFlush(data);
	}

	public Room getRoom() {
		return room;
	}

	public void setRoom(Room room) {
		correctCount = 0; // 방 바뀌면 점수 초기화
		if (this.room != null) {
			this.room.removeUser(this);
		}
		this.room = room;
		room.addUser(this);
	}

	public void disconnect() {
		room.removeUser(this);
		save();
	}

	public int getAnswer() {
		return answer;
	}

	public void setAnswer(int answer) {
		this.answer = answer;
	}

	public int getCorrectCount() {
		return correctCount;
	}

	public void setCorrectCount(int correctCount) {
		this.correctCount = correctCount;
	}

	public void save() {
		Connection conn = null;
		PreparedStatement ps = null;
		try {
			conn = DatabaseConnection.getConnection();
			ps = conn.prepareStatement("UPDATE accounts SET wincount=? WHERE id=?");
			ps.setInt(1, wincount);
			ps.setInt(2, id);

			ps.executeUpdate();

			ps.close();
			conn.close();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (conn != null) {
				try {
					conn.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			if (ps != null) {
				try {
					ps.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}
}
