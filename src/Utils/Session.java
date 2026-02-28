/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Utils;
/**
 *
 * @author diata
 */
public class Session {

    private static int userId;
    private static String username;
    private static String role;
    private static int mechanicId; 
    private static int customerId;
    private static String phone;
    private static String status;
    private static String addres;

    // Getter dan Setter untuk userId
    public static int getUserId() {
        return userId;
    }

    public static void setUserId(int userId) {
        Session.userId = userId;
    }

    // Getter dan Setter untuk username
    public static String getUsername() {
        return username;
    }

    public static void setUsername(String username) {
        Session.username = username;
    }

    // Getter dan Setter untuk role
    public static String getRole() {
        return role;
    }

    public static void setRole(String role) {
        Session.role = role;
    }

    // Getter dan Setter untuk mechanicId
    public static int getMechanicId() {
        return mechanicId;
    }

    public static void setMechanicId(int mechanicId) {
        Session.mechanicId = mechanicId;
    }
    
    public static int getCustomerId() {
        return customerId;
    }

    public static void setCustomerId(int customerId) {
        Session.customerId = customerId ;
    }

    // Getter dan Setter untuk phone
    public static String getPhone() {
        return phone;
    }

    public static void setPhone(String phone) {
        Session.phone = phone;
    }

    // Getter dan Setter untuk status
    public static String getStatus() {
        return status;
    }

    public static void setStatus(String status) {
        Session.status = status;
    }

    public static void setAddress(String addres) {
        Session.addres = addres;
    }

    public static void clear() {
        userId = 0;
        username = null;
        role = null;
        mechanicId = 0;
        phone = null;
        status = null;
    }

    public static String getAddress() {
       return addres;
    }
}
