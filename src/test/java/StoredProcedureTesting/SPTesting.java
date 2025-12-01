package StoredProcedureTesting;

import static org.testng.Assert.assertEquals;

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

import com.mysql.cj.protocol.Resultset;

public class SPTesting {
	
	//before testing the stored procedure prerequisite -- we need to open an sql connection and close it 
	
	Connection con=null;
	Statement stmt=null;
	ResultSet res;
	ResultSet res1;
	ResultSet res2;
	CallableStatement Cstmt;
	
	//this mwthod is to open and establish the connection to your database
	@BeforeClass
	void setup() throws SQLException {
		//this connection variable can be used in later test for writing sql queries
		con =DriverManager.getConnection("jdbc:mysql://localhost:3306/classicmodels","root","root");
		
	}
	
	
	@Test(priority=1)
	void testSPexists() throws SQLException {
		
		stmt=con.createStatement();
		res=stmt.executeQuery("show procedure status where Name='select_all_customers'");
		//next()  -- to point to the current record in this result set
		res.next();
		Assert.assertEquals(res.getString("Name"), "select_all_customers");
		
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

	@Test(priority=2)
	void test_selectallcustomers() throws SQLException {
		//this is to call stored procedure using con.preparecall
		Cstmt=con.prepareCall("{call select_all_customers()}");
		res1=Cstmt.executeQuery();//this is resultset1
		
		stmt=con.createStatement();
		res2=stmt.executeQuery("select * from customers");
		
		Assert.assertEquals(compareResultsets(res1,res2),true);
	}
	
	
	@Test(priority=3)
	void test_selectcustomersbycity() throws SQLException {
		//this is to call stored procedure using con.preparecall
		Cstmt=con.prepareCall("{call selectcustomersbycity(?)}");
		Cstmt.setString(1,"Singapore");
		res1=Cstmt.executeQuery();//this is resultset1
		
		stmt=con.createStatement();
		res2=stmt.executeQuery("select * from customers WHERE city='singapore'");
		
		Assert.assertEquals(compareResultsets(res1,res2),true);
	}
	
	@Test(priority=4)
	void test_selectcustomersbycityandcode() throws SQLException {
		//this is to call stored procedure using con.preparecall
		Cstmt=con.prepareCall("{call selectcustomersbycityandcode(?,?)}");
		Cstmt.setString(1,"Singapore");
		Cstmt.setString(2,"079903");

		res1=Cstmt.executeQuery();//this is resultset1
		
		stmt=con.createStatement();
		res2=stmt.executeQuery("select * from customers WHERE city='singapore' AND postalcode='079903'");
		
		Assert.assertEquals(compareResultsets(res1,res2),true);
	}
	@Test(priority=5)
	public void test_customershippingstatus() throws SQLException{
		Cstmt = con.prepareCall("{call customershippingstatus(?,?,?,?,?,?,?)}");
		Cstmt.setInt(1, 141);
		Cstmt.registerOutParameter(2, Types.INTEGER);
		Cstmt.registerOutParameter(3, Types.INTEGER);
		Cstmt.registerOutParameter(4, Types.INTEGER);
		Cstmt.registerOutParameter(5, Types.INTEGER);
		Cstmt.registerOutParameter(6, Types.INTEGER);
		Cstmt.registerOutParameter(7, Types.INTEGER);
		
		Cstmt.executeQuery();
		//shipped,@Cancelled,@OnHold,@Resolved,@Disputed,@InProcess
		int shipped = Cstmt.getInt(2);
		int Cancelled = Cstmt.getInt(3);
		int OnHold = Cstmt.getInt(4);
		int Resolved = Cstmt.getInt(5);
		int Disputed = Cstmt.getInt(6);
		int InProcess = Cstmt.getInt(7);
		
		System.out.println(shipped+" "+Cancelled+" "+OnHold +" "+Resolved +" "+Disputed +" "+InProcess);
		
		stmt = con.createStatement();
		res= stmt.executeQuery("select(select count(*) AS shipped FROM Orders WHERE customerNumber=141 AND status ='shipped') AS shipped,(select count(*) AS Cancelled FROM Orders WHERE customerNumber=141 AND status ='Cancelled') AS Cancelled,(select count(*) AS OnHold FROM Orders WHERE customerNumber=141 AND status ='On Hold') AS OnHold,(select count(*) AS Disputed FROM Orders WHERE customerNumber=141 AND status ='Disputed') AS Disputed,(select count(*) AS Resolved FROM Orders WHERE customerNumber=141 AND status ='Resolved') AS Resolved,(select count(*) AS InProcess FROM Orders WHERE customerNumber=141 AND status ='In Process') AS InProcess");
		
		
		res.next();
		
		int exp_shipped = res.getInt("shipped");
		int exp_Cancelled = res.getInt("Cancelled");
		int exp_OnHold = res.getInt("OnHold");
		int exp_Resolved = res.getInt("Resolved");
		int exp_Disputed = res.getInt("Disputed");
		int exp_InProcess = res.getInt("InProcess");
		System.out.println(exp_shipped+" "+exp_Cancelled+" "+exp_OnHold +" "+exp_Resolved +" "+exp_Disputed +" "+exp_InProcess);
		
		if(shipped==exp_shipped && Cancelled == exp_Cancelled && OnHold == exp_OnHold && Resolved == exp_Resolved && Disputed == exp_Disputed && InProcess ==exp_InProcess) {
			Assert.assertTrue(true);
		}
		else
			Assert.assertTrue(false);
		
	}
	
	@Test(priority=6)
	public void test_shippingbycountry() throws SQLException {
		
		Cstmt = con.prepareCall("{call shippingbycountry(?,?)}");
		Cstmt.setInt(1, 112);
		Cstmt.registerOutParameter(2, Types.VARCHAR);
		Cstmt.executeQuery();
		
		String shipped = Cstmt.getString(2);
		
		stmt = con.createStatement();
		res = stmt.executeQuery("select country,\r\n"
				+ "case \r\n"
				+ "WHEN country = 'USA' THEN '2 day shipping'\r\n"
				+ "WHEN country = 'Canada' THEN '3 day shipping'\r\n"
				+ "ELSE '5 day shipping'\r\n"
				+ "END AS shippingtime\r\n"
				+ "FROM customers where customernumber=112");
		res.next();
		String expectedshippingtime= res.getString("ShippingTime");
		
		Assert.assertEquals(shipped, expectedshippingtime);
		
		
	}
	
	
	@AfterClass
	void teardown() throws SQLException {
		con.close();
	}

}
