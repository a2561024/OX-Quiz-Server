package quiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class QuizFactory {

	public static Map<Integer, Quiz> quizs = new HashMap<>();

	public static void loadData() {

		Connection con = DataReader.getConnection();
		PreparedStatement ps = null;
		ResultSet rs = null;

		try {
			ps = con.prepareStatement("SELECT * FROM quiz");
			rs = ps.executeQuery();
			while (rs.next()) {
				int id = rs.getInt("id");
				String desc = rs.getString("desc");
				String comment = rs.getString("comment");
				int category = rs.getInt("category");
				boolean answer = rs.getInt("answer") == 1;

				Quiz quiz = new Quiz(id, desc, comment, category, answer);

				quizs.put(id, quiz);
			}
			rs.close();
			ps.close();
			System.out.println("퀴즈 " + quizs.size() + "개 불러오기 완료.");
			con.close();
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				if (ps != null) {
					ps.close();
				}
				if (rs != null) {
					rs.close();
				}
				if (con != null) {
					con.close();
				}
			} catch (SQLException ignore) {
			}
		}
	}
	
	public static Collection<Integer> getKeySet() {
		return quizs.keySet();
	}
	
	public static Quiz getQuiz(int id) {
		return quizs.get(id);
	}
}
