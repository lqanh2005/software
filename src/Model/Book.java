/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author lqanh
 */
public class Book {
    public int id;
    public String isbn;
    public String title;
    public String author;
    public int year;
    public String category;
    public int available;
    
    public Book(String isbn, String title, String author, int year, String category) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = year;
        this.category = category;
    }
    public Book(int id, String isbn, String title, String author, int publish_year, String category, int available){
        this.id = id;
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = publish_year;
        this.category = category;
        this.available = available;
    }
}
