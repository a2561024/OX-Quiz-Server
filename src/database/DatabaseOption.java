package database;

public class DatabaseOption {
	public static final String MySQLURL = "jdbc:mysql://localhost:3306/sampledb";
	public static final String MySQLUSER = "root";
	public static final String MySQLPASS = "censored";
	public static int MySQLMINCONNECTION = 10;
	public static int MySQLMAXCONNECTION = 5000;
	public static int open_files_limit = 32000;
	public static int wait_timeout = 300;
	public static int max_connections = 10000;
	public static int innodb_lock_wait_timeout = 100;
}
