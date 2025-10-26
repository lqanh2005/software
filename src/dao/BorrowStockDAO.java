/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
/**
 *
 * @author lqanh
 */
public class BorrowStockDAO {
    public int selectAvailableForUpdate(Connection cnn, int bookId) throws SQLException{
        String sql = "SELECT available FROM books WHERE id=? FOR UPDATE";
        try(PreparedStatement ps = cnn.prepareStatement(sql)){
            ps.setInt(1, bookId);
            try(ResultSet rs = ps.executeQuery()){
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }
    public void decreaseAvailable(Connection cnn ,int bookId, int by) throws SQLException{
        String sql = "UPDATE books SET available = available - ? WHERE id=? AND available >= ?";
        try(PreparedStatement ps = cnn.prepareStatement(sql)){
            ps.setInt(1, by);
            ps.setInt(2, bookId);
            ps.setInt(3, by);
            int u = ps.executeUpdate();
            if(u == 0) throw new SQLException("OUT_OF_STOCK:" + bookId);
        }
    }
    public  void increaseAvailable(Connection cnn, int bookId, int by) throws SQLException{
        String sql = "UPDATE books SET available = available + ? WHERE id=?";
        try(PreparedStatement ps = cnn.prepareStatement(sql)){
            ps.setInt(1, by);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        }
    }
}
