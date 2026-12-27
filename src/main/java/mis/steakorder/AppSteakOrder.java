/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMain.java to edit this template
 */
package mis.steakorder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.converter.IntegerStringConverter;

/**
 * 牛排店點餐系統（最終完整版）
 * 包含：分類並排菜單、必選項目與漏選提示、try-catch 數字防呆、會員折扣、CSV 存檔
 */
public class AppSteakOrder extends Application {

    // 菜單：每一種排餐是一個 Steak 物件 (名稱、價格、圖片檔名、分類)
    private Steak[] menu = {
        new Steak("板腱牛排", 320, "flatiron.jpeg", "牛排"),
        new Steak("菲力牛排", 450, "filet.jpeg", "牛排"),
        new Steak("骰子牛排", 280, "dicedsteak.jpeg", "牛排"),
        new Steak("雞腿排", 220, "chicken.jpeg", "其他排餐"),
        new Steak("厚切豬排", 240, "porkchop.jpeg", "其他排餐"),
        new Steak("鱈魚排", 290, "cod.jpeg", "其他排餐")
    };

    // 購物車：每一列是一個 OrderItem，內容改變時表格會跟著更新
    private ObservableList<OrderItem> cart = FXCollections.observableArrayList();

    // UI 元件
    private TableView<OrderItem> table = new TableView<>();
    private Label lblTotal = new Label("總金額: $0");
    private CheckBox chkDiscount = new CheckBox("會員折扣 (9折)");
    private Label lblCount = new Label("共 0 份");

    // 客製化必選下拉選單
    private ComboBox<String> cboDoneness = new ComboBox<>();
    private ComboBox<String> cboSauce = new ComboBox<>();
    private ComboBox<String> cboSoup = new ComboBox<>();
    private ComboBox<String> cboStaple = new ComboBox<>();

    @Override
    public void start(Stage primaryStage) {
        HBox root = new HBox(15);
        root.setPadding(new Insets(15));

        // 每個分類一個分頁
        String[] categories = {"牛排", "其他排餐"};
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setMinWidth(520);    // 加寬左側分頁區，讓 3 個按鈕空間充裕
        tabs.setPrefWidth(520);
        for (String category : categories) {
            ScrollPane menuScroll = new ScrollPane(createMenuPane(category));
            menuScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            menuScroll.setFitToWidth(true);   // 讓內部容器自動貼合寬度
            tabs.getTabs().add(new Tab(category, menuScroll));
        }

        // 左邊是菜單，右邊是點餐內容
        root.getChildren().addAll(tabs, createOrderPane());

        Scene scene = new Scene(root, 1110, 660);
        try {
            String css = getClass().getResource("/css/style.css").toString();
            scene.getStylesheets().add(css);
        } catch (Exception e) {
            System.out.println("找不到 CSS 檔案，請確認路徑。");
        }
        primaryStage.setTitle("牛排店點餐系統");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // 左側：牛排菜單，同一分類的三個餐點固定並排在同一列
    private HBox createMenuPane(String category) {
        HBox pane = new HBox(10);          // 元件由左到右並排，間距 10
        pane.setPadding(new Insets(10));   // 四周留白 10

        for (int i = 0; i < menu.length; i++) {
            Steak s = menu[i];
            if (!s.getCategory().equals(category)) {
                continue;
            }

            ImageView imgView = new ImageView();
            try {
                String path = "/images/" + s.getImageFile();
                imgView.setImage(new Image(getClass().getResourceAsStream(path)));
            } catch (Exception e) {
                System.out.println("找不到圖片：" + s.getImageFile());
            }
            imgView.setFitWidth(120);
            imgView.setFitHeight(90);
            imgView.setPreserveRatio(true);

            Button btn = new Button(s.getName() + "  $" + s.getPrice(), imgView);
            btn.setContentDisplay(ContentDisplay.TOP);
            btn.setPrefSize(150, 140);
            btn.getStyleClass().add("btn-drink");
            btn.setOnAction(e -> addToCart(s));
            pane.getChildren().add(btn);
        }
        return pane;
    }

    // 右側：客製化必選項目、點餐表格、總金額與操作按鈕
    private VBox createOrderPane() {
        TableColumn<OrderItem, String> colName = new TableColumn<>("品名");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<OrderItem, Integer> colPrice = new TableColumn<>("價格");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        TableColumn<OrderItem, Integer> colQty = new TableColumn<>("數量");
        colQty.setCellValueFactory(new PropertyValueFactory<>("qty"));
        TableColumn<OrderItem, Integer> colSubtotal = new TableColumn<>("小計");
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        // 分類欄位
        TableColumn<OrderItem, String> colCategory = new TableColumn<>("分類");
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        table.getColumns().add(colCategory);

        // 在表格裡直接修改數量（含 try-catch 防呆）
        table.setEditable(true);
        colQty.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter() {
            @Override
            public Integer fromString(String value) {
                try {
                    return Integer.parseInt(value.trim());
                } catch (NumberFormatException ex) {
                    showMessage("輸入格式錯誤", "數量欄位只能輸入正整數數字！");
                    return null;   // 回傳 null，下面的 onEditCommit 就不會修改原本的數量
                }
            }
        }));
        colQty.setOnEditCommit(e -> {
            Integer value = e.getNewValue();
            if (value != null && value > 0) {
                e.getRowValue().setQty(value);
            } else if (value != null && value <= 0) {
                showMessage("輸入格式錯誤", "數量必須大於 0！");
            }
            updateOrder();
        });

