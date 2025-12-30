package quiz;

import java.sql.Connection;
import java.sql.DriverManager;

public class DataReader {

	private static Connection con;

	public final static String DATABASE = "masterdata.db";

	public static Connection getConnection() {
		try {
			Class.forName("org.sqlite.JDBC");
			con = DriverManager.getConnection("jdbc:sqlite:" + DATABASE);
		} catch (Exception ex) {
			ex.printStackTrace();
			System.exit(1);
		}
		return con;
	}
}