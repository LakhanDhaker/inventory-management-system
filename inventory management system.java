package com.ebit;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Scanner;

 public class Javaproject {
    static String DB_URL = "jdbc:mysql://localhost:3306/IMS";
    static String USER = "root";
    static String PASS = "2005";
    static Connection conn = null;
    static Scanner sc = new Scanner(System.in); 

    public static void main(String... k) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("Connected to the database successfully!");

            int choice;
            do {
                System.out.println("\n Inventory Management System ");
                System.out.println("1. Add New Product");
                System.out.println("2. View All Products");
                System.out.println("3. Update Product Quantity");
                System.out.println("4. Insert Sale");
                System.out.println("5. View Sale Details");
                System.out.println("6. View Stock");
                System.out.println("7. View Profit Details");
                System.out.println("8. Exit");
                System.out.print("Enter Your Choice: ");

                while (!sc.hasNextInt()) {
                    System.out.println("Invalid input. Please enter a number between 1 and 8.");
                    sc.next();
                    System.out.print("Enter Your Choice: ");
                }
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1:
                        addProduct();
                        break;
                    case 2:
                        viewProducts();
                        break;
                    case 3:
                        updateQuantity();
                        break;
                    case 4:
                        insertSale();
                        break;
                    case 5:
                        viewSales();
                        break;
                    case 6:
                        viewStock();
                        break;
                    case 7:
                        viewProfit();
                        break;
                    case 8:
                        System.out.println("Exiting Inventory Management System. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid Choice. Please enter a number between 1 and 8.");
                }
            } while (choice != 8);

        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                    System.out.println("Database connection closed.");
                }
            } catch (Exception se) {
                System.out.println("Error closing connection: " + se.getMessage());
                se.printStackTrace();
            }
            sc.close();
        }
    }

    static void addProduct() throws Exception {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Purchase Price: ");
        int pp = sc.nextInt();
        System.out.print("Enter Sale Price: ");
        double sp = sc.nextDouble();
        System.out.print("Enter Quantity: ");
        int qty = sc.nextInt();
        sc.nextLine();

        String sql = "INSERT INTO product (productid, productname, purchaseprice, saleprice, productqty) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, pp);
            ps.setDouble(4, sp);
            ps.setInt(5, qty);
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Product added successfully!");
            } else {
                System.out.println("Failed to add product.");
            }
        }
    }

    static void viewProducts() throws Exception {
        String sql = "SELECT productid, productname, purchaseprice, saleprice, productqty FROM product";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n All Products ");
            System.out.printf("%-10s %-20s %-15s %-15s %-10s\n", "ID", "Name", "Purchase Price", "Sale Price", "Quantity");
           
            while (rs.next()) {
                System.out.printf("%-10d %-20s %-15d %-15.2f %-10d\n",
                        rs.getInt("productid"),
                        rs.getString("productname"),
                        rs.getInt("purchaseprice"),
                        rs.getDouble("saleprice"),
                        rs.getInt("productqty"));
            }
           
        }
    }

    static void updateQuantity() throws Exception {
        System.out.print("Enter Product ID to update quantity: ");
        int id = sc.nextInt();
        System.out.print("Enter Quantity to add (use negative for removal): ");
        int qty = sc.nextInt();
        sc.nextLine();

        String sql = "UPDATE product SET productqty = productqty + ? WHERE productid = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, id);

            int r = ps.executeUpdate();
            if (r > 0) {
                System.out.println("Product quantity updated successfully!");
            } else {
                System.out.println("Product not found or quantity not updated.");
            }
        }
    }

    static void insertSale() throws Exception {
        System.out.print("Enter Sale ID: ");
        int saleId = sc.nextInt();
        System.out.print("Enter Product ID sold: ");
        int productId = sc.nextInt();
        System.out.print("Enter Quantity sold: ");
        int quantitySold = sc.nextInt();
        sc.nextLine();

        LocalDate saleDate = LocalDate.now();

        String getProductSql = "SELECT productqty, saleprice, purchaseprice FROM product WHERE productid = ?";
        int currentQty = 0;
        double salePrice = 0.0;
        double purchasePrice = 0.0;

        try (PreparedStatement psGet = conn.prepareStatement(getProductSql)) {
            psGet.setInt(1, productId);
            try (ResultSet rs = psGet.executeQuery()) {
                if (rs.next()) {
                    currentQty = rs.getInt("productqty");
                    salePrice = rs.getDouble("saleprice");
                    purchasePrice = rs.getDouble("purchaseprice");
                } else {
                    System.out.println("Product with ID " + productId + " not found.");
                    return;
                }
            }
        }

        if (currentQty < quantitySold) {
            System.out.println("Not enough stock. Available quantity: " + currentQty);
            return;
        }

        double totalAmount = quantitySold * salePrice;
        double profitPerItem = salePrice - purchasePrice;
        double totalProfit = quantitySold * profitPerItem;

        String insertSaleSql = "INSERT INTO sales (saleid, productid, quantitysold, saledate, totalamount, totalprofit) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement psInsertSale = conn.prepareStatement(insertSaleSql)) {
            psInsertSale.setInt(1, saleId);
            psInsertSale.setInt(2, productId);
            psInsertSale.setInt(3, quantitySold);
            psInsertSale.setString(4, saleDate.toString());
            psInsertSale.setDouble(5, totalAmount);
            psInsertSale.setDouble(6, totalProfit);

            int rowsAffected = psInsertSale.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Sale recorded successfully!");

                String updateProductQtySql = "UPDATE product SET productqty = productqty - ? WHERE productid = ?";
                try (PreparedStatement psUpdateQty = conn.prepareStatement(updateProductQtySql)) {
                    psUpdateQty.setInt(1, quantitySold);
                    psUpdateQty.setInt(2, productId);
                    psUpdateQty.executeUpdate();
                    System.out.println("Product quantity updated in stock.");
                }
            } else {
                System.out.println("Failed to record sale.");
            }
        }
    }

    static void viewSales() throws Exception {
        String sql = "SELECT saleid, productid, quantitysold, saledate, totalamount, totalprofit FROM sales";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\nAll Sales Details ");
            System.out.printf("%-10s %-12s %-15s %-12s %-15s %-12s\n", "Sale ID", "Product ID", "Quantity Sold", "Sale Date", "Total Amount", "Total Profit");
          
            while (rs.next()) {
                System.out.printf("%-10d %-12d %-15d %-12s %-15.2f %-12.2f\n",
                        rs.getInt("saleid"),
                        rs.getInt("productid"),
                        rs.getInt("quantitysold"),
                        rs.getString("saledate"),
                        rs.getDouble("totalamount"),
                        rs.getDouble("totalprofit"));
            }
           
        }
    }

    static void viewStock() throws Exception {
        String sql = "SELECT productid, productname, productqty FROM product ORDER BY productname";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n Current Stock Levels ");
            System.out.printf("%-10s %-30s %-10s\n", "Product ID", "Product Name", "Quantity");
           
            while (rs.next()) {
                System.out.printf("%-10d %-30s %-10d\n",
                        rs.getInt("productid"),
                        rs.getString("productname"),
                        rs.getInt("productqty"));
            }
           
        }
    }

    static void viewProfit() throws Exception {
        String sqlTotalProfit = "SELECT SUM(totalprofit) AS overall_profit FROM sales";
        double overallProfit = 0.0;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sqlTotalProfit)) {
            if (rs.next()) {
                overallProfit = rs.getDouble("overall_profit");
            }
        }

        System.out.println("\n Profit Details ");
        System.out.printf("Overall Profit from Sales: %.2f\n", overallProfit);
      

        String sqlProfitPerProduct = "SELECT p.productname, SUM(s.totalprofit) AS product_profit " +
                                     "FROM sales s JOIN product p ON s.productid = p.productid " +
                                     "GROUP BY p.productname ORDER BY product_profit DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sqlProfitPerProduct)) {
            System.out.println("\n Profit Per Product ");
            System.out.printf("%-30s %-15s\n", "Product Name", "Profit");
           
            while (rs.next()) {
                System.out.printf("%-30s %-15.2f\n",
                        rs.getString("productname"),
                        rs.getDouble("product_profit"));
            }
          
        }
    }
}