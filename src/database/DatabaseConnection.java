package database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.apache.commons.dbcp.ConnectionFactory;
import org.apache.commons.dbcp.DriverManagerConnectionFactory;
import org.apache.commons.dbcp.PoolingDataSource;
import org.apache.commons.pool.impl.GenericObjectPool;

@SuppressWarnings("unused")
public class DatabaseConnection {

	private static DataSource dataSource;
	private static GenericObjectPool connectionPool;
	/**
	 * MySQL 5.0.51 community -> MySQL
	 */
	private static String databaseName;
	/**
	 * MySQL 5.0.51 community -> 5
	 */
	private static int databaseMajorVersion;
	/**
	 * MySQL 5.0.51 community -> 0
	 */
	private static int databaseMinorVersion;
	private static String databaseProductVersion;

	public synchronized static void init() {
		if (dataSource != null) {
			return;
		}

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (Throwable ex) {
			System.exit(1);
		}

		connectionPool = new GenericObjectPool();

		if (DatabaseOption.MySQLMINCONNECTION > DatabaseOption.MySQLMAXCONNECTION) {
			DatabaseOption.MySQLMAXCONNECTION = DatabaseOption.MySQLMINCONNECTION;
		}

		connectionPool.setMaxIdle(DatabaseOption.MySQLMINCONNECTION);
		connectionPool.setMaxActive(DatabaseOption.MySQLMAXCONNECTION);
		connectionPool.setTestOnBorrow(true);
		connectionPool.setMaxWait(5000);

		try {
			dataSource = setupDataSource();
			Connection c = getConnection();
			DatabaseMetaData dmd = c.getMetaData();
			databaseName = dmd.getDatabaseProductName();
			databaseMajorVersion = dmd.getDatabaseMajorVersion();
			databaseMinorVersion = dmd.getDatabaseMinorVersion();
			databaseProductVersion = dmd.getDatabaseProductVersion();
			c.close();
		} catch (Exception e) {
			System.err.println("DB 연결 실패.");
			e.printStackTrace();
			System.exit(1);
		}
	}

	private static DataSource setupDataSource() throws Exception {
		ConnectionFactory conFactory = new DriverManagerConnectionFactory(DatabaseOption.MySQLURL,
				DatabaseOption.MySQLUSER, DatabaseOption.MySQLPASS);

		new PoolableConnectionFactoryAE(conFactory, connectionPool, null, 1, false, true);

		return new PoolingDataSource(connectionPool);
	}

	public static synchronized void shutdown() {
		try {
			connectionPool.close();
		} catch (Exception e) {
		}

		dataSource = null;
	}

	public static Connection getConnection() throws SQLException {
		if (connectionPool.getNumIdle() == 0) {
			connectionPool.setMaxActive(Math.min(connectionPool.getMaxActive() + 1, 10000));
		}
		final Connection con = dataSource.getConnection();
		return con;
	}

	public static int getActiveConnections() {
		return connectionPool.getNumActive();
	}

	public static int getIdleConnections() {
		return connectionPool.getNumIdle();
	}

	public static final int CLOSE_CURRENT_RESULT = 1;
	/**
	 * The constant indicating that the current <code>ResultSet</code> object should
	 * not be closed when calling <code>getMoreResults</code>.
	 *
	 * @since 1.4
	 */
	public static final int KEEP_CURRENT_RESULT = 2;
	/**
	 * The constant indicating that all <code>ResultSet</code> objects that have
	 * previously been kept open should be closed when calling
	 * <code>getMoreResults</code>.
	 *
	 * @since 1.4
	 */
	public static final int CLOSE_ALL_RESULTS = 3;
	/**
	 * The constant indicating that a batch statement executed successfully but that
	 * no count of the number of rows it affected is available.
	 *
	 * @since 1.4
	 */
	public static final int SUCCESS_NO_INFO = -2;
	/**
	 * The constant indicating that an error occured while executing a batch
	 * statement.
	 *
	 * @since 1.4
	 */
	public static final int EXECUTE_FAILED = -3;
	/**
	 * The constant indicating that generated keys should be made available for
	 * retrieval.
	 *
	 * @since 1.4
	 */
	public static final int RETURN_GENERATED_KEYS = 1;
	/**
	 * The constant indicating that generated keys should not be made available for
	 * retrieval.
	 *
	 * @since 1.4
	 */
	public static final int NO_GENERATED_KEYS = 2;

}
