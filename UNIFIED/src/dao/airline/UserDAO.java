package dao.airline;

import db.DBConnection;
import java.sql.*;

public class UserDAO {

    /**
     * Authenticates user and returns their role
     * @return role string (USER, AIRLINE_ADMIN, TRAIN_ADMIN, BUS_ADMIN) or null if authentication fails
     */
    public String authenticate(String username, String password){

        try{
            Connection con = DBConnection.getConnection();

            if(con == null)
                return null;

            Statement st = con.createStatement();

            String sql =
            "SELECT role FROM users WHERE username='"
            + username.trim()
            + "' AND password='"
            + password.trim()
            + "'";

            ResultSet rs = st.executeQuery(sql);

            if(rs.next()){
                String role = rs.getString("role");
                con.close();
                return role;
            }

            con.close();
        }
        catch(Exception e){
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Legacy login method - for backward compatibility
     * @deprecated Use authenticate() instead
     */
    @Deprecated
    public boolean login(String username, String password){
        return authenticate(username, password) != null;
    }

    /**
     * Registers a new user with default role 'USER' and security questions
     * @param username The username to register
     * @param password The password for the user
     * @param securityQ1Answer Answer to "What was the name of your first school?"
     * @param securityQ2Answer Answer to "What is the name of your best childhood friend?"
     * @param securityQ3Answer Answer to "What was your childhood dream job?"
     * @return true if registration successful, false if username exists or error occurs
     */
    public boolean registerUser(String username, String password, 
                               String securityQ1Answer, String securityQ2Answer, String securityQ3Answer) {
        Connection con = null;
        PreparedStatement pstmt = null;
        
        try {
            con = DBConnection.getConnection();
            
            if (con == null) {
                System.err.println("Database connection failed");
                return false;
            }

            // Check if username already exists
            String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
            pstmt = con.prepareStatement(checkSql);
            pstmt.setString(1, username.trim());
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                // Username already exists
                System.err.println("Username already exists: " + username);
                rs.close();
                pstmt.close();
                con.close();
                return false;
            }
            rs.close();
            pstmt.close();

            // Insert new user with default role 'USER' and security question answers
            String insertSql = "INSERT INTO users (username, password, role, security_q1_answer, security_q2_answer, security_q3_answer) " +
                             "VALUES (?, ?, 'USER', ?, ?, ?)";
            pstmt = con.prepareStatement(insertSql);
            pstmt.setString(1, username.trim());
            pstmt.setString(2, password.trim());
            pstmt.setString(3, securityQ1Answer.trim());
            pstmt.setString(4, securityQ2Answer.trim());
            pstmt.setString(5, securityQ3Answer.trim());
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            con.close();
            
            System.out.println("User registered successfully: " + username);
            return rowsAffected > 0;
            
        } catch (Exception e) {
            System.err.println("Error registering user: " + e.getMessage());
            e.printStackTrace();
            try {
                if (pstmt != null) pstmt.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            return false;
        }
    }

    /**
     * Legacy registration method - for backward compatibility
     * @deprecated Use registerUser(username, password, q1, q2, q3) instead
     */
    @Deprecated
    public boolean registerUser(String username, String password) {
        return registerUser(username, password, "", "", "");
    }

    /**
     * Gets the role of a user by username
     * @param username The username to look up
     * @return role string (USER, AIRLINE_ADMIN, TRAIN_ADMIN, BUS_ADMIN) or null if user not found
     */
    public String getUserRole(String username) {
        Connection con = null;
        PreparedStatement pstmt = null;
        
        try {
            con = DBConnection.getConnection();
            
            if (con == null) {
                return null;
            }

            String sql = "SELECT role FROM users WHERE username = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, username.trim());
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String role = rs.getString("role");
                rs.close();
                pstmt.close();
                con.close();
                return role;
            }
            
            rs.close();
            pstmt.close();
            con.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (pstmt != null) pstmt.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        
        return null;
    }
    
    /**
     * Check if a username exists in the system
     * @param username The username to check
     * @return true if username exists, false otherwise
     */
    public boolean checkUsernameExists(String username) {
        Connection con = null;
        PreparedStatement pstmt = null;
        
        try {
            con = DBConnection.getConnection();
            
            if (con == null) {
                return false;
            }

            String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, username.trim());
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                boolean exists = rs.getInt(1) > 0;
                rs.close();
                pstmt.close();
                con.close();
                return exists;
            }
            
            rs.close();
            pstmt.close();
            con.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (pstmt != null) pstmt.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        
        return false;
    }
    
    /**
     * Reset password for a user
     * @param username The username whose password to reset
     * @param newPassword The new password
     * @return true if password reset successful, false otherwise
     */
    public boolean resetPassword(String username, String newPassword) {
        Connection con = null;
        PreparedStatement pstmt = null;
        
        try {
            con = DBConnection.getConnection();
            
            if (con == null) {
                return false;
            }

            String sql = "UPDATE users SET password = ? WHERE username = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, newPassword.trim());
            pstmt.setString(2, username.trim());
            
            int rowsAffected = pstmt.executeUpdate();
            
            pstmt.close();
            con.close();
            
            return rowsAffected > 0;
            
        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (pstmt != null) pstmt.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        
        return false;
    }
    
    /**
     * Verify security question answers for a user
     * @param username The username to verify
     * @param answer1 Answer to "What was the name of your first school?"
     * @param answer2 Answer to "What is the name of your best childhood friend?"
     * @param answer3 Answer to "What was your childhood dream job?"
     * @return true if all answers match, false otherwise
     */
    public boolean verifySecurityQuestions(String username, String answer1, String answer2, String answer3) {
        Connection con = null;
        PreparedStatement pstmt = null;
        
        try {
            con = DBConnection.getConnection();
            
            if (con == null) {
                return false;
            }

            String sql = "SELECT security_q1_answer, security_q2_answer, security_q3_answer " +
                        "FROM users WHERE username = ?";
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, username.trim());
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String storedAnswer1 = rs.getString("security_q1_answer");
                String storedAnswer2 = rs.getString("security_q2_answer");
                String storedAnswer3 = rs.getString("security_q3_answer");
                
                rs.close();
                pstmt.close();
                con.close();
                
                // Case-insensitive comparison
                return storedAnswer1 != null && storedAnswer1.trim().equalsIgnoreCase(answer1.trim()) &&
                       storedAnswer2 != null && storedAnswer2.trim().equalsIgnoreCase(answer2.trim()) &&
                       storedAnswer3 != null && storedAnswer3.trim().equalsIgnoreCase(answer3.trim());
            }
            
            rs.close();
            pstmt.close();
            con.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (pstmt != null) pstmt.close();
                if (con != null) con.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        
        return false;
    }
}