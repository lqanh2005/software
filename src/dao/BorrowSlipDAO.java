/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.Timestamp;
import DB.db;
import Model.BorrowItem;
import Model.BorrowSlip;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 *
 * @author lqanh
 */
public class BorrowSlipDAO {
    
    public int insertSlip(Connection cnn, int userId, Timestamp dueAt) throws SQLException{
        String sql = "INSERT INTO borrow_slips(user_id, due_at, status) VALUE(?, ?, 'BORROWED')";
        try(PreparedStatement ps = cnn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setInt(1, userId);
            ps.setTimestamp(2, dueAt);
            ps.executeUpdate();
            try(ResultSet rs = ps.getGeneratedKeys()){
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
    public void insertItems(Connection cnn, int slipId, List<BorrowItem> items) throws SQLException{
        String sql = "INSERT INTO borrow_items(slip_id, book_id, qty, return_qty) VALUE(?, ?, ?, 0)";
        try(PreparedStatement ps = cnn.prepareStatement(sql)){
            for(BorrowItem it : items){
                ps.setInt(1, slipId);
                ps.setInt(2, it.bookId);
                ps.setInt(3, it.qty);
                ps.addBatch();  //gom lại mà chưa gửi ngay đi
                
            }
            int[] counts = ps.executeBatch();
            System.out.println("Inserted items rows = " + java.util.Arrays.stream(counts).sum());
        }
    }
    public void updateStatus(int slipId, String status) throws SQLException{
        String sql = "UPDATE borrow_slips SET status=? WHERE id=?";
        try(Connection cnn = db.getConnection();
                PreparedStatement ps = cnn.prepareStatement(sql)){
            ps.setString(1, status);
            ps.setInt(2, slipId);
            ps.executeUpdate();
        }
    }
    
    public BorrowSlip getSlipDetails(int slipId, Connection externalCnOrNull) throws SQLException{
        String SQL_HEADER = """
                            SELECT s.id AS slip_id, s.user_id, s.borrowed_at, s.due_at, s.status, u.full_name, u.email, u.phone
                            FROM borrow_slips s 
                            JOIN users u ON u.id = s.user_id 
                            WHERE s.id = ?
                            """;
        String SQL_ITEMS = """
                           SELECT i.book_id, b.isbn, b.title, b.author, i.qty, i.return_qty 
                           FROM borrow_items i 
                           JOIN books b ON b.id = i.book_id 
                           WHERE i.slip_id = ? 
                           ORDER BY b.title
                           """;
        boolean closeAfter = false;
        Connection cn = externalCnOrNull;
        if(cn==null){cn = db.getConnection(); closeAfter = true;}
        try{
            BorrowSlip slip = null;
            try(PreparedStatement ps = cn.prepareStatement(SQL_HEADER)){
                ps.setInt(1, slipId);
                try(ResultSet rs = ps.executeQuery()){
                    if(!rs.next()) return null;
                    slip = new BorrowSlip();
                    slip.slipId = rs.getInt("slip_id");
                    slip.userId = rs.getInt("user_id");
                    slip.borrowedAt = rs.getTimestamp("borrowed_at");
                    slip.dueAt = rs.getTimestamp("due_at");
                    slip.status = rs.getString("status");
                    slip.borrowerName = rs.getString("full_name");
                    slip.email = rs.getString("email");
                    slip.phone = rs.getString("phone");
                    slip.items = new ArrayList<>();
                }
            }
            try(PreparedStatement ps = cn.prepareStatement(SQL_ITEMS)){
                ps.setInt(1, slipId);
                try(ResultSet rs = ps.executeQuery()){
                    while(rs.next()){
                        BorrowItem it = new BorrowItem();
                        it.slipId = slipId;
                        it.bookId = rs.getInt("book_id");
                        it.isbn = rs.getString("isbn");
                        it.title = rs.getString("title");
                        it.author = rs.getString("author");
                        it.qty = rs.getInt("qty");
                        it.returnQty = rs.getInt("return_qty");
                        slip.items.add(it);
                    }
                }
            }
            return slip;
        }finally{
            if(closeAfter) try{cn.close();} catch(Exception ignore){}
        }
    }
    
    public List<BorrowSlip> getAllSlips(){
        List<BorrowSlip> slips = new ArrayList<>();
        String sql = "SELECT id, user_id, status FROM borrow_slips";
        try(Connection conn = db.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery(sql)){
            while(rs.next()){
                BorrowSlip b = new BorrowSlip();
                b.slipId = rs.getInt("id");
                b.userId = rs.getInt("user_id");
                b.status = rs.getString("status");
                slips.add(b);
            }
        }catch(Exception e){
        }
        return slips;
    }
    public void updateSlipStatus(Connection cnn, int slipId, String status) throws SQLException{
        String sql = "UPDATE borrow_slips SET status=? WHERE id=?";
        try(PreparedStatement ps = cnn.prepareStatement(sql)){
            ps.setString(1, status);
            ps.setInt(2, slipId);
            ps.executeUpdate();
        }
    }
    public void increaseReturnQty(Connection cnn, int slipId, int bookId, int add) throws SQLException{
        String sql = "UPDATE borrow_items SET return_qty = return_qty + ? WHERE slip_id=? AND book_id=? AND (return_qty + ?)<=qty";
        try(PreparedStatement ps = cnn.prepareStatement(sql)){
            ps.setInt(1, add);
            ps.setInt(2, slipId);
            ps.setInt(3, bookId);
            ps.setInt(4, add);
            int u = ps.executeUpdate();
            if (u == 0) throw new SQLException("RETURN_EXCEEDS_BORROWED:" + bookId);
        }
    }
    public boolean isSlipFullyReturned(Connection cnn, int slipId) throws SQLException{
        String sql = "SELECT 1 FROM borrow_items WHERE slip_id=? AND return_qty < qty LIMIT 1";
        try(PreparedStatement ps = cnn.prepareStatement(sql)){
            ps.setInt(1, slipId);
            try(ResultSet rs = ps.executeQuery()){ return !rs.next();}
        }
    }
}
