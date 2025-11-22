package com.inventory.UI;

import com.inventory.DTO.UserDTO;
import com.inventory.Database.ConnectionFactory;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.awt.image.BufferedImage;

public class OrderNow extends javax.swing.JFrame {

    private String username;
    private String userType;
    private UserDTO userDTO;
    private Map<String, Integer> cart = new HashMap<>();
    private Map<String, Double> productPrices = new HashMap<>();
    private Map<String, Integer> productStock = new HashMap<>();
    private JPanel productsPanel;
    private double totalAmount = 0.0;
    private int cartItemCount = 0;
    private JButton cartButton;

    public OrderNow(String username, String userType, UserDTO userDTO) {
        this.username = username;
        this.userType = userType;
        this.userDTO = userDTO;
        initComponents();
        setTitle("Order Now - " + username);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        loadProducts();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(70, 130, 180));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel headerLabel = new JLabel("ORDER PRODUCTS", SwingConstants.CENTER);
        headerLabel.setFont(new Font("Arial", Font.BOLD, 24));
        headerLabel.setForeground(Color.WHITE);
        headerPanel.add(headerLabel, BorderLayout.CENTER);

        // Cart button
        // Right-side buttons panel (for layout)
        JPanel rightButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightButtonsPanel.setOpaque(false);

// Back to Dashboard button
        JButton backButton = new JButton("Back to Dashboard");
        backButton.setFont(new Font("Arial", Font.PLAIN, 16));
        backButton.setBackground(new Color(100, 149, 237));
        backButton.setForeground(Color.WHITE);
        backButton.addActionListener(e -> {
            new UserDashboard(username, userType, userDTO).setVisible(true);
            dispose(); // Close current window
        });

// Cart button
        cartButton = new JButton("Cart (0)");
        cartButton.setFont(new Font("Arial", Font.PLAIN, 16));
        cartButton.setBackground(new Color(255, 215, 0));
        cartButton.addActionListener(e -> showCartPopup());

// Add both buttons to the right panel
        rightButtonsPanel.add(backButton);
        rightButtonsPanel.add(cartButton);

// Add right panel to header
        headerPanel.add(rightButtonsPanel, BorderLayout.EAST);

