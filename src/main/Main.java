package main;

import config.Config;
import java.util.*;

public class Main {

    // ====== VIEW METHODS ======

    public static void viewProducts() {
        String query = "SELECT p_id, p_name, p_desc, p_price, p_stock, sup_name " +
                "FROM tbl_product JOIN tbl_supplier ON tbl_product.sup_id = tbl_supplier.sup_id";
        String[] headers = {"ID", "Name", "Description", "Price", "Stock", "Supplier"};
        String[] columns = {"p_id", "p_name", "p_desc", "p_price", "p_stock", "sup_name"};
        new Config().viewRecords(query, headers, columns);
    }

    public static void viewSuppliers() {
        String query = "SELECT * FROM tbl_supplier";
        String[] headers = {"Supplier ID", "Name", "Contact"};
        String[] columns = {"sup_id", "sup_name", "sup_contact"};
        new Config().viewRecords(query, headers, columns);
    }

    public static void viewUsers() {
        String query = "SELECT * FROM tbl_users";
        String[] headers = {"ID", "Name", "Email", "Type", "Status"};
        String[] columns = {"u_id", "u_name", "u_email", "u_type", "u_status"};
        new Config().viewRecords(query, headers, columns);
    }

    // ====== ADD METHODS ======

    public static void addProduct(Config con, Scanner sc) {
        System.out.print("Enter Product Name: ");
        String name = sc.next();
        System.out.print("Enter Description: ");
        String desc = sc.next();
        System.out.print("Enter Price: ");
        double price = sc.nextDouble();
        System.out.print("Enter Stock: ");
        int stock = sc.nextInt();

        viewSuppliers();
        System.out.print("Enter Supplier ID: ");
        int supId = sc.nextInt();

        String sql = "INSERT INTO tbl_product(p_name, p_desc, p_price, p_stock, sup_id) VALUES (?, ?, ?, ?, ?)";
        con.addRecord(sql, name, desc, price, stock, supId);
    }

    public static void addSupplier(Config con, Scanner sc) {
        System.out.print("Enter Supplier Name: ");
        String name = sc.next();
        System.out.print("Enter Contact Info: ");
        String contact = sc.next();

        String sql = "INSERT INTO tbl_supplier(sup_name, sup_contact) VALUES (?, ?)";
        con.addRecord(sql, name, contact);
    }

    // ====== MAIN ======

    public static void main(String[] args) {
        Config con = new Config();
        con.connectDB();
        Scanner sc = new Scanner(System.in);

        int choice;
        char cont;

        do {
            System.out.println("\n===== MEDSHOP MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter email: ");
                    String email = sc.next();
                    System.out.print("Enter password: ");
                    String pass = sc.next();

                    String qry = "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> result = con.fetchRecords(qry, email, pass);

                    if (result.isEmpty()) {
                        System.out.println("Invalid credentials!");
                        break;
                    }

                    Map<String, Object> user = result.get(0);
                    String status = user.get("u_status").toString();
                    String type = user.get("u_type").toString();

                    if (status.equalsIgnoreCase("Pending")) {
                        System.out.println("Account pending approval. Please wait for admin verification.");
                        break;
                    }

                    System.out.println("Login successful!");

                    if (type.equalsIgnoreCase("Admin")) {
                        adminDashboard(con, sc);
                    } else {
                        customerDashboard(con, sc, (int) user.get("u_id"));
                    }
                    break;

                case 2:
                    System.out.print("Enter name: ");
                    String name = sc.next();
                    System.out.print("Enter email: ");
                    email = sc.next();

                    // Check if email exists
                    while (true) {
                        String checkQry = "SELECT * FROM tbl_users WHERE u_email = ?";
                        List<Map<String, Object>> exists = con.fetchRecords(checkQry, email);
                        if (exists.isEmpty()) break;
                        System.out.print("Email already exists! Enter a different one: ");
                        email = sc.next();
                    }

                    System.out.print("Enter password: ");
                    pass = sc.next();

                    System.out.print("Enter user type (1 - Admin / 2 - Customer): ");
                    int t = sc.nextInt();
                    String uType = (t == 1) ? "Admin" : "Customer";

                    String sql = "INSERT INTO tbl_users(u_name, u_email, u_type, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    con.addRecord(sql, name, email, uType, "Pending", pass);
                    System.out.println("Registration successful! Await admin approval.");
                    break;

                case 3:
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("Do you want to continue? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        System.out.println("Thank you! Program ended.");
    }

    // ====== DASHBOARDS ======

    public static void adminDashboard(Config con, Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== ADMIN DASHBOARD =====");
            System.out.println("1. View Users");
            System.out.println("2. Approve User");
            System.out.println("3. View Products");
            System.out.println("4. Add Product");
            System.out.println("5. View Suppliers");
            System.out.println("6. Add Supplier");
            System.out.println("7. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewUsers();
                    break;
                case 2:
                    viewUsers();
                    System.out.print("Enter user ID to approve: ");
                    int uid = sc.nextInt();
                    con.updateRecord("UPDATE tbl_users SET u_status = ? WHERE u_id = ?", "Approved", uid);
                    break;
                case 3:
                    viewProducts();
                    break;
                case 4:
                    addProduct(con, sc);
                    break;
                case 5:
                    viewSuppliers();
                    break;
                case 6:
                    addSupplier(con, sc);
                    break;
                case 7:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (true);
    }

    public static void customerDashboard(Config con, Scanner sc, int userId) {
        int choice;
        do {
            System.out.println("\n===== CUSTOMER DASHBOARD =====");
            System.out.println("1. View Products");
            System.out.println("2. Add to Cart");
            System.out.println("3. View Cart");
            System.out.println("4. Place Order");
            System.out.println("5. Logout");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    viewProducts();
                    break;
                case 2:
                    viewProducts();
                    System.out.print("Enter Product ID to add to cart: ");
                    int pid = sc.nextInt();
                    System.out.print("Enter quantity: ");
                    int qty = sc.nextInt();
                    con.addRecord("INSERT INTO tbl_cart_item(u_id, p_id, quantity) VALUES (?, ?, ?)", userId, pid, qty);
                    System.out.println("Item added to cart!");
                    break;
                case 3:
                    String qry = "SELECT ci_id, p_name, quantity, (quantity * p_price) AS subtotal " +
                                 "FROM tbl_cart_item JOIN tbl_product ON tbl_cart_item.p_id = tbl_product.p_id WHERE u_id = ?";
                    String[] headers = {"Cart ID", "Product", "Quantity", "Subtotal"};
                    String[] cols = {"ci_id", "p_name", "quantity", "subtotal"};
                    con.viewRecords(qry, headers, cols);
                    break;
                case 4:
                    System.out.println("Placing order...");
                    // Order processing logic can go here
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (true);
    }
}
