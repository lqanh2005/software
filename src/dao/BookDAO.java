/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import DB.db;
import Model.Book;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author lqanh
 */
public class BookDAO {
    public Book findByIsbn(String isbn) throws SQLException{
        String sql = "SELECT * FROM books where isbn = ?";
        try(Connection cn = db.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)){
            ps.setString(1, isbn);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()) return map(rs);
                return null;
            }
        }
    }
    public Book findById(long id) throws SQLException{
        String sql = "SELECT * FROM books WHERE id = ?";
        try(Connection cn = db.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)){
            ps.setLong(1, id);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()) return map(rs);
                return null;
            }
        }
    }
    public long insert(Book b) throws SQLException{
        String sql = "INSERT INTO books(isbn, title, author, publish_year, category) VALUE (?, ?, ?, ?, ?)";
        try(Connection cn = db.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, b.isbn);
            ps.setString(2, b.title);
            ps.setString(3, b.author);
            ps.setInt(4, b.year);
            ps.setString(5, b.category);
            ps.executeUpdate();
            try(ResultSet rs = ps.getGeneratedKeys()){
                if(rs.next()) return rs.getLong(1);
            }
            return 0;
        }
    }
    public boolean addQuantity (String isbn, int qty) throws SQLException{
        String sql = "UPDATE books SET available = available + ? WHERE isbn = ?";
        try (Connection cn = db.getConnection();
                PreparedStatement ps = cn.prepareStatement(sql)){
            ps.setInt(1, qty);
            ps.setString(2, isbn);
            
            int row = ps.executeUpdate();
            return row>0;
        }
    }
    public List<Book> getAllBook() throws SQLException{
        List<Book> books = new ArrayList<>();
        String sql = "SELECT id, isbn, title, author, publish_year, category, available FROM books";
        try(Connection conn = db.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery(sql)){
            while(rs.next()){
                Book b = new Book(
                        rs.getInt("id"),
                        rs.getString("isbn"), 
                        rs.getString("title"),
                        rs.getString("author"), 
                        rs.getInt("publish_year"), 
                        rs.getString("category"),
                        rs.getInt("available"));
                books.add(b);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return books;
    }
    private Book map(ResultSet rs) throws SQLException {
        var isbn = rs.getString("isbn");
        var title = rs.getString("title");
        var author = rs.getString("author");
        var year = rs.getInt("year");
        var category = rs.getString("category");
        Book b = new Book(isbn, title, author, year, category);
        return b;
    }
}
