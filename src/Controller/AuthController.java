/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import Koneksi.DatabaseConnection;
import Model.UserModel;
import Utils.Session;

/**
 *
 * @author diata
 */
public class AuthController {

    public boolean register(String username, String password, String role) {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            String userQuery = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
            stmt = conn.prepareStatement(userQuery, PreparedStatement.RETURN_GENERATED_KEYS);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            int userId = -1;
            if (rs.next()) {
                userId = rs.getInt(1);
            }

            String roleQuery = "";
            if (role.equals("customer")) {
                roleQuery = "INSERT INTO customers (user_id, name, phone, address) VALUES (?, ?, ?, ?)";
                stmt = conn.prepareStatement(roleQuery);
                stmt.setInt(1, userId);
                stmt.setString(2, username); 
                stmt.setString(3, ""); 
                stmt.setString(4, ""); 
            } else if (role.equals("mechanic")) {
                roleQuery = "INSERT INTO mechanics (user_id, name, phone, status) VALUES (?, ?, ?, ?)";
                stmt = conn.prepareStatement(roleQuery);
                stmt.setInt(1, userId);
                stmt.setString(2, username); 
                stmt.setString(3, ""); 
                stmt.setString(4, "available"); 
            }

            if (!roleQuery.isEmpty()) {
                stmt.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); 
                } catch (SQLException rollbackEx) {
                }
            }
            return false;
        } finally {
            try {
                if (stmt != null) {
                    stmt.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException closeEx) {
            }
        }
    }

    public UserModel login(String username, String password, String role) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "";
            if (role.equals("mechanic")) {
                // Query untuk mekanik
                query = "SELECT u.user_id, u.username, u.role, m.mechanic_id, m.phone, m.status "
                        + "FROM users u JOIN mechanics m ON u.user_id = m.user_id "
                        + "WHERE u.username = ? AND u.password = ? AND u.role = ?";
            } else if (role.equals("customer")) {
                // Query untuk customer
                query = "SELECT u.user_id, u.username, u.role, c.customer_id, c.phone, c.address "
                        + "FROM users u LEFT JOIN customers c ON u.user_id = c.user_id "
                        + "WHERE u.username = ? AND u.password = ? AND u.role = ?";
            }

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                UserModel user = new UserModel();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));

                Session.setUserId(user.getUserId());
                Session.setUsername(user.getUsername());
                Session.setRole(user.getRole());

                if (role.equals("mechanic")) {
                    Session.setMechanicId(rs.getInt("mechanic_id"));
                    Session.setPhone(rs.getString("phone"));
                    Session.setStatus(rs.getString("status"));
                } else if (role.equals("customer")) {
                    Session.setCustomerId(rs.getInt("customer_id"));
                    Session.setPhone(rs.getString("phone"));
                    Session.setAddress(rs.getString("address"));
                }

                return user; 
            } else {
                return null; 
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

}
