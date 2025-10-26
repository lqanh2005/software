/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lqanh
 */
public class BorrowItemInput {
    public int bookId;
    public int qty;
    public BorrowItemInput(int bookId, int qty){
        this.bookId = bookId;
        this.qty = qty;
    }
}