        // Products panel
        productsPanel = new JPanel(new GridLayout(0, 4, 15, 15));
        productsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        productsPanel.setBackground(new Color(240, 240, 240));

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(productsPanel), BorderLayout.CENTER);

        add(mainPanel);
    }

    private void loadProducts() {
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/inventory", "root", "")) {
            String productQuery = "SELECT productcode, productname, costprice FROM products";
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(productQuery);

            productsPanel.removeAll();

            Map<String, Integer> stockMap = new HashMap<>();
            String stockQuery = "SELECT productcode, quantity FROM currentstock";
            Statement stockStmt = connection.createStatement();
            ResultSet stockRs = stockStmt.executeQuery(stockQuery);

            while (stockRs.next()) {
                stockMap.put(stockRs.getString("productcode"), stockRs.getInt("quantity"));
            }
            stockRs.close();
            stockStmt.close();

            while (rs.next()) {
                String productCode = rs.getString("productcode");
                String productName = rs.getString("productname");
                double price = rs.getDouble("costprice");
                int stock = stockMap.getOrDefault(productCode, 0);

                this.productPrices.put(productCode, price);
                this.productStock.put(productCode, stock);

                JPanel productPanel = createProductPanel(productCode, productName, price, stock);
                this.productsPanel.add(productPanel);
            }

            productsPanel.revalidate();
            productsPanel.repaint();

            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading product data: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createProductPanel(String productCode, String productName, double price, int stock) {
        JPanel productPanel = new JPanel();
        productPanel.setLayout(new BoxLayout(productPanel, BoxLayout.Y_AXIS));
        productPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        productPanel.setBackground(Color.WHITE);

        // Product Name
        JLabel nameLabel = new JLabel(productName, SwingConstants.CENTER);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        productPanel.add(nameLabel);

        // Image
        JLabel imageLabel = new JLabel(new ImageIcon(createProductImage(productName, stock)));
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        productPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        productPanel.add(imageLabel);

        // Price
        JLabel priceLabel = new JLabel(String.format("Rs.%.2f", price), SwingConstants.CENTER);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 18));
        priceLabel.setForeground(new Color(0, 100, 0));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        productPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        productPanel.add(priceLabel);

        // Add to Cart Button
        JButton addButton = new JButton("Add to Cart");
        addButton.setFont(new Font("Arial", Font.PLAIN, 14));
        addButton.setBackground(new Color(70, 130, 180));
        addButton.setForeground(Color.WHITE);
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButton.addActionListener(new AddToCartListener(productCode, productName, price));
        productPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        productPanel.add(addButton);

        return productPanel;
    }

    private BufferedImage createProductImage(String productName, int stock) {
        BufferedImage image = new BufferedImage(150, 150, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // Background
        g2d.setColor(new Color(240, 240, 240));
        g2d.fillRect(0, 0, 150, 150);

        // Try to load product image
        String imagePath = getImagePath(productName);
        try {
            InputStream imgStream = getClass().getResourceAsStream(imagePath);
            if (imgStream != null) {
                BufferedImage productImage = ImageIO.read(imgStream);
                g2d.drawImage(productImage, 25, 10, 100, 100, null);
            } else {
                drawFallbackIcon(g2d);
            }
        } catch (IOException e) {
            e.printStackTrace();
            drawFallbackIcon(g2d);
        }

        // Stock information
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.setColor(stock > 10 ? new Color(0, 150, 0) : stock > 0 ? new Color(200, 150, 0) : Color.RED);
        String stockText = "Stock: " + stock;
        g2d.drawString(stockText, 75 - g2d.getFontMetrics().stringWidth(stockText)/2, 140);

        g2d.dispose();
        return image;
    }

    private String getImagePath(String productName) {
        String lowerName = productName.toLowerCase();
        switch (lowerName) {
            case "motherboard": return "/com/inventory/UI/assets/prod1.jpg";
            case "ram": return "/com/inventory/UI/assets/prod2.jpg";
            case "harddrive": return "/com/inventory/UI/assets/prod3.jpg";
            case "processor": return "/com/inventory/UI/assets/prod4.jpg";
            case "ssd": return "/com/inventory/UI/assets/prod5.jpg";
            case "bios": return "/com/inventory/UI/assets/prod6.jpg";
            case "usb port": return "/com/inventory/UI/assets/prod7.jpg";
            case "audio jack": return "/com/inventory/UI/assets/prod8.jpg";
            case "hdmi cable": return "/com/inventory/UI/assets/prod9.jpg";
            case "battery": return "/com/inventory/UI/assets/prod10.jpg";
            case "coolingfan": return "/com/inventory/UI/assets/prod11.jpg";
            case "ethernetport": return "/com/inventory/UI/assets/prod12.jpg";
            case "laptop chassis": return "/com/inventory/UI/assets/prod13.jpg";
            case "hinges": return "/com/inventory/UI/assets/prod14.jpg";
            case "fingerprint sensor": return "/com/inventory/UI/assets/prod16.jpg";
            case "rubber feet": return "/com/inventory/UI/assets/prod15.jpg";
            default: return "";
        }
    }

    private void drawFallbackIcon(Graphics2D g2d) {
        g2d.setColor(new Color(200, 220, 255));
        g2d.fillOval(25, 10, 100, 100);
        g2d.setFont(new Font("Arial", Font.PLAIN, 48));
        g2d.setColor(Color.BLUE);
        g2d.drawString("📦", 60, 75);
    }

    private class AddToCartListener implements ActionListener {
        private String productCode;
        private String productName;
        private double price;

        public AddToCartListener(String productCode, String productName, double price) {
            this.productCode = productCode;
            this.productName = productName;
            this.price = price;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            int currentStock = productStock.get(productCode);
            if (currentStock <= 0) {
                JOptionPane.showMessageDialog(OrderNow.this,
                        "Sorry, " + productName + " is out of stock!",
                        "Out of Stock", JOptionPane.WARNING_MESSAGE);
                return;
            }

            cart.put(productCode, cart.getOrDefault(productCode, 0) + 1);
            productStock.put(productCode, currentStock - 1);
            cartItemCount++;
            cartButton.setText("Cart (" + cartItemCount + ")");
        }
    }

    private void showCartPopup() {
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea cartDetailsArea = new JTextArea(10, 30);
        cartDetailsArea.setEditable(false);
        cartDetailsArea.setFont(new Font("Arial", Font.PLAIN, 14));

        StringBuilder cartDetails = new StringBuilder("Your Shopping Cart:\n\n");
        double totalAmount = 0.0;

        for (String productCode : cart.keySet()) {
            String productName = getProductName(productCode);
            int quantity = cart.get(productCode);
            double price = productPrices.get(productCode);
            double totalPrice = price * quantity;
            totalAmount += totalPrice;

            cartDetails.append(String.format("%-20s %3d x Rs. %-6.2f = Rs. %.2f\n",
                    productName, quantity, price, totalPrice));
        }

        cartDetails.append("\nTotal: Rs.").append(String.format("%.2f", totalAmount));
        cartDetailsArea.setText(cartDetails.toString());

        cartPanel.add(new JScrollPane(cartDetailsArea), BorderLayout.CENTER);

        int option = JOptionPane.showConfirmDialog(this, cartPanel,
                "Your Cart", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (option == JOptionPane.OK_OPTION) {
            JOptionPane.showMessageDialog(this, "Order Placed Successfully!\nTotal Amount: Rs." +
                    String.format("%.2f", totalAmount), "Order Confirmation", JOptionPane.INFORMATION_MESSAGE);
            updateStockAfterOrder();
            loadProducts();
            cart.clear();
            cartItemCount = 0;
            cartButton.setText("Cart (0)");
        }
    }

    private void updateStockAfterOrder() {
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/inventory", "root", "")) {
            String updateStockQuery = "UPDATE currentstock SET quantity = ? WHERE productCode = ?";
            try (PreparedStatement ps = connection.prepareStatement(updateStockQuery)) {
                for (String productCode : cart.keySet()) {
                    int newStock = productStock.get(productCode);
                    ps.setInt(1, newStock);
                    ps.setString(2, productCode);
                    ps.executeUpdate();
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating stock after order: " +
                    ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getProductName(String productCode) {
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/inventory", "root", "")) {
            String query = "SELECT productname FROM products WHERE productcode = ?";
            try (PreparedStatement ps = connection.prepareStatement(query)) {
                ps.setString(1, productCode);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getString("productname");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown Product";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UserDTO sampleUser = new UserDTO();
            OrderNow orderNow = new OrderNow("testuser", "EMPLOYEE", sampleUser);
            orderNow.setVisible(true);
        });
    }
}