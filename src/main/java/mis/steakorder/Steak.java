/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package mis.steakorder;

/**
 *
 * @author Rou
 */
public class Steak {

    private String name;        // 名稱
    private int price;          // 價格（元）
    private String imageFile;   // 圖片檔名
    private String category;    // 分類（例如：牛排、其他排餐）

    // 建構子：建立排餐時要提供的資料
    public Steak(String name, int price, String imageFile, String category) {
        this.name = name;
        this.price = price;
        this.imageFile = imageFile;
        this.category = category;
    }

    public String getName() { return name; }
    public int getPrice() { return price; }
    public String getImageFile() { return imageFile; }
    public String getCategory() { return category; }
}
