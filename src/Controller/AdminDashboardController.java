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
import Model.MechanicModel;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author diata
 */
public class AdminDashboardController {

    public List<MechanicModel> getAvailableMechanics() {
        List<MechanicModel> mechanics = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT mechanic_id, name FROM mechanics WHERE status = 'available'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                MechanicModel mechanic = new MechanicModel();
                mechanic.setMechanicId(rs.getInt("mechanic_id"));
                mechanic.setName(rs.getString("name"));
                mechanics.add(mechanic);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mechanics;
    }

}
