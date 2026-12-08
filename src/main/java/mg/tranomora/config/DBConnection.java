package mg.tranomora.config;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.SQLException;

public class DBConnection  {
	private static final String URL  = "jdbc:mysql://localhost:3306/trano_mora";
	private static final String USER  = "root";
	private static final String MOTPASS  = "henri1234";
	
    public static Connection getConnexion() throws SQLException {
    	
    	try {
          
    		Class.forName("com.mysql.cj.jdbc.Driver");
    		System.out.println("DB Connecter: message via Class! ");
    		
    	}catch (ClassNotFoundException e ){
    		
    		throw new SQLException(e);
    	}
    	return DriverManager.getConnection(URL, USER, MOTPASS);
    }
}