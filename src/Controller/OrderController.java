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
import Model.OrderModel;
import Utils.Session;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author diata
 */
public class OrderController {

    public boolean createOrder(int userId, String problemDescription) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO orders (customer_id, problem_description, status) VALUES (?, ?, 'pending')";
            PreparedStatement stmt = conn.prepareStatement(query);
            int customer_id = Session.getCustomerId();
            stmt.setInt(1, customer_id);
            stmt.setString(2, problemDescription);
            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<OrderModel> getOngoingOrders(int customerId) {
        List<OrderModel> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT order_id, problem_description, status, order_date "
                    + "FROM orders "
                    + "WHERE customer_id = ? AND status IN ('pending', 'assigned')";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderModel order = new OrderModel();
                order.setOrderId(rs.getInt("order_id"));
                order.setProblemDescription(rs.getString("problem_description"));
                order.setStatus(rs.getString("status"));
                order.setOrderDate(rs.getTimestamp("order_date"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<OrderModel> getPendingOrders() {
        List<OrderModel> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT o.order_id, o.problem_description, o.status, c.name AS customer_name, "
                    + "c.address, c.phone FROM orders o "
                    + "JOIN customers c ON o.customer_id = c.customer_id "
                    + "WHERE o.status = 'pending'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderModel order = new OrderModel();
                order.setOrderId(rs.getInt("order_id"));
                order.setProblemDescription(rs.getString("problem_description"));
                order.setStatus(rs.getString("status"));
                order.setCustomerName(rs.getString("customer_name"));
                order.setAddress(rs.getString("address"));
                order.setPhone(rs.getString("phone"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<OrderModel> getOngoingOrders() {
        List<OrderModel> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT o.order_id, c.name AS customer_name, m.name AS mechanic_name, "
                    + "c.address, c.phone "
                    + "FROM orders o "
                    + "JOIN customers c ON o.customer_id = c.customer_id "
                    + "JOIN mechanics m ON o.mechanic_id = m.mechanic_id "
                    + "WHERE o.status = 'assigned'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderModel order = new OrderModel();
                order.setOrderId(rs.getInt("order_id"));
                order.setCustomerName(rs.getString("customer_name"));
                order.setMechanicName(rs.getString("mechanic_name"));
                order.setAddress(rs.getString("address"));
                order.setPhone(rs.getString("phone"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public boolean assignMechanicToOrder(int orderId, int mechanicId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "UPDATE orders SET mechanic_id = ?, status = 'assigned' WHERE order_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, mechanicId);
            stmt.setInt(2, orderId);
            int rowsUpdated = stmt.executeUpdate();

            if (rowsUpdated > 0) {
                query = "UPDATE mechanics SET status = 'assigned' WHERE mechanic_id = ?";
                stmt = conn.prepareStatement(query);
                stmt.setInt(1, mechanicId);
                stmt.executeUpdate();
            }
            return rowsUpdated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<OrderModel> getAssignedOrders(int mechanicId) {
        List<OrderModel> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT o.order_id, c.name AS customer_name, c.address, c.phone, "
                    + "o.problem_description "
                    + "FROM orders o "
                    + "JOIN customers c ON o.customer_id = c.customer_id "
                    + "WHERE o.mechanic_id = ? AND o.status = 'assigned'";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, mechanicId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderModel order = new OrderModel();
                order.setOrderId(rs.getInt("order_id"));
                order.setCustomerName(rs.getString("customer_name"));
                order.setAddress(rs.getString("address"));
                order.setPhone(rs.getString("phone"));
                order.setProblemDescription(rs.getString("problem_description"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public boolean completeOrder(int orderId, double biaya) {
        try (Connection conn = DatabaseConnection.getConnection()) {

            String queryOrder = "UPDATE orders SET status = 'completed', price = ? WHERE order_id = ?";
            PreparedStatement stmtOrder = conn.prepareStatement(queryOrder);
            stmtOrder.setDouble(1, biaya);
            stmtOrder.setInt(2, orderId);
            int rowsUpdatedOrder = stmtOrder.executeUpdate();

            if (rowsUpdatedOrder > 0) {
                String queryGetMechanic = "SELECT mechanic_id FROM orders WHERE order_id = ?";
                PreparedStatement stmtGetMechanic = conn.prepareStatement(queryGetMechanic);
                stmtGetMechanic.setInt(1, orderId);
                ResultSet rs = stmtGetMechanic.executeQuery();

                if (rs.next()) {
                    int mechanicId = rs.getInt("mechanic_id");

                    String queryMechanic = "UPDATE mechanics SET status = 'available' WHERE mechanic_id = ?";
                    PreparedStatement stmtMechanic = conn.prepareStatement(queryMechanic);
                    stmtMechanic.setInt(1, mechanicId);
                    stmtMechanic.executeUpdate();
                }
            }

            return rowsUpdatedOrder > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<OrderModel> getCompletedOrders(int mechanicId) {
        List<OrderModel> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT o.order_id, c.name AS customer_name, c.address, c.phone, "
                    + "o.problem_description, o.price "
                    + "FROM orders o "
                    + "JOIN customers c ON o.customer_id = c.customer_id "
                    + "WHERE o.mechanic_id = ? AND o.status = 'completed'";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, mechanicId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderModel order = new OrderModel();
                order.setOrderId(rs.getInt("order_id"));
                order.setCustomerName(rs.getString("customer_name"));
                order.setAddress(rs.getString("address"));
                order.setPhone(rs.getString("phone"));
                order.setProblemDescription(rs.getString("problem_description"));
                order.setPrice(rs.getDouble("price")); // Ambil harga order
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<OrderModel> getCompletedOrdersAdmin() {
        List<OrderModel> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT o.order_id, o.mechanic_id, o.customer_id, c.phone, c.address, o.price "
                    + "FROM orders o "
                    + "JOIN customers c ON o.customer_id = c.customer_id "
                    + "WHERE o.status = 'completed'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderModel order = new OrderModel();
                order.setOrderId(rs.getInt("order_id"));
                order.setMechanicId(rs.getInt("mechanic_id"));
                order.setCustomerId(rs.getInt("customer_id"));
                order.setPhone(rs.getString("phone"));
                order.setAddress(rs.getString("address"));
                order.setPrice(rs.getDouble("price"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public List<OrderModel> getCompletedOrdersByCustomer(int customerId) {
        List<OrderModel> orders = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT o.order_id, m.name AS mechanic_name, o.problem_description, "
                    + "o.status, o.price, o.order_date "
                    + "FROM orders o "
                    + "JOIN mechanics m ON o.mechanic_id = m.mechanic_id "
                    + "WHERE o.customer_id = ? AND o.status = 'completed'";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                OrderModel order = new OrderModel();
                order.setOrderId(rs.getInt("order_id"));
                order.setMechanicName(rs.getString("mechanic_name"));
                order.setProblemDescription(rs.getString("problem_description"));
                order.setStatus(rs.getString("status"));
                order.setPrice(rs.getDouble("price"));
                order.setOrderDate(rs.getTimestamp("order_date"));

                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }

    public boolean cancelOrder(int orderId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "DELETE FROM orders WHERE order_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, orderId);
            int rowDeleted = stmt.executeUpdate();

            return rowDeleted > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
