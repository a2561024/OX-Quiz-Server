package handler.login;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import client.OxClient;
import database.DatabaseConnection;
import packet.LittleEndianAccessor;
import packet.creator.PacketCreator;
import room.Room;

public class LoginHandler {

	public static void login(OxClient client, LittleEndianAccessor lea) {
		String id_text = lea.readString();
		String pw_text = lea.readString();

		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			conn = DatabaseConnection.getConnection();
			ps = conn.prepareStatement("SELECT * FROM accounts WHERE name=? AND password=?");
			ps.setString(1, id_text);
			ps.setString(2, pw_text);

			rs = ps.executeQuery();

			if (rs.next()) {
				int id = rs.getInt("id");
				String nickname = rs.getString("nickname");
				int wincount = rs.getInt("wincount");
				client.setId(id);
				client.setNickname(nickname);
				client.setWincount(wincount);
				client.sendPacket(PacketCreator.login(client)); // 로그인 성공
				client.setRoom(Room.getRoom(0)); // 대기실로 이동
			} else {
				client.sendPacket(PacketCreator.login(2)); // 로그인 실패
			}
			rs.close();
			ps.close();
			conn.close();
		} catch (Exception e) {
			client.sendPacket(PacketCreator.login(2));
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
			if (rs != null) {
				try {
					rs.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public static void idCheck(OxClient client, LittleEndianAccessor lea) {
		String id = lea.readString();

		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			conn = DatabaseConnection.getConnection();
			ps = conn.prepareStatement("SELECT 1 FROM accounts WHERE name=?");
			ps.setString(1, id);

			rs = ps.executeQuery();

			if (rs.next()) {
				client.sendPacket(PacketCreator.login(5)); // 이미 사용중인 아이디입니다.
			} else {
				client.sendPacket(PacketCreator.login(4)); // 사용할 수 있는 아이디입니다.
			}
			rs.close();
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
			if (rs != null) {
				try {
					rs.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public static void signup(OxClient client, LittleEndianAccessor lea) {
		String id = lea.readString();
		String pw = lea.readString();
		String nickname = lea.readString();
		String hint = lea.readString();

		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			conn = DatabaseConnection.getConnection();

			ps = conn.prepareStatement("SELECT 1 FROM accounts WHERE name=?");
			ps.setString(1, id);

			rs = ps.executeQuery();

			if (rs.next()) {
				client.sendPacket(PacketCreator.login(5)); // 이미 사용중인 아이디입니다.
				return;
			}
			rs.close();
			ps.close();

			ps = conn.prepareStatement("SELECT 1 FROM accounts WHERE nickname=?");
			ps.setString(1, nickname);

			rs = ps.executeQuery();

			if (rs.next()) {
				client.sendPacket(PacketCreator.login(6)); // 이미 사용중인 닉네임입니다.
				return;
			}
			rs.close();
			ps.close();

			ps = conn.prepareStatement("INSERT INTO accounts (name, password, nickname, hint) VALUES (?, ?, ?, ?)");
			ps.setString(1, id);
			ps.setString(2, pw);
			ps.setString(3, nickname);
			ps.setString(4, hint);

			ps.executeUpdate();

			ps.close();
			conn.close();

			client.sendPacket(PacketCreator.login(3)); // 회원가입 성공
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
			if (rs != null) {
				try {
					rs.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public static void findPassword(OxClient client, LittleEndianAccessor lea) {
		String id_text = lea.readString();
		String hint = lea.readString();

		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			conn = DatabaseConnection.getConnection();
			ps = conn.prepareStatement("SELECT * FROM accounts WHERE name=? AND hint=?");
			ps.setString(1, id_text);
			ps.setString(2, hint);

			rs = ps.executeQuery();

			if (rs.next()) {
				int id = rs.getInt("id");
				String nickname = rs.getString("nickname");
				client.setId(id);
				client.setNickname(nickname);
				client.sendPacket(PacketCreator.login(8));
			} else {
				client.sendPacket(PacketCreator.login(7));
			}
			rs.close();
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
			if (rs != null) {
				try {
					rs.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public static void changePassword(OxClient client, LittleEndianAccessor lea) {
		String pw = lea.readString();

		Connection conn = null;
		PreparedStatement ps = null;

		try {
			if (client.getId() > 0) {
				conn = DatabaseConnection.getConnection();
				ps = conn.prepareStatement("UPDATE accounts SET password=? WHERE id=?");
				ps.setString(1, pw);
				ps.setInt(2, client.getId());

				ps.executeUpdate();

				client.sendPacket(PacketCreator.login(9));
				ps.close();
				conn.close();
			} else {
				client.sendPacket(PacketCreator.login(10));
			}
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