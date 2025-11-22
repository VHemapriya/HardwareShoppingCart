package com.inventory.UI;

import com.inventory.DTO.UserDTO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class UserDashboard extends javax.swing.JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;

    public UserDashboard(String username, String userType, UserDTO userDTO) {
        initComponents(username, userType, userDTO);
        setTitle("User Dashboard - " + username + " (" + userType + ")");
        setSize(1000, 700); // Increased size for better content display
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void initComponents(String username, String userType, UserDTO userDTO) {
        // Main panel with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(215, 245, 250)); // Light background

        // Create navigation bar
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(170, 130, 180)); // Steel blue background
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        // Style for all buttons
        Font btnFont = new Font("Segoe UI", Font.BOLD, 14);

        // Support button
        JButton supportBtn = createMenuButton("Support", new Color(255, 140, 0)); // Orange
        supportBtn.addActionListener(e -> showSupportPanel());
        menuBar.add(supportBtn);

        // About Us button
        JButton aboutBtn = createMenuButton("About Us", new Color(34, 139, 34)); // Forest green
        aboutBtn.addActionListener(e -> showAboutPanel());
        menuBar.add(aboutBtn);

        // Order Now button
        JButton orderBtn = createMenuButton("Order Now", new Color(138, 43, 226)); // Blue violet
        orderBtn.addActionListener(e -> {
            dispose();
            new OrderNow(username, userType, userDTO).setVisible(true);
        });
        menuBar.add(orderBtn);

        // Logout button
        JButton logoutBtn = createMenuButton("Logout", new Color(120, 20, 60)); // Crimson
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });
        menuBar.add(logoutBtn);

        // Create content panels
        JPanel homePanel = createHomePanel(username);
        JPanel supportPanel = createSupportPanel();
        JPanel aboutPanel = createAboutPanel();

        // Add panels to card layout
        contentPanel.add(homePanel, "HOME");
        contentPanel.add(supportPanel, "SUPPORT");
        contentPanel.add(aboutPanel, "ABOUT");

        // Set up main frame
        setJMenuBar(menuBar);
        add(contentPanel);
    }

    private JButton createMenuButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
    private JPanel createAboutPanel() {
        // Main panel with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(230, 240, 255); // Light blue
                Color color2 = new Color(200, 220, 255); // Medium blue
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header with logo and title
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0));
        headerPanel.setOpaque(false);

        // Logo using icon (you can replace with your actual logo)
        JLabel logoLabel = new JLabel("📊", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        logoLabel.setForeground(new Color(0, 76, 153)); // Dark blue

        // Title with subtle shadow effect
        JLabel titleLabel = new JLabel("<html><div style='text-align:center'>"
                + "<span style='font-size:28pt; font-weight:bold; color:#004D99;'>Hardware Management System</span><br>"
                + "<span style='font-size:12pt; color:#666666;'>Smart Store Management Solution</span>"
                + "</div></html>");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        headerPanel.add(logoLabel, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Main content with cards
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // About Us card
        JPanel aboutCard = createModernCard(
                "About Us",
                "Hardware Management System is a comprehensive inventory management solution designed to help organizations efficiently track, manage, and maintain hardware assets. Our system offers real-time monitoring, automated reporting, and seamless integration with your existing infrastructure.",   new Color(0, 102, 204) // Blue
        );

        // Features card with icons
        JPanel featuresCard = createModernCard(
                "Key Features",
                createFeaturesContent(),
                new Color(102, 0, 204) // Purple
        );

        // Team card
        JPanel teamCard = createModernCard(
                "Our Team",
                "Our team consists of industry experts with over 20 years combined experience in inventory management solutions. We're committed to providing the best tools and support for your business needs.",
                new Color(204, 0, 102) // Magenta
        );

        // Contact card
        JPanel contactCard = createModernCard(
                "Contact Information",
                createContactContent(),
                new Color(0, 153, 102) // Teal
        );

        contentPanel.add(aboutCard);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(featuresCard);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(teamCard);
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(contactCard);

        mainPanel.add(new JScrollPane(contentPanel), BorderLayout.CENTER);

        // Footer with copyright and social media
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel copyrightLabel = new JLabel("© 2023 InventoryPro Solutions | All Rights Reserved", SwingConstants.CENTER);
        copyrightLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        copyrightLabel.setForeground(new Color(100, 100, 100));

        // Social media icons (using emoji as placeholders)
        JPanel socialPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        socialPanel.setOpaque(false);
        socialPanel.add(createSocialButton("🌐", "Website"));
        socialPanel.add(createSocialButton("📱", "Mobile App"));
        socialPanel.add(createSocialButton("💼", "LinkedIn"));
        socialPanel.add(createSocialButton("🐦", "Twitter"));
        socialPanel.add(createSocialButton("📸", "Instagram"));

        footerPanel.add(copyrightLabel, BorderLayout.NORTH);
        footerPanel.add(socialPanel, BorderLayout.SOUTH);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createModernCard(String title, String content, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(700, Integer.MAX_VALUE));

        // Title with accent color
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(accentColor);
        card.add(titleLabel, BorderLayout.NORTH);

        // Content
        JTextArea contentArea = new JTextArea(content);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contentArea.setEditable(false);
        contentArea.setOpaque(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setMargin(new Insets(10, 0, 0, 0));
        card.add(contentArea, BorderLayout.CENTER);

        return card;
    }

    private String createFeaturesContent() {
        return "• Real-time hardware inventory tracking\n" +
                "• Multi-user access with role-based permissions\n" +
                "• Asset tagging and categorization\n" +
                "• QR code/barcode scanning for hardware items\n" +
                "• Maintenance scheduling and tracking\n" +
                "• Cloud-based data storage and synchronization\n" +
                "• Customizable alerts for low stock or maintenance due\n" +
                "• Detailed reporting and usage analytics\n" +
                "• API support for integration with procurement and IT systems";
    }


    private String createContactContent() {
        return "📞 Support: +91 912 123-4567 (24/7)\n" +
                "✉️ Email: support.com\n" +
                "🏢 Headquarters: 123 Tech Park Drive, San Francisco, CA\n\n" +
                "Business Hours:\n" +
                "Monday-Friday: 8:00 AM - 6:00 PM PST\n" +
                "Weekends: Emergency support only";
    }

    private JButton createSocialButton(String icon, String tooltip) {
        JButton button = new JButton(icon);
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        button.setToolTipText(tooltip);
        button.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setForeground(new Color(70, 70, 70));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(new Color(0, 102, 204));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(new Color(70, 70, 70));
            }
        });

        return button;
    }
    private JPanel createStyledCard(String title, String content) {
        return createStyledCard(title, content, null);
    }

    private JPanel createStyledCard(String title, String content, String subtitle) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 210), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15))
        );
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(600, Integer.MAX_VALUE));

        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 102, 204)); // Blue color
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(titleLabel);

        // Subtitle (if provided)
        if (subtitle != null) {
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            subtitleLabel.setForeground(Color.GRAY);
            subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(subtitleLabel);
            card.add(Box.createVerticalStrut(5));
        }

        // Separator
        card.add(new JSeparator(JSeparator.HORIZONTAL));
        card.add(Box.createVerticalStrut(10));

        // Content
        JTextArea contentArea = new JTextArea(content);
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contentArea.setEditable(false);
        contentArea.setOpaque(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(contentArea);

        return card;
    }
    private JPanel createHomePanel(String username) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(240, 248, 255)); // Alice blue

        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!");
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(new Color(52, 25, 112));
        panel.add(Box.createVerticalStrut(20));
        panel.add(welcomeLabel);

        JLabel imageLabel = new JLabel();
        imageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(Box.createVerticalStrut(20));
        panel.add(imageLabel);

        // Local image file paths (relative to project folder)
        String[] imagePaths = {
               "D:/hello/src/com/inventory/UI/assets/one.jpg",
               "D:/hello/src/com/inventory/UI/assets/two.jfif",
               "D:/hello/src/com/inventory/UI/assets/three.jfif"
        };

        Timer timer = new Timer(4000, null); // change image every 3 seconds
        final int[] currentIndex = {0};

        timer.addActionListener(e -> {
            try {
                ImageIcon icon = new ImageIcon(imagePaths[currentIndex[0]]);
                Image scaled = icon.getImage().getScaledInstance(900, 500, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaled));
            } catch (Exception ex) {
                imageLabel.setText("Image not found");
                ex.printStackTrace();
            }

            currentIndex[0] = (currentIndex[0] + 1) % imagePaths.length;
        });

        timer.setInitialDelay(0);
        timer.start();

        panel.add(Box.createVerticalGlue());
        return panel;
    }


    private JPanel createSupportPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(240, 248, 255)); // Alice blue

        // Header with icon
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        headerPanel.setOpaque(false);

        JLabel iconLabel = new JLabel("🛟"); // Lifebuoy emoji
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));

        JLabel titleLabel = new JLabel("Support Center");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(0, 77, 153)); // Dark blue

        headerPanel.add(iconLabel);
        headerPanel.add(titleLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Main content with tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 16));

        // Contact Us Tab
        JPanel contactPanel = new JPanel(new BorderLayout());
        contactPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contactPanel.setBackground(Color.WHITE);

        JTextArea contactText = new JTextArea(
                "📞 24/7 Support line:\n" +
                        "   • Primary: +91 9867345612\n" +
                        "   • International: +1 (555) 987-6543\n\n" +

                        "✉️ Email Support:\n" +
                        "   • Technical Issues: tech@sjc.com\n" +
                        "   • Billing: billing.com\n" +
                        "   • General Inquiries: support@sjc.com\n\n" +

                        "🏢 Corporate Office:\n" +
                        "InventoryPro Solutions Inc.\n" +
                        "123 Tech Park Drive, Suite 500\n" +
                        "San Francisco, CA 94107\n" +
                        "United States"
        );
        styleSupportText(contactText, new Color(0, 102, 204)); // Blue
        contactPanel.add(new JScrollPane(contactText), BorderLayout.CENTER);
        tabbedPane.addTab("Contact Us", contactPanel);

        // FAQ Tab
        JPanel faqPanel = new JPanel(new BorderLayout());
        faqPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        faqPanel.setBackground(Color.WHITE);

        JTextArea faqText = new JTextArea(
                "🔹 How do I reset my password?\n" +
                        "   Visit https://hardware.com/reset-password or contact support.\n\n" +

                        "🔹 Where can I find user manuals?\n" +
                        "   All documentation is available at https://docs.hardware.com\n\n" +

                        "🔹 What are your business hours?\n" +
                        "   Our support team is available 24/7 via phone and email.\n\n" +

                        "🔹 How do I request a feature?\n" +
                        "   Email feature requests to ideas@book.com\n\n" +

                        "🔹 What's your average response time?\n" +
                        "   • Phone: Immediate\n" +
                        "   • Email: Within 2 business hours\n" +
                        "   • Critical issues: 24/7 priority support"
        );
        styleSupportText(faqText, new Color(128, 0, 128)); // Purple
        faqPanel.add(new JScrollPane(faqText), BorderLayout.CENTER);
        tabbedPane.addTab("FAQs", faqPanel);

        // Resources Tab
        JPanel resourcesPanel = new JPanel(new BorderLayout());
        resourcesPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        resourcesPanel.setBackground(Color.WHITE);

        JTextArea resourcesText = new JTextArea(
                "📚 Helpful Resources:\n\n" +

                        "• Knowledge Base:\n" +
                        "  https://support.book.com/kb\n\n" +

                        "• Video Tutorials:\n" +
                        "  https://youtube.com/book\n\n" +

                        "• Community Forum:\n" +
                        "  https://community.book.com\n\n" +

                        "• API Documentation:\n" +
                        "  https://developer.book.com\n\n" +

                        "• System Status:\n" +
                        "  https://status.book.com"
        );
        styleSupportText(resourcesText, new Color(0, 100, 0)); // Dark green
        resourcesPanel.add(new JScrollPane(resourcesText), BorderLayout.CENTER);
        tabbedPane.addTab("Resources", resourcesPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Emergency notice at bottom (CORRECTED SECTION)
        JPanel emergencyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        emergencyPanel.setBackground(new Color(255, 204, 203)); // Light red
        emergencyPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.RED),
                BorderFactory.createEmptyBorder(10, 0, 10, 0)
        )); // Closing parenthesis added here

        JLabel emergencyLabel = new JLabel(
                "🚨 For critical system outages, call our emergency line: +1 (800) 911-4567 (24/7)");
        emergencyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        emergencyLabel.setForeground(Color.RED);
        emergencyPanel.add(emergencyLabel);

        mainPanel.add(emergencyPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    private void styleSupportText(JTextArea textArea, Color bulletColor) {
        textArea.setEditable(false);
        textArea.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        textArea.setMargin(new Insets(10, 15, 10, 15));
        textArea.setOpaque(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        // Customize bullet points
        textArea.setForeground(new Color(150, 50, 50));
        textArea.setCaretPosition(0);
    }

    // ... [Keep the existing createAboutPanel(), createStyledCard(), and other methods unchanged]
    // ... [Keep main() method unchanged]

    private void showSupportPanel() {
        cardLayout.show(contentPanel, "SUPPORT");
    }

    private void showAboutPanel() {
        cardLayout.show(contentPanel, "ABOUT");
    }

    public static void main(String args[]) {
        SwingUtilities.invokeLater(() -> {
            new UserDashboard("testuser", "EMPLOYEE", new UserDTO()).setVisible(true);
        });
    }
}