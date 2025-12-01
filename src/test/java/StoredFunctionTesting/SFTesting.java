package StoredFunctionTesting;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

import org.apache.commons.lang3.StringUtils;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class SFTesting {
	
	Connection con = null;
	Statement stmt;
	ResultSet res;
	ResultSet res1;
	ResultSet res2;
	CallableStatement cstmt;
	@BeforeClass
	public void setup() throws SQLException {
		
		con = DriverManager.getConnection("jdbc:mysql://localhost:3306/classicmodels","root","root");
		
	}
	
	
	@Test(priority = 1)
	public void test_storedfunctionexists() throws SQLException {
		
		stmt=con.createStatement();
		res=stmt.executeQuery("show function status WHERE name='CustomerLevel'");
		res.next();
		Assert.assertEquals(res.getString("Name"), "CustomerLevel");
		
	}
	
	public boolean compareResultsets(ResultSet resultSet1,ResultSet resultSet2) throws SQLException{
		while(resultSet1.next()) {
			resultSet2.next();
			int count=resultSet1.getMetaData().getColumnCount();
			for(int i=1;i<=count;i++) {
				if(!StringUtils.equals(resultSet1.getString(i), resultSet2.getString(i))) {
					return false;
				}
				
			
			}
		}
		return true;
	}
	
	@Test(priority = 2)
	public void test_getcustomerlevelstoredfunction() throws SQLException {
		
		
		res1=con.createStatement().executeQuery("SELECT customerName,CustomerLevel(creditLimit) from customers;");
		res2=con.createStatement().executeQuery("SELECT customerName,CASE WHEN creditlimit> 50000 THEN  'platinum' WHEN  creditlimit>= 20000 AND creditlimit< 50000 THEN  'gold' WHEN  creditlimit < 20000 THEN  'silver'END AS customerlevel FROM customers");
		
		Assert.assertEquals(compareResultsets(res1,res2),true);
		
	}
	
	
	@Test(priority = 3)
	public void test_getcustomerlevelSFwithSP() throws SQLException {
		
		cstmt = con.prepareCall("{call GetCustomercreditLevel(?,?)}");
		cstmt.setInt(1, 103);
		cstmt.registerOutParameter(2, Types.VARCHAR);
		cstmt.executeQuery();
		String cust_level = cstmt.getString(2);
		System.out.println(cust_level);
		stmt = con.createStatement();
		res = stmt.executeQuery("SELECT customerName,CASE WHEN creditlimit> 50000 THEN  'platinum' WHEN  creditlimit>= 20000 AND creditlimit< 50000 THEN  'gold' WHEN  creditlimit < 20000 THEN  'silver'END AS customerlevel FROM customers WHERE customernumber=103");
		res.next();
		String expected_cust_level=res.getString("CustomerLevel");
		System.out.println(expected_cust_level);
		Assert.assertEquals(expected_cust_level, cust_level);
		
		
	}
	
	@AfterClass
	void teardown() throws SQLException {
		con.close();
	}

}
