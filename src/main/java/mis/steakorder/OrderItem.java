/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package mis.steakorder;

/**
 *
 * @author Rou
 */
public class OrderItem {

    private Steak steak;      // 點的是哪一種排餐
    private String doneness;  // 熟度
    private String sauce;     // 醬料
    private String soup;      // 湯品
    private String staple;    // 主食
    private int qty = 1;      // 點了幾份，放進購物車時就是 1 份

    // 建構子：指定排餐與客製化選項
    public OrderItem(Steak steak, String doneness, String sauce, String soup, String staple) {
        this.steak = steak;
        this.doneness = doneness;
        this.sauce = sauce;
        this.soup = soup;
        this.staple = staple;
    }

    public Steak getSteak() { return steak; }
    public String getDoneness() { return doneness; }
    public String getSauce() { return sauce; }
    public String getSoup() { return soup; }
    public String getStaple() { return staple; }

    // 表格會呼叫這些 get 方法取得每一格的資料
    public String getName() {
        return steak.getName() + "(" + doneness + "/" + sauce + "/" + soup + "/" + staple + ")";
    }
    public int getPrice() { return steak.getPrice(); }
    public String getCategory() { return steak.getCategory(); }
    public int getQty() { return qty; }
    public int getSubtotal() { return steak.getPrice() * qty; }   // 小計 = 價格 × 數量

    // 數量加 1
    public void addOne() { qty++; }

    // 數量減 1
    public void minusOne() {
        if (qty > 0) {   // 大於 0 才減，避免變成負數
            qty--;
        }
    }

    public void setQty(int qty) { this.qty = qty; }
}