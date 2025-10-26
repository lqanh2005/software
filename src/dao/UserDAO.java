/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import DB.db;
import Model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author lqanh
 */
public class UserDAO {
    public boolean existByEmail(String email) throws SQLException {
        String sql = "SELECT 4 FROM users WHERE email = ?";
        try (Connection cn = db.getConnection(); 
                PreparedStatement ps = cn.prepareStatement(sql)){
            ps.setString(1, email);
            try(ResultSet rs = ps.executeQuery()) { return rs.next();}
        }
    }
    
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection cn = db.getConnection(); 
                PreparedStatement ps = cn.prepareStatement(sql)){
            ps.setString(1, email);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()) return map(rs);
                return null;
            }
        }
    }
    
    public int register(User u) throws SQLException {
        String sql = "INSERT INTO users(username, password, full_name, email, phone, role_id, status) VALUES(?,?,?,?,?,?,'ACTIVE')";
        try (Connection cn = db.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))  {
            ps.setString(1, u.username);
            ps.setString(2, u.password);  // hash trước khi register
            ps.setString(3, u.fullName);
            ps.setString(4, u.email);
            ps.setString(5, u.phone);
            ps.setInt(6, u.roleId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return 0;
        }
    }
    

    private User map(ResultSet rs) throws SQLException{
        User u = new User();
        u.id = rs.getLong("id");
        u.email = rs.getString("email");
        u.password = rs.getString("password");
        u.username = rs.getString("username");
        u.roleId = rs.getInt("role_id");
        u.status = rs.getString("status");
        return u;
    }
}
