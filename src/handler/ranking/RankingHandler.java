package handler.ranking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import client.OxClient;
import database.DatabaseConnection;
import packet.LittleEndianAccessor;
import packet.creator.PacketCreator;

public class RankingHandler {

	public static void showRanking(OxClient client, LittleEndianAccessor lea) {
		List<Ranking> list = new ArrayList<>();

		Connection conn = null;
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			conn = DatabaseConnection.getConnection();
			ps = conn.prepareStatement("SELECT * FROM accounts WHERE wincount > 0 ORDER BY wincount DESC");

			rs = ps.executeQuery();

			while (rs.next()) {
				Ranking data = new Ranking(0, rs.getString("nickname"), rs.getInt("wincount"));
				list.add(data);
			}
			rs.close();
			ps.close();
			conn.close();
		} catch (Exception e) {
			client.sendPacket(PacketCreator.login(10));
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
		// 동일 점수 동일 순위로 정리
		int rank = 1;
		int prev_rank = rank;
		int prev_score = 0;
		for (Ranking data : list) {
			data.setRank(rank);
			if (prev_score == data.getScore()) {
				data.setRank(prev_rank);
			} else {
				prev_rank = rank;
			}
			rank++;
			prev_score = data.getScore();
		}
		client.sendPacket(PacketCreator.showAllRanking(list));
	}
}