        // 調整欄位寬度，把空間讓給「品名」
        colCategory.setPrefWidth(60);
        colPrice.setPrefWidth(60);
        colQty.setPrefWidth(60);
        colSubtotal.setPrefWidth(65);
        colName.setMinWidth(285);

        table.getColumns().add(colName);
        table.getColumns().add(colPrice);
        table.getColumns().add(colQty);
        table.getColumns().add(colSubtotal);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("還沒有點餐"));
        table.setItems(cart);

        // 修改表格中選取的那一列
        Button btnPlus = new Button("+1");
        Button btnMinus = new Button("-1");
        Button btnDelete = new Button("刪除");
        btnPlus.setOnAction(e -> plusSelected());
        btnMinus.setOnAction(e -> minusSelected());
        btnDelete.setOnAction(e -> deleteSelected());
        HBox editBox = new HBox(10);
        editBox.getChildren().addAll(btnPlus, btnMinus, btnDelete);

        // 處理整張訂單
        Button btnCheckout = new Button("確認結帳");
        Button btnClear = new Button("清除重填");
        btnCheckout.setOnAction(e -> checkout());
        btnClear.setOnAction(e -> resetOrder());
        HBox orderBox = new HBox(10);
        orderBox.getChildren().addAll(btnCheckout, btnClear);

        // 勾選或取消折扣時重新計算
        chkDiscount.setOnAction(e -> updateOrder());

        // 初始化四個客製化下拉選單（預設不選，設為必選）
        cboDoneness.getItems().addAll("五分熟", "七分熟", "全熟");
        cboDoneness.setPromptText("請選擇熟度");

        cboSauce.getItems().addAll("蘑菇醬", "黑胡椒醬", "綜合");
        cboSauce.setPromptText("請選擇醬料");

        cboSoup.getItems().addAll("玉米濃湯", "羅宋湯");
        cboSoup.setPromptText("請選擇湯品");

        cboStaple.getItems().addAll("麵", "飯");
        cboStaple.setPromptText("請選擇主食");

        // 加上 * 號提醒使用者為必選
        HBox optionRow1 = new HBox(15,
                new Label("*熟度:"), cboDoneness,
                new Label("*醬料:"), cboSauce);
        HBox optionRow2 = new HBox(15,
                new Label("*湯品:"), cboSoup,
                new Label("*主食:"), cboStaple);

        // 加入 CSS Class
        btnPlus.getStyleClass().add("btn-qty");
        btnMinus.getStyleClass().add("btn-qty");
        btnDelete.getStyleClass().add("btn-danger");
        btnCheckout.getStyleClass().add("btn-primary");
        btnClear.getStyleClass().add("btn-secondary");
        lblTotal.getStyleClass().add("total");

        VBox pane = new VBox(10);
        pane.setPrefWidth(540);
        pane.getChildren().addAll(optionRow1, optionRow2,
                new Label("點餐內容（先選一列，再按下面的按鈕修改）"),
                table, editBox, chkDiscount, lblCount, lblTotal, orderBox);
        return pane;
    }

    // 按下菜單上的排餐：先檢查必選項目，再決定累加數量或新增一列
    private void addToCart(Steak s) {
        String doneness = cboDoneness.getValue();
        String sauce = cboSauce.getValue();
        String soup = cboSoup.getValue();
        String staple = cboStaple.getValue();

        // 記錄尚未選擇的必選項目
        String missing = "";
        if (doneness == null) {
            missing += "熟度、";
        }
        if (sauce == null) {
            missing += "醬料、";
        }
        if (soup == null) {
            missing += "湯品、";
        }
        if (staple == null) {
            missing += "主食、";
        }

        // 如果有漏選的項目，去掉最後一個頓號後跳出提示
        if (!missing.isEmpty()) {
            missing = missing.substring(0, missing.length() - 1);
            showMessage("選項尚未填寫完整", "請先選擇：" + missing);
            return;
        }

        OrderItem item = findItem(s, doneness, sauce, soup, staple);
        if (item == null) {
            item = new OrderItem(s, doneness, sauce, soup, staple);
            cart.add(item);
        } else {
            item.addOne();
        }
        table.getSelectionModel().select(item);
        updateOrder();
    }

    // 在購物車裡找同一種排餐、且四種客製化選項完全相同的那一列
    private OrderItem findItem(Steak s, String doneness, String sauce, String soup, String staple) {
        for (OrderItem item : cart) {
            if (item.getSteak() == s
                    && item.getDoneness().equals(doneness)
                    && item.getSauce().equals(sauce)
                    && item.getSoup().equals(soup)
                    && item.getStaple().equals(staple)) {
                return item;
            }
        }
        return null;
    }

    // 按下 +1：選取的那一列數量加 1
    private void plusSelected() {
        OrderItem item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            showMessage("還沒有選取排餐", "請先在表格選一列");
            return;
        }
        item.addOne();
        updateOrder();
    }

    // 按下 -1：選取的那一列數量減 1，減到 0 就移除
    private void minusSelected() {
        OrderItem item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            showMessage("還沒有選取排餐", "請先在表格選一列");
            return;
        }
        item.minusOne();
        if (item.getQty() == 0) {
            removeFromCart(item);
        }
        updateOrder();
    }

    // 按下刪除：移除選取的那一列
    private void deleteSelected() {
        OrderItem item = table.getSelectionModel().getSelectedItem();
        if (item == null) {
            showMessage("還沒有選取排餐", "請先在表格選一列");
            return;
        }
        removeFromCart(item);
        updateOrder();
    }

    // 從購物車移除一列
    private void removeFromCart(OrderItem item) {
        cart.remove(item);
        table.getSelectionModel().clearSelection();
    }

    // 計算總金額
    private int getTotal() {
        int total = 0;
        for (OrderItem item : cart) {
            total += item.getSubtotal();
        }
        if (chkDiscount.isSelected()) {
            total = (int) (total * 0.9);
        }
        return total;
    }

    // 更新表格、份數與總金額
    private void updateOrder() {
        table.refresh();
        lblTotal.setText("總金額: $" + getTotal());

        int count = 0;
        for (OrderItem item : cart) {
            count += item.getQty();
        }
        lblCount.setText("共 " + count + " 份");
    }

    // 確認結帳
    private void checkout() {
        if (cart.isEmpty()) {
            showMessage("還沒有點餐", "請先選擇排餐，再按確認結帳");
            return;
        }
        saveOrder();
        showMessage("訂單已送出", "請至櫃台支付 $" + getTotal());
        resetOrder();
    }

    // 清除整張訂單並重置必選下拉選單
    private void resetOrder() {
        cart.clear();
        chkDiscount.setSelected(false);

        cboDoneness.getSelectionModel().clearSelection();
        cboDoneness.setValue(null);
        cboSauce.getSelectionModel().clearSelection();
        cboSauce.setValue(null);
        cboSoup.getSelectionModel().clearSelection();
        cboSoup.setValue(null);
        cboStaple.getSelectionModel().clearSelection();
        cboStaple.setValue(null);

        updateOrder();
    }

    // 把每一列寫到 orders.csv 的最後面
    private void saveOrder() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String time = LocalDateTime.now().format(fmt);
        String record = "";
        for (OrderItem item : cart) {
            record += time + "," + item.getName() + "," + item.getPrice() + ","
                    + item.getQty() + "," + item.getSubtotal() + "\n";
        }
        try {
            Files.writeString(Path.of("orders.csv"), record,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("無法寫入檔案：" + e.getMessage());
        }
    }

    // 顯示訊息視窗
    private void showMessage(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("牛排店點餐系統");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}