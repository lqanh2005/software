/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author lqanh
 */
public class BorrowSlip {
    public int slipId;
    public int userId;
    public String borrowerName;
    public String email;
    public String phone;
    public Timestamp borrowedAt;
    public Timestamp dueAt;
    public String status;
    public List<BorrowItem> items = new ArrayList<>(); 

    
}
