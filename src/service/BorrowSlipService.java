/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import dao.BorrowSlipDAO;
import dao.BorrowStockDAO;
import java.util.List;
import java.util.ArrayList;
import DB.db;
import Model.BorrowItemInput;
import Model.BorrowItem;
import java.util.Map;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import Model.BorrowSlip;


/**
 *
 * @author lqanh
 */
public class BorrowSlipService {
    private final BorrowSlipDAO slipDAO = new BorrowSlipDAO();
    private final BorrowStockDAO stockDAO = new BorrowStockDAO();
    
    public int createSlip(int userId, List<BorrowItemInput> requestItems, int dueDays) throws Exception{
        if(requestItems == null || requestItems.isEmpty()) throw new IllegalArgumentException("EMTY_ITEMS");
        if (dueDays <= 0) throw new IllegalArgumentException("DUE_DAYS_INVALID");
        try(Connection cnn = db.getConnection()){
            cnn.setAutoCommit(false);
            try{
                Map<Integer, Integer> need = new HashMap<>();
                //gom các sách mà user cần vào 1 dictionary
                for(BorrowItemInput in : requestItems){
                    if(in.qty <=0) throw new IllegalArgumentException("QTY_INVALID");
                    need.merge(in.bookId, in.qty, Integer::sum);
                }
                //xét id và qty các sách có trong dictionary đó
                for(var e : need.entrySet()){
                    int bookId = e.getKey(), want = e.getValue();
                    Integer avail = stockDAO.selectAvailableForUpdate(cnn, bookId);
                    if(avail==null) throw new SQLException("BOOK_NOT_FOUND:" + bookId);
                    if(avail < want) throw new SQLException("OUT_OF_STOCK:" + bookId);
                }
                for(var e : need.entrySet()){
                    stockDAO.decreaseAvailable(cnn, e.getKey(), e.getValue());
                }
                // tạo phiếu
                Timestamp dueAt =Timestamp.valueOf(LocalDateTime.now().plusDays(dueDays));
                int slipId = slipDAO.insertSlip(cnn, userId, dueAt);
                List<BorrowItem> items = new ArrayList<>();
                for(var e : need.entrySet()){
                    BorrowItem it = new BorrowItem();
                    it.slipId = slipId;
                    it.bookId = e.getKey();
                    it.qty = e.getValue();
                    it.returnQty =0;
                    items.add(it);
                    
                }
                slipDAO.insertItems(cnn, slipId, items);
                System.out.println("Done");
                cnn.commit();
                System.out.println("Done2");
                return slipId;
            }catch(Exception e){
                cnn.rollback();
                throw e;
            }finally{
                cnn.setAutoCommit(true);
            }
        }
    }
    
    public BorrowSlip getSlipDetails(int slipId) throws Exception{
        return slipDAO.getSlipDetails(slipId, null);
    }
    
    public void returnBooks(int slipId, List<int[]> items) throws Exception{
        if(items == null || items.isEmpty()) throw new IllegalArgumentException("EMPTY_RETURN");
        try(Connection cn = db.getConnection()){
            cn.setAutoCommit(false);
            try{
                for(int[] pair : items){
                    int bookId = pair[0], qty = pair[1];
                    if(qty<0) throw new IllegalArgumentException("QTY_INVALID");
                    slipDAO.increaseReturnQty(cn, slipId, bookId, qty);
                    stockDAO.increaseAvailable(cn, bookId, qty);
                }
                if(slipDAO.isSlipFullyReturned(cn, slipId)){
                    slipDAO.updateSlipStatus(cn, slipId, "RETURNED");
                }
                cn.commit();
            }catch(Exception ex){
                cn.rollback();
                throw ex;
            }
            
        }
    }
}
