import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.event.ItemListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.io.*;
import java.util.*;

/**
 * TimeLanceSwingApp - A freelance project management application using Java
 * Swing
 * This application allows clients and freelancers to manage projects
 */
public class TimeLanceSwingApp {
    // Main application components
    private JFrame frame; // Primary application window
    private UserManager userManager = new UserManager(); // Manages user accounts
    private ProjectManager projectManager = new ProjectManager(); // Manages projects

    // Dashboard display elements
    private JLabel earningsLabel; // Shows user earnings
    private JLabel totalProjectsLabel; // Shows total projects count
    private JLabel completedLabel; // Shows completed projects count

    /**
     * Main entry point of the application
     * Launches the application on the Event Dispatch Thread
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TimeLanceSwingApp().showLoginScreen());
    }

    /**
     * Creates and displays the login screen
     * This is the first screen users see when they start the application
     */
    private void showLoginScreen() {
        // Initialize the main frame
        frame = new JFrame("TimeLance - Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Maximize the window to fill the screen
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLocationRelativeTo(null); // Center on screen

        // Get screen dimensions for scaling
        int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
        int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;

        // Create layered pane to manage background and UI elements
        JLayeredPane layeredPane = new JLayeredPane();
        frame.setContentPane(layeredPane);

        // Set up background image
        try {
            Image backgroundImage = ImageIO.read(new File("backgroundLogin.jpg"));
            Image scaledImage = backgroundImage.getScaledInstance(screenWidth, screenHeight, Image.SCALE_SMOOTH);
            JLabel backgroundLabel = new JLabel(new ImageIcon(scaledImage));
            backgroundLabel.setBounds(0, 0, screenWidth, screenHeight);
            layeredPane.add(backgroundLabel, JLayeredPane.DEFAULT_LAYER);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error loading background image");
            e.printStackTrace();
        }

        // Create semi-transparent main panel with rounded corners
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255, 200)); // Semi-transparent white
                g2d.fillRoundRect(
                        (getWidth() - 800) / 2,
                        (getHeight() - 600) / 2,
                        800, 600, 30, 30); // Rounded rectangle for panel
                g2d.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBounds(0, 0, screenWidth, screenHeight);

        // Center content panel for login form
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.setPreferredSize(new Dimension(800, 600));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(60, 100, 60, 100));

        // Configure grid bag constraints for layout
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15); // Padding between components
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Add title "TimeLance" to the panel
        JLabel titleLabel = new JLabel("TimeLance", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(new Color(94, 174, 227)); // Blue color
        gbc.gridwidth = GridBagConstraints.REMAINDER; // Span across all columns
        centerPanel.add(titleLabel, gbc);

        // Username input field with label
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        userLabel.setForeground(Color.DARK_GRAY);
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(userLabel, gbc);

        JTextField userText = new JTextField(20);
        userText.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        userText.setBorder(createInputBorder()); // Custom border for input field
        gbc.gridx = 1;
        gbc.gridy = 1;
        centerPanel.add(userText, gbc);

        // Password input field with label
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        passwordLabel.setForeground(Color.DARK_GRAY);
        gbc.gridx = 0;
        gbc.gridy = 2;
        centerPanel.add(passwordLabel, gbc);

        JPasswordField passwordText = new JPasswordField(20);
        passwordText.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        passwordText.setBorder(createInputBorder()); // Custom border for input field
        gbc.gridx = 1;
        gbc.gridy = 2;
        centerPanel.add(passwordText, gbc);

        // Panel for login and signup buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        buttonPanel.setOpaque(false);

        // Define button colors
        Color buttonColor = new Color(94, 174, 227); // Default blue
        Color buttonHoverColor = new Color(74, 154, 207); // Darker blue for hover

        // Create styled buttons
        JButton loginButton = createStyledButton("Login", buttonColor, buttonHoverColor);
        loginButton.setPreferredSize(new Dimension(200, 60));

        JButton signupButton = createStyledButton("Sign Up", buttonColor, buttonHoverColor);
        signupButton.setPreferredSize(new Dimension(200, 60));

        buttonPanel.add(loginButton);
        buttonPanel.add(signupButton);

        // Add button panel to the form
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 3;
        centerPanel.add(buttonPanel, gbc);

        // Error message label (initially empty)
        JLabel messageLabel = new JLabel("");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        messageLabel.setForeground(new Color(231, 76, 60)); // Red color for errors
        gbc.gridy = 4;
        centerPanel.add(messageLabel, gbc);

        // Add the center panel to the main panel
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0;
        mainGbc.gridy = 0;
        mainGbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(centerPanel, mainGbc);

        // Add the main panel to the layered pane
        layeredPane.add(mainPanel, JLayeredPane.PALETTE_LAYER);

        // Define login action (reusable for multiple components)
        Action loginAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performLogin(userText, passwordText, messageLabel);
            }
        };

        // Add keyboard navigation between fields
        userText.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    passwordText.requestFocusInWindow(); // Move to password field with down arrow
                }
            }
        });

        passwordText.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP) {
                    userText.requestFocusInWindow(); // Move to username field with up arrow
                }
            }
        });

        // Connect enter key to login action for text fields
        userText.addActionListener(loginAction);
        passwordText.addActionListener(loginAction);
        loginButton.addActionListener(loginAction);

        // Global enter key mapping to login
        InputMap im = loginButton.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "login");
        loginButton.getActionMap().put("login", loginAction);

        // Signup button action
        signupButton.addActionListener(e -> {
            frame.dispose(); // Close login window
            showSignupScreen(); // Open signup window
        });

        // Set up tab order for keyboard navigation
        setupFocusTraversal(userText, passwordText);

        // Display the frame
        frame.setVisible(true);
    }

    /**
     * Creates and displays the signup screen
     * Allows new users to register as clients or freelancers
     */
    private void showSignupScreen() {
        // Initialize the main frame
        frame = new JFrame("TimeLance - Signup");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setLocationRelativeTo(null);

        // Get screen dimensions
        int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
        int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;

        // Create layered pane for background and UI elements
        JLayeredPane layeredPane = new JLayeredPane();
        frame.setContentPane(layeredPane);

        // Set up background image
        try {
            Image backgroundImage = ImageIO.read(new File("background.jpg"));
            Image scaledImage = backgroundImage.getScaledInstance(screenWidth, screenHeight, Image.SCALE_SMOOTH);
            JLabel backgroundLabel = new JLabel(new ImageIcon(scaledImage));
            backgroundLabel.setBounds(0, 0, screenWidth, screenHeight);
            layeredPane.add(backgroundLabel, JLayeredPane.DEFAULT_LAYER);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error loading background image");
            e.printStackTrace();
        }

        // Create semi-transparent main panel with rounded corners
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255, 200)); // Semi-transparent white
                g2d.fillRoundRect((getWidth() - 1000) / 2, (getHeight() - 700) / 2, 1000, 700, 30, 30);
                g2d.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBounds(0, 0, screenWidth, screenHeight);

        // Panel for form content
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(60, 100, 60, 100));

        // Configure layout constraints
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15); // Padding
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.weighty = 0;
        gbc.anchor = GridBagConstraints.NORTH;

        // Add title
        JLabel titleLabel = new JLabel("TimeLance", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(new Color(94, 174, 227)); // Blue color
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        centerPanel.add(titleLabel, gbc);

        // Username field
        gbc.gridwidth = 1;
        gbc.gridy++;
        centerPanel.add(createLabel("Username:"), gbc);
        JTextField userText = createTextField();
        gbc.gridx = 1;
        centerPanel.add(userText, gbc);

        // Password field
        gbc.gridx = 0;
        gbc.gridy++;
        centerPanel.add(createLabel("Password:"), gbc);
        JPasswordField passwordText = new JPasswordField(20);
        passwordText.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        passwordText.setBorder(createInputBorder());
        gbc.gridx = 1;
        centerPanel.add(passwordText, gbc);

        // Name field
        gbc.gridx = 0;
        gbc.gridy++;
        centerPanel.add(createLabel("Name:"), gbc);
        JTextField nameText = createTextField();
        gbc.gridx = 1;
        centerPanel.add(nameText, gbc);

        // User type selection (client or freelancer)
        gbc.gridx = 0;
        gbc.gridy++;
        centerPanel.add(createLabel("User Type:"), gbc);

        // Radio buttons for user type
        JRadioButton clientRadio = new JRadioButton("Client");
        JRadioButton freelancerRadio = new JRadioButton("Freelancer");
        clientRadio.setSelected(true); // Default to client

        // Style the radio buttons
        for (JRadioButton rb : new JRadioButton[] { clientRadio, freelancerRadio }) {
            rb.setFont(new Font("Segoe UI", Font.PLAIN, 20));
            rb.setOpaque(false);
        }

        // Group the radio buttons (only one can be selected)
        ButtonGroup userTypeGroup = new ButtonGroup();
        userTypeGroup.add(clientRadio);
        userTypeGroup.add(freelancerRadio);

        // Panel to hold the radio buttons
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        typePanel.setOpaque(false);
        typePanel.add(clientRadio);
        typePanel.add(freelancerRadio);

        gbc.gridx = 1;
        centerPanel.add(typePanel, gbc);

        // Skills field (only shown for freelancers)
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel skillsLabel = createLabel("Skills:");
        skillsLabel.setVisible(false); // Initially hidden
        centerPanel.add(skillsLabel, gbc);

        JTextField skillsText = createTextField();
        skillsText.setVisible(false); // Initially hidden
        gbc.gridx = 1;
        centerPanel.add(skillsText, gbc);

        // Toggle skills field visibility based on user type selection
        ItemListener toggleListener = e -> {
            boolean isFreelancer = freelancerRadio.isSelected();
            skillsLabel.setVisible(isFreelancer);
            skillsText.setVisible(isFreelancer);
        };
        clientRadio.addItemListener(toggleListener);
        freelancerRadio.addItemListener(toggleListener);

        // Create signup button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        buttonPanel.setOpaque(false);
        JButton signupButton = createStyledButton("Sign Up", new Color(94, 174, 227), new Color(74, 154, 207));
        signupButton.setPreferredSize(new Dimension(200, 60));
        buttonPanel.add(signupButton);

        // Add signup button to form
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(buttonPanel, gbc);

        // Error message label
        gbc.gridy++;
        JLabel messageLabel = new JLabel("");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        messageLabel.setForeground(new Color(231, 76, 60)); // Red color for errors
        centerPanel.add(messageLabel, gbc);

        // Login prompt for existing users
        gbc.gridy++;
        JPanel loginPromptPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        loginPromptPanel.setOpaque(false);

        JLabel loginPromptLabel = new JLabel("Have an account?");
        loginPromptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        loginPromptLabel.setForeground(Color.DARK_GRAY);

        JButton loginButton = createStyledButton("Login", new Color(52, 152, 219), new Color(41, 128, 185));
        loginButton.setPreferredSize(new Dimension(100, 40));

        loginPromptPanel.add(loginPromptLabel);
        loginPromptPanel.add(loginButton);
        centerPanel.add(loginPromptPanel, gbc);

        // Login button action
        loginButton.addActionListener(e -> {
            frame.dispose(); // Close signup window
            showLoginScreen(); // Open login window
        });

        // Wrap the form in a scrollable panel
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setOpaque(false);

        // Create scrollable panel for form content
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(200, 200, 200, 50)),
                BorderFactory.createEmptyBorder(0, 0, 0, 5)));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Custom scrollbar styling
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setUI(new CustomScrollBarUI()); // Custom UI for scrollbar
        verticalScrollBar.setPreferredSize(new Dimension(14, Integer.MAX_VALUE));
        verticalScrollBar.setUnitIncrement(16); // Scroll speed
        verticalScrollBar.setOpaque(false);
        verticalScrollBar.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

        // Add scroll pane to wrapper
        GridBagConstraints fwGbc = new GridBagConstraints();
        fwGbc.gridx = 0;
        fwGbc.gridy = 0;
        fwGbc.anchor = GridBagConstraints.CENTER;
        formWrapper.add(scrollPane, fwGbc);

        // Add form wrapper to main panel
        mainPanel.add(formWrapper, BorderLayout.CENTER);
        layeredPane.add(mainPanel, JLayeredPane.PALETTE_LAYER);

        // Signup button action
        signupButton.addActionListener(e -> {
            // Get form data
            String username = userText.getText().trim();
            String password = new String(passwordText.getPassword());
            String name = nameText.getText().trim();
            boolean isFreelancer = freelancerRadio.isSelected();

            // Validate required fields
            if (username.isEmpty() || password.isEmpty() || name.isEmpty()) {
                messageLabel.setText("Please fill in all required fields.");
                return;
            }

            // Process signup based on user type
            if (!isFreelancer) {
                // Create client account
                Client client = userManager.signupClient(username, password, name);
                JOptionPane.showMessageDialog(frame, "Client signed up successfully. Your ID: " + client.getId());
                frame.dispose();
                showClientDashboard(client);
            } else {
                // Create freelancer account
                String skills = skillsText.getText().trim();
                Freelancer freelancer = userManager.signupFreelancer(username, password, name, skills);
                JOptionPane.showMessageDialog(frame,
                        "Freelancer signed up successfully. Your ID: " + freelancer.getId());
                frame.dispose();
                showFreelancerDashboard(freelancer);
            }
        });

        // Display the frame
        frame.setVisible(true);
    }

    /**
     * Authenticates a user by validating their login credentials.
     * On successful login, redirects to the appropriate dashboard based on user
     * type.
     * 
     * @param userText     The text field containing the username
     * @param passwordText The password field containing the password
     * @param messageLabel The label used to display login status messages
     */
    private void performLogin(JTextField userText, JPasswordField passwordText, JLabel messageLabel) {
        String username = userText.getText().trim();
        String password = new String(passwordText.getPassword());
        // Attempt login with the user credentials
        User user = userManager.login(username, password);

        if (user != null) {
            // Login successful, close current frame
            frame.dispose();
            // Determine user type and show appropriate dashboard
            if (user instanceof Client) {
                showClientDashboard((Client) user);
            } else {
                showFreelancerDashboard((Freelancer) user);
            }
        } else {
            // Login failed, show error message
            messageLabel.setText("Invalid username or password.");
        }
    }

    /**
     * Creates and returns a styled text field with consistent formatting.
     * 
     * @return A configured JTextField with standardized styling
     */
    private JTextField createTextField() {
        JTextField textField = new JTextField(20);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        textField.setBorder(createInputBorder());
        return textField;
    }

    /**
     * Creates and returns a styled label with consistent formatting.
     * 
     * @param text The text to display in the label
     * @return A configured JLabel with standardized styling
     */
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        label.setForeground(Color.DARK_GRAY);
        return label;
    }

    /**
     * Creates a standardized border for input components.
     * 
     * @return A compound border with line border and padding
     */
    private Border createInputBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    /**
     * Displays the dashboard interface for client users.
     * This dashboard allows clients to post projects, view their projects,
     * assign projects to freelancers, and manage their account.
     * 
     * @param client The client user to display the dashboard for
     */
    private void showClientDashboard(Client client) {
        // Initialize the main dashboard window
        frame = new JFrame("Client Dashboard - " + client.getName());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximize window
        frame.setLocationRelativeTo(null); // Center on screen

        // Get screen dimensions for responsive layout
        int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
        int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;

        // Create layered pane to manage component z-order
        JLayeredPane layeredPane = new JLayeredPane();
        frame.setContentPane(layeredPane);

        // Load and set background image
        try {
            Image backgroundImage = ImageIO.read(new File("background.jpg"));
            Image scaledImage = backgroundImage.getScaledInstance(screenWidth, screenHeight, Image.SCALE_SMOOTH);
            JLabel backgroundLabel = new JLabel(new ImageIcon(scaledImage));
            backgroundLabel.setBounds(0, 0, screenWidth, screenHeight);
            layeredPane.add(backgroundLabel, JLayeredPane.DEFAULT_LAYER);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Error loading background image");
            e.printStackTrace();
        }

        // Create main panel with semi-transparent rounded rectangle background
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Create semi-transparent white background
                g2d.setColor(new Color(255, 255, 255, 230));
                g2d.fillRoundRect((getWidth() - 1000) / 2, (getHeight() - 680) / 2, 1000, 680, 40, 40);
                g2d.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setBounds(0, 0, screenWidth, screenHeight);

        // Container for content with margins
        JPanel contentHolder = new JPanel(new BorderLayout(30, 30));
        contentHolder.setOpaque(false);
        contentHolder.setPreferredSize(new Dimension(1000, 680));
        contentHolder.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Welcome header
        JLabel welcomeLabel = new JLabel("Welcome, " + client.getName(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        welcomeLabel.setForeground(new Color(34, 124, 205));
        contentHolder.add(welcomeLabel, BorderLayout.NORTH);

        // Card panel to switch between different views
        JPanel contentPanel = new JPanel(new CardLayout());
        contentPanel.setOpaque(false);
        contentHolder.add(contentPanel, BorderLayout.CENTER);

        // Define color scheme
        Color primary = new Color(34, 124, 205);
        Color hover = new Color(24, 104, 185);

        // Create navigation button panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 20, 0));
        buttonPanel.setOpaque(false);

        // Create navigation buttons
        JButton postProjectBtn = createStyledButtonClient("Post Project", primary, hover);
        JButton viewProjectsBtn = createStyledButtonClient("View My Projects", primary, hover);
        JButton assignProjectBtn = createStyledButtonClient("Assign Project", primary, hover);
        JButton refreshBtn = createStyledButtonClient("Refresh", primary, hover);
        JButton logoutBtn = createStyledButtonClient("Logout", primary, hover);

        // Add buttons to panel
        buttonPanel.add(postProjectBtn);
        buttonPanel.add(viewProjectsBtn);
        buttonPanel.add(assignProjectBtn);
        buttonPanel.add(refreshBtn);
        buttonPanel.add(logoutBtn);
        contentHolder.add(buttonPanel, BorderLayout.SOUTH);

        // ---- POST PROJECT PANEL ----
        JPanel postProjectPanel = new JPanel(null); // Using null layout for absolute positioning
        postProjectPanel.setOpaque(false);
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 18);

        // Project name input
        JLabel nameLabel = new JLabel("Project Name:");
        nameLabel.setBounds(60, 20, 180, 30);
        nameLabel.setFont(labelFont);
        JTextField nameField = new JTextField();
        nameField.setBounds(240, 20, 420, 35);

        // Project description input
        JLabel descLabel = new JLabel("Description:");
        descLabel.setBounds(60, 70, 180, 30);
        descLabel.setFont(labelFont);
        JTextArea descArea = new JTextArea();
        descArea.setLineWrap(true);
        descArea.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBounds(240, 70, 420, 100);

        // Project type selection
        JLabel typeLabel = new JLabel("Project Type:");
        typeLabel.setBounds(60, 190, 180, 30);
        typeLabel.setFont(labelFont);
        JComboBox<String> typeCombo = new JComboBox<>(new String[] { "Hourly", "Fixed" });
        typeCombo.setBounds(240, 190, 200, 35);
        typeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        // Rate input
        JLabel rateLabel = new JLabel("Rate:");
        rateLabel.setBounds(60, 240, 180, 30);
        rateLabel.setFont(labelFont);
        JTextField rateField = new JTextField();
        rateField.setBounds(240, 240, 200, 35);

        // Submit button
        JButton submitProjBtn = createStyledButton("Submit", primary, hover);
        submitProjBtn.setBounds(240, 300, 150, 45);

        // Add components to post project panel
        postProjectPanel.add(nameLabel);
        postProjectPanel.add(nameField);
        postProjectPanel.add(descLabel);
        postProjectPanel.add(descScroll);
        postProjectPanel.add(typeLabel);
        postProjectPanel.add(typeCombo);
        postProjectPanel.add(rateLabel);
        postProjectPanel.add(rateField);
        postProjectPanel.add(submitProjBtn);

        // ---- VIEW PROJECTS TABLE ----
        String[] columns = { "ID", "Name", "Type", "Rate", "Status", "Freelancer", "Request Status" };
        DefaultTableModel projectsTableModel = new DefaultTableModel(columns, 0);
        JTable projectsTable = new JTable(projectsTableModel);
        projectsTable.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        projectsTable.setRowHeight(28);
        JScrollPane projectsScroll = new JScrollPane(projectsTable);

        // ---- ASSIGN PROJECT PANEL ----
        JPanel assignProjectPanel = new JPanel(null);
        assignProjectPanel.setOpaque(false);

        // Project selection dropdown
        JLabel projectIdLabel = new JLabel("Select Project:");
        projectIdLabel.setBounds(60, 20, 180, 30);
        projectIdLabel.setFont(labelFont);
        JComboBox<String> projectCombo = new JComboBox<>();
        projectCombo.setBounds(240, 20, 300, 35);

        // Freelancer selection dropdown
        JLabel freelancerLabel = new JLabel("Select Freelancer:");
        freelancerLabel.setBounds(60, 70, 180, 30);
        freelancerLabel.setFont(labelFont);
        JComboBox<String> freelancerCombo = new JComboBox<>();
        freelancerCombo.setBounds(240, 70, 300, 35);

        // Maps to store IDs mapped to names for lookups
        Map<String, String> freelancerMap = new HashMap<>();
        Map<String, String> projectMap = new HashMap<>();

        // Assign button
        JButton assignButton = createStyledButton("Assign", primary, hover);
        assignButton.setBounds(240, 130, 150, 45);

        // Assign button action listener
        assignButton.addActionListener(e -> {
            String projectName = (String) projectCombo.getSelectedItem();
            String username = (String) freelancerCombo.getSelectedItem();

            if (projectName == null || username == null) {
                JOptionPane.showMessageDialog(frame, "Select Project and Freelancer",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String projectId = projectMap.get(projectName);
            String freelancerId = freelancerMap.get(username);

            // Send assignment request instead of direct assignment
            projectManager.createAssignmentRequest(projectId, freelancerId, client.getId());
            JOptionPane.showMessageDialog(frame, "Assignment request sent!");
        });

        // Add components to assign project panel
        assignProjectPanel.add(projectIdLabel);
        assignProjectPanel.add(projectCombo);
        assignProjectPanel.add(freelancerLabel);
        assignProjectPanel.add(freelancerCombo);
        assignProjectPanel.add(assignButton);

        // Add all panels to the card layout
        contentPanel.add(postProjectPanel, "POST_PROJECT");
        contentPanel.add(projectsScroll, "VIEW_PROJECTS");
        contentPanel.add(assignProjectPanel, "ASSIGN_PROJECT");

        // Get reference to card layout for navigation
        CardLayout cl = (CardLayout) contentPanel.getLayout();

        // Set up navigation button actions
        postProjectBtn.addActionListener(e -> cl.show(contentPanel, "POST_PROJECT"));
        viewProjectsBtn.addActionListener(e -> {
            // Clear and reload project table data
            projectsTableModel.setRowCount(0);
            for (Project p : projectManager.viewAllProjects()) {
                // Only show PENDING status projects for assignment
                if (p.getClientId().equals(client.getId()) &&
                        p.getStatus() == ProjectStatus.Status.PENDING) { // Updated condition
                    projectMap.put(p.getProjectName(), p.getProjectId());
                    projectCombo.addItem(p.getProjectName());
                }
            }
            cl.show(contentPanel, "VIEW_PROJECTS");
        });
        assignProjectBtn.addActionListener(e -> cl.show(contentPanel, "ASSIGN_PROJECT"));

        // Project submission action
        submitProjBtn.addActionListener(e -> {
            try {
                // Gather input values
                String pname = nameField.getText().trim();
                String pdesc = descArea.getText().trim();
                String ptype = (String) typeCombo.getSelectedItem();
                double prate = Double.parseDouble(rateField.getText().trim());

                // Validate inputs
                if (pname.isEmpty() || pdesc.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Project Name and Description cannot be empty.",
                            "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Create the project
                projectManager.postProject(pname, pdesc, ptype, prate, client.getId());
                JOptionPane.showMessageDialog(frame, "Project posted successfully!");

                // Clear form fields
                nameField.setText("");
                descArea.setText("");
                rateField.setText("");
            } catch (NumberFormatException ex) {
                // Handle invalid number input
                JOptionPane.showMessageDialog(frame, "Please enter a valid numeric rate.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Refresh button action
        refreshBtn.addActionListener(e -> {
            // Reload freelancer dropdown data
            freelancerCombo.removeAllItems();
            freelancerMap.clear();
            for (Freelancer f : Freelancer.loadAllFreelancers()) {
                freelancerMap.put(f.getUsername(), f.getId());
                freelancerCombo.addItem(f.getUsername());
            }

            // Reload project dropdown data (only showing unassigned projects)
            projectCombo.removeAllItems();
            projectMap.clear();
            for (Project p : projectManager.viewAllProjects()) {
                if (p.getClientId().equals(client.getId()) && !"ASSIGNED".equals(p.getStatus())) {
                    projectMap.put(p.getProjectName(), p.getProjectId());
                    projectCombo.addItem(p.getProjectName());
                }
            }

            // Reload projects table data
            projectsTableModel.setRowCount(0);
            for (Project p : projectManager.viewAllProjects()) {
                if (p.getClientId().equals(client.getId())) {
                    projectsTableModel.addRow(new Object[] {
                            p.getProjectId(),
                            p.getProjectName(),
                            p.getProjectType(),
                            String.format("%.2f", p.getProjectRate()),
                            p.getStatus(),
                            p.getFreelancerId() != null ? p.getFreelancerId() : "None",
                            getRequestStatus(p.getProjectId()) // New method needed
                    });
                }
            }

            JOptionPane.showMessageDialog(frame, "Dashboard refreshed successfully!",
                    "Refresh", JOptionPane.INFORMATION_MESSAGE);
        });

        // Logout button action
        logoutBtn.addActionListener(e -> {
            frame.dispose();
            showLoginScreen();
        });

        // Add content holder to main panel with proper constraints
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(contentHolder, gbc);

        // Add main panel to layered pane and display
        layeredPane.add(mainPanel, JLayeredPane.PALETTE_LAYER);
        frame.setVisible(true);
    }

    private String getRequestStatus(String projectId) {
        return ProjectAssignmentRequest.loadAllRequests().stream()
                .filter(req -> req.getProjectId().equals(projectId))
                .findFirst()
                .map(req -> req.getStatus().toString())
                .orElse("No Request");
    }

    /**
     * Displays the main dashboard for a Freelancer user
     * This method sets up the UI components and functionality of the freelancer
     * dashboard
     * 
     * @param freelancer The Freelancer user object to display the dashboard for
     */
    private void showFreelancerDashboard(Freelancer freelancer) {
        // Initialize the main application window
        frame = new JFrame("Freelancer Dashboard - " + freelancer.getName());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH); // Start maximized
        frame.setLocationRelativeTo(null); // Center on screen

        // Get screen dimensions for responsive layout
        int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
        int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;

        // Define color scheme for consistent UI
        Color primaryColor = new Color(34, 124, 205); // Main blue color
        Color accentColor = new Color(52, 152, 219); // Lighter blue for hover effects
        Color textColor = new Color(44, 62, 80); // Dark blue-gray for text

        // Create layered pane to support background image with components on top
        JLayeredPane layeredPane = new JLayeredPane();
        frame.setContentPane(layeredPane);

        // Try to load background image, fall back to gradient if image not found
        try {
            Image bgImage = ImageIO.read(new File("backgroundFreelancer.jpg"));
            Image scaled = bgImage.getScaledInstance(screenWidth, screenHeight, Image.SCALE_SMOOTH);
            JLabel bgLabel = new JLabel(new ImageIcon(scaled));
            bgLabel.setBounds(0, 0, screenWidth, screenHeight);
            layeredPane.add(bgLabel, JLayeredPane.DEFAULT_LAYER); // Add as bottom layer
        } catch (IOException e) {
            // Create fallback gradient background if image loading fails
            JPanel gradientBg = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    GradientPaint gp = new GradientPaint(0, 0, new Color(230, 245, 255),
                            0, getHeight(), new Color(200, 220, 240));
                    g2.setPaint(gp);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            gradientBg.setBounds(0, 0, screenWidth, screenHeight);
            layeredPane.add(gradientBg, JLayeredPane.DEFAULT_LAYER);
        }

        // Main panel to hold all UI components
        JPanel mainPanel = new JPanel(null); // Using null layout for absolute positioning
        mainPanel.setOpaque(false); // Transparent to show background
        mainPanel.setBounds(0, 0, screenWidth, screenHeight);

        // ======== SIDEBAR SECTION ========
        // Create sidebar container with rounded corners
        JPanel sidebarContainer = new JPanel(new BorderLayout());
        sidebarContainer.setBounds(40, 80, 220, 600);
        sidebarContainer.setOpaque(false);

        // Custom sidebar panel with rounded blue background
        JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 10)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(34, 124, 205, 220)); // Semi-transparent blue
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15); // Rounded corners
            }
        };
        sidebar.setOpaque(false);
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        sidebarContainer.add(sidebar, BorderLayout.CENTER);

        // Sidebar navigation buttons
        Font sideFont = new Font("Segoe UI", Font.BOLD, 18);
        String[] options = {
                "Available Projects", "My Projects", "Assignment Requests", // New option
                "Track Time", "Complete Project", "Logout"
        };

        // Create and store buttons in a map for easy access later
        Map<String, JButton> buttonMap = new HashMap<>();
        for (String title : options) {
            JButton btn = new JButton(title);
            btn.setFont(sideFont);
            btn.setForeground(Color.WHITE);
            btn.setBackground(primaryColor);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Hand cursor on hover

            // Add hover effect to buttons
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(accentColor); // Lighter blue on hover
                }

                public void mouseExited(MouseEvent e) {
                    btn.setBackground(primaryColor); // Return to original color
                }
            });

            sidebar.add(btn);
            buttonMap.put(title, btn); // Store button reference for later
        }

        // Create stylish refresh button with gradient background
        JButton refreshButton = new JButton("Refresh Stats") {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(72, 219, 251),
                        getWidth(), getHeight(), new Color(34, 166, 179));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }

            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };

        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);
        refreshButton.setOpaque(false);
        refreshButton.setContentAreaFilled(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add subtle font size animation on hover
        refreshButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                refreshButton.setFont(refreshButton.getFont().deriveFont(15f)); // Slightly larger on hover
            }

            public void mouseExited(MouseEvent e) {
                refreshButton.setFont(refreshButton.getFont().deriveFont(14f)); // Return to original size
            }
        });

        sidebar.add(Box.createVerticalStrut(15)); // Add space between nav buttons and refresh
        sidebar.add(refreshButton);

        // ======== HEADER SECTION ========
        // Create welcome header at top of dashboard
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBounds(300, 30, 600, 40);
        headerPanel.setOpaque(false);
        JLabel welcomeLabel = new JLabel("Welcome, " + freelancer.getName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(textColor);
        headerPanel.add(welcomeLabel, BorderLayout.CENTER);

        // ======== STATS SECTION ========
        // Create panel to hold statistics cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 30, 0));
        statsPanel.setBounds(300, 90, 1000, 120);
        statsPanel.setOpaque(false);

        // Initialize project manager to fetch data
        ProjectManager projectManager = new ProjectManager();

        // Create three stat cards for key metrics
        JPanel totalProjectsCard = createStylishStatCard("Total Projects", "0", primaryColor);
        JPanel completedCard = createStylishStatCard("Completed", "0", primaryColor);
        JPanel earningsCard = createStylishStatCard("Earnings", "$0.00", primaryColor);

        // Store references to value labels for updating
        totalProjectsLabel = (JLabel) totalProjectsCard.getComponent(1);
        completedLabel = (JLabel) completedCard.getComponent(1);
        earningsLabel = (JLabel) earningsCard.getComponent(1);

        // Add cards to stats panel
        statsPanel.add(totalProjectsCard);
        statsPanel.add(completedCard);
        statsPanel.add(earningsCard);

        // ======== CONTENT SECTION ========
        // Create card layout panel to switch between different tables
        JPanel contentPanel = new JPanel(new CardLayout());
        contentPanel.setBounds(300, 230, 1100, 500);
        contentPanel.setOpaque(false);

        // Define table columns for project tables
        String[] cols = { "ID", "Name", "Type", "Rate", "Status", "Client" };

        // Create table for available projects
        DefaultTableModel availableModel = new DefaultTableModel(cols, 0);
        JTable availableTable = createStylishTable(availableModel);
        JScrollPane availableScroll = new JScrollPane(availableTable);
        styleScrollPane(availableScroll);

        // Create table for assigned projects
        DefaultTableModel assignedModel = new DefaultTableModel(cols, 0);
        JTable assignedTable = createStylishTable(assignedModel);
        JScrollPane assignedScroll = new JScrollPane(assignedTable);
        styleScrollPane(assignedScroll);

        // Add tables to card layout
        contentPanel.add(availableScroll, "AVAILABLE");
        contentPanel.add(assignedScroll, "ASSIGNED");

        CardLayout cl = (CardLayout) contentPanel.getLayout();

        // ======== STAT UPDATE FUNCTIONALITY ========
        // Define method to refresh dashboard statistics
        Runnable updateStats = () -> {
            List<Project> allProjects = projectManager.getAllProjectsForFreelancer(freelancer.getId());

            // Calculate statistics
            int totalProjects = allProjects.size();
            int completedProjects = (int) allProjects.stream()
                    .filter(p -> p.getStatus() == ProjectStatus.Status.COMPLETED).count();

            // Calculate total earnings across all projects
            double totalEarnings = 0;
            for (Project p : allProjects) {
                p.calculateProjectEarning();
                totalEarnings += p.getTotalEarnings();
            }

            // Update UI with calculated values
            totalProjectsLabel.setText(String.valueOf(totalProjects));
            completedLabel.setText(String.valueOf(completedProjects));
            earningsLabel.setText(String.format("$%.2f", totalEarnings));
        };

        // Run update once on init and connect to refresh button
        updateStats.run();
        refreshButton.addActionListener(e -> updateStats.run());

        // ======== BUTTON ACTIONS ========
        // Available Projects button action
        buttonMap.get("Available Projects").addActionListener(e -> {
            availableModel.setRowCount(0); // Clear existing rows
            // Filter and display only pending projects
            projectManager.viewAllProjects().stream()
                    .filter(p -> p.getStatus() == ProjectStatus.Status.PENDING)
                    .forEach(p -> availableModel.addRow(new Object[] {
                            p.getProjectId(), p.getProjectName(), p.getProjectType(),
                            String.format("$%.2f", p.getProjectRate()), p.getStatus(), p.getClientId()
                    }));
            cl.show(contentPanel, "AVAILABLE"); // Switch to available projects view
        });

        // My Projects button action
        buttonMap.get("My Projects").addActionListener(e -> {
            assignedModel.setRowCount(0); // Clear existing rows
            // Display all projects assigned to this freelancer
            projectManager.getAssignedProjects(freelancer.getId()).forEach(p -> {
                assignedModel.addRow(new Object[] {
                        p.getProjectId(), p.getProjectName(), p.getProjectType(),
                        String.format("$%.2f", p.getProjectRate()), p.getStatus(), p.getClientId()
                });
            });
            cl.show(contentPanel, "ASSIGNED"); // Switch to assigned projects view
        });

buttonMap.get("Assignment Requests").addActionListener(e -> {
    freelancer.viewAssignmentRequests();
    // Refresh the projects list after handling requests
    ((DefaultTableModel) assignedTable.getModel()).setRowCount(0);
    projectManager.getAssignedProjects(freelancer.getId()).forEach(p -> {
        ((DefaultTableModel) assignedTable.getModel()).addRow(new Object[]{
            p.getProjectId(),
            p.getProjectName(),
            p.getProjectType(),
            String.format("$%.2f", p.getProjectRate()),
            p.getStatus(),
            p.getClientId()
        });
    });
});

        // Connect other buttons to their handler methods
        buttonMap.get("Track Time").addActionListener(e -> handleTimeTracking(freelancer, projectManager));
        buttonMap.get("Complete Project")
                .addActionListener(e -> handleProjectCompletion(freelancer, projectManager, assignedModel));
        buttonMap.get("Logout").addActionListener(e -> {
            frame.dispose(); // Close dashboard
            showLoginScreen(); // Show login screen
        });

        // Add all components to main panel
        mainPanel.add(sidebarContainer);
        mainPanel.add(headerPanel);
        mainPanel.add(statsPanel);
        mainPanel.add(contentPanel);
        layeredPane.add(mainPanel, JLayeredPane.PALETTE_LAYER); // Add main panel on top layer

        // Display the frame
        frame.setVisible(true);
    }

    /**
     * Creates a stylish statistics card with title and value
     * 
     * @param title     The title text to display
     * @param value     The statistic value to display
     * @param baseColor The base color to use for styling
     * @return A styled JPanel containing the statistic card
     */
    private JPanel createStylishStatCard(String title, String value, Color baseColor) {
        // Create panel with custom painting for rounded corners and background
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255, 220)); // Semi-transparent white
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Add a subtle color-matched border
                g2d.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 100));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            }
        };

        card.setOpaque(false);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Create title label at top of card
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(new Color(44, 62, 80)); // Dark blue-gray

        // Create value label (the actual statistic) with larger font
        JLabel valueLabel = new JLabel(value, JLabel.RIGHT);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(baseColor);

        // Add labels to card
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Creates a stylish table with custom rendering
     * 
     * @param model The table model containing data
     * @return A styled JTable instance
     */
    private JTable createStylishTable(DefaultTableModel model) {
        // Create table with zebra-striping effect
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component comp = super.prepareRenderer(renderer, row, column);

                // Apply zebra striping (alternating row colors)
                if (!isRowSelected(row)) {
                    comp.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 248, 255));
                }

                return comp;
            }
        };

        // Style the table header
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(52, 152, 219)); // Blue header
        table.getTableHeader().setForeground(Color.WHITE);

        // Style the table body
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(214, 234, 248)); // Light blue selection
        table.setSelectionForeground(new Color(44, 62, 80));
        table.setGridColor(new Color(230, 230, 230)); // Light gray grid
        table.setShowVerticalLines(false); // Hide vertical lines for cleaner look

        return table;
    }

    /**
     * Applies styling to a scroll pane
     * 
     * @param scrollPane The scroll pane to style
     */
    private void styleScrollPane(JScrollPane scrollPane) {
        // Remove border and make transparent
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        // Create a custom corner that matches header color
        JPanel corner = new JPanel();
        corner.setBackground(new Color(52, 152, 219)); // Match header blue
        scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, corner);
    }

    /**
     * Handles the time tracking functionality for projects
     * 
     * @param freelancer     The current freelancer user
     * @param projectManager The project manager for data operations
     */
    private void handleTimeTracking(Freelancer freelancer, ProjectManager projectManager) {
        // Get projects assigned to this freelancer
        List<Project> projects = projectManager.getAssignedProjects(freelancer.getId());

        // Check if freelancer has any assigned projects
        if (projects.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No assigned projects to track time!");
            return;
        }

        // Create options array for dropdown with project names and IDs
        String[] options = projects.stream()
                .map(p -> p.getProjectName() + " (" + p.getProjectId() + ")")
                .toArray(String[]::new);

        // Show project selection dialog
        String selected = (String) JOptionPane.showInputDialog(
                frame,
                "Select project to track time:",
                "Time Tracking",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);

        // Process selection if user didn't cancel
        if (selected != null) {
            // Extract project ID from selection string (format: "Project Name (ID)")
            int start = selected.lastIndexOf('(') + 1;
            int end = selected.lastIndexOf(')');
            if (start > 0 && end > start) {
                String projectId = selected.substring(start, end).trim();
                Project project = projectManager.getProjectById(projectId);

                if (project != null) {
                    // Get or create timer for this project
                    final Timer[] timerRef = new Timer[1];
                    timerRef[0] = project.getTimer();
                    if (timerRef[0] == null) {
                        timerRef[0] = new Timer();
                        project.setTimer(timerRef[0]);
                    }

                    // Create time tracking dialog
                    JDialog dialog = new JDialog(frame, "Tracking: " + project.getProjectName(), true);
                    dialog.setSize(400, 200);
                    dialog.setLayout(new BorderLayout());

                    // Add time display label
                    JLabel timeLabel = new JLabel("Time Tracked: 0.00 hrs", SwingConstants.CENTER);
                    timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
                    dialog.add(timeLabel, BorderLayout.CENTER);

                    // Create control buttons panel
                    JPanel controlPanel = new JPanel(new FlowLayout());

                    JButton startBtn = new JButton("Start");
                    JButton pauseBtn = new JButton("Pause");
                    JButton stopBtn = new JButton("Stop");

                    controlPanel.add(startBtn);
                    controlPanel.add(pauseBtn);
                    controlPanel.add(stopBtn);
                    dialog.add(controlPanel, BorderLayout.SOUTH);

                    // Create UI timer to update display every second
                    javax.swing.Timer displayTimer = new javax.swing.Timer(1000, e -> {
                        timeLabel.setText(String.format("Time Tracked: %.2f hrs", timerRef[0].getTotalTimeSpent()));
                    });

                    // Start button action
                    startBtn.addActionListener(e -> {
                        timerRef[0].start();
                        displayTimer.start();
                        startBtn.setEnabled(false);
                        pauseBtn.setEnabled(true);
                    });

                    // Pause button action
                    pauseBtn.addActionListener(e -> {
                        timerRef[0].pause();
                        displayTimer.stop();
                        startBtn.setEnabled(true);
                        pauseBtn.setEnabled(false);
                    });

                    // Stop button action
                    stopBtn.addActionListener(e -> {
                        timerRef[0].stop();
                        displayTimer.stop();
                        dialog.dispose();

                        // Save timer state and show summary
                        project.setTimer(timerRef[0]);
                        projectManager.updateProject(project);

                        // Display summary of tracked time
                        String summary = String.format(
                                "Project: %s\nLast session: %.2f hrs\nTotal time spent: %.2f hrs",
                                project.getProjectName(),
                                timerRef[0].getLastSessionDuration(),
                                timerRef[0].getTotalTimeSpent());
                        JOptionPane.showMessageDialog(frame, summary, "Time Summary", JOptionPane.INFORMATION_MESSAGE);
                    });

                    // Set initial button states based on timer status
                    startBtn.setEnabled(!timerRef[0].isRunning());
                    pauseBtn.setEnabled(timerRef[0].isRunning());

                    // Display dialog centered on main frame
                    dialog.setLocationRelativeTo(frame);
                    dialog.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(frame, "Project not found.");
                }
            }
        }
    }

    /**
     * Handles the process of marking a project as completed by a freelancer
     * 
     * @param freelancer     The freelancer who is completing the project
     * @param projectManager The project manager maintaining project data
     * @param model          The table model to update with refreshed project data
     */
    private void handleProjectCompletion(Freelancer freelancer, ProjectManager projectManager,
            DefaultTableModel model) {
        // Get all projects assigned to this freelancer
        List<Project> projects = projectManager.getAssignedProjects(freelancer.getId());
        // Check if freelancer has any assigned projects
        if (projects.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No assigned projects to complete!");
            return;
        }

        // Create a list of project options to display in the dropdown
        String[] options = projects.stream()
                .map(p -> p.getProjectName() + " (" + p.getProjectId() + ")")
                .toArray(String[]::new);

        // Display a dialog for the user to select which project to mark as completed
        String selected = (String) JOptionPane.showInputDialog(
                frame,
                "Select project to mark as completed:",
                "Complete Project",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);

        // Process the user's selection
        if (selected != null) {
            // Extract the project ID from the selected string (format: "Project Name (ID)")
            String projectId = selected.substring(selected.indexOf("(") + 1, selected.indexOf(")"));
            // Find the project by its ID
            Project project = projectManager.getProjectById(projectId);
            if (project != null) {
                // Mark the project as completed
                projectManager.markProjectAsCompleted(project);
                // Clear the current table data
                model.setRowCount(0); // Refresh assigned projects view
                // Repopulate the table with updated project data
                projectManager.getAssignedProjects(freelancer.getId())
                        .forEach(p -> model.addRow(new Object[] {
                                p.getProjectId(),
                                p.getProjectName(),
                                p.getProjectType(),
                                String.format("$%.2f", p.getProjectRate()),
                                p.getStatus().toString(),
                                p.getClientId()
                        }));
                // Inform the user that the action was successful
                JOptionPane.showMessageDialog(frame, "Project marked as completed!");
            }
        }
    }

    /**
     * Creates a custom styled button with hover effects and rounded corners
     * 
     * @param text       Text to display on the button
     * @param baseColor  Default background color of the button
     * @param hoverColor Color to display when mouse hovers over button
     * @return A styled JButton with custom UI
     */
    private JButton createStyledButton(String text, Color baseColor, Color hoverColor) {
        // Initialize the button with text
        JButton button = new JButton(text);
        // Remove the focus border for cleaner aesthetics
        button.setFocusPainted(false);
        // Set button font to bold and larger size
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        // Set text color to white
        button.setForeground(Color.WHITE);
        // Set initial background color
        button.setBackground(baseColor);
        // Add padding around the text (top, left, bottom, right)
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        // Change cursor to hand pointer when hovering
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Disable default content area filling to use custom painting
        button.setContentAreaFilled(false);
        // Make the button background opaque
        button.setOpaque(true);

        // Create custom UI with rounded corners and subtle drop shadow
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                // Create a Graphics2D object for enhanced rendering
                Graphics2D g2 = (Graphics2D) g.create();
                // Enable anti-aliasing for smoother edges
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = c.getWidth();
                int height = c.getHeight();

                // Create shadow effect (semi-transparent black with 30% opacity)
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(4, 4, width - 8, height - 8, 20, 20);

                // Draw the main button background with rounded corners
                g2.setColor(button.getBackground());
                g2.fillRoundRect(0, 0, width - 4, height - 4, 20, 20);

                // Call parent class to handle text rendering and other default behavior
                super.paint(g2, c);
                // Dispose of the Graphics2D object to free resources
                g2.dispose();
            }
        });

        // Add mouse event listeners for hover effects
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // Change background color when mouse enters
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Restore original background color when mouse exits
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    /**
     * Creates a styled button specifically for client interface with smaller font
     * size
     * Similar to createStyledButton but with different font settings
     * 
     * @param text       Text to display on the button
     * @param baseColor  Default background color of the button
     * @param hoverColor Color to display when mouse hovers over button
     * @return A styled JButton with custom UI for client interface
     */
    private JButton createStyledButtonClient(String text, Color baseColor, Color hoverColor) {
        // Initialize the button with text
        JButton button = new JButton(text);
        // Remove the focus border
        button.setFocusPainted(false);
        // Set smaller font size compared to standard buttons
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        // Set text color to white
        button.setForeground(Color.WHITE);
        // Set initial background color
        button.setBackground(baseColor);
        // Add padding around the text
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        // Change cursor to hand pointer when hovering
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Disable default content area filling
        button.setContentAreaFilled(false);
        // Make button background opaque
        button.setOpaque(true);

        // Create custom UI with rounded corners and subtle drop shadow
        button.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                // Create Graphics2D object for enhanced rendering
                Graphics2D g2 = (Graphics2D) g.create();
                // Enable anti-aliasing for smoother edges
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = c.getWidth();
                int height = c.getHeight();

                // Create shadow effect
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(4, 4, width - 8, height - 8, 20, 20);

                // Draw the main button background
                g2.setColor(button.getBackground());
                g2.fillRoundRect(0, 0, width - 4, height - 4, 20, 20);

                // Call parent class for default rendering behavior
                super.paint(g2, c);
                // Free resources
                g2.dispose();
            }
        });

        // Add mouse event listeners for hover effects
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // Change background color when mouse enters
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Restore original background color when mouse exits
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    /**
     * Sets up custom keyboard focus traversal between text fields
     * Allows using arrow keys to navigate between username and password fields
     * 
     * @param userText     The username text field
     * @param passwordText The password text field
     */
    private void setupFocusTraversal(JTextField userText, JPasswordField passwordText) {
        // Disable default up arrow key behavior in username field
        InputMap userInputMap = userText.getInputMap(JComponent.WHEN_FOCUSED);
        userInputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "none");

        // Disable default down arrow key behavior in password field
        InputMap passInputMap = passwordText.getInputMap(JComponent.WHEN_FOCUSED);
        passInputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "none");

        // Set up custom forward focus traversal (username -> password) using down arrow
        Set<AWTKeyStroke> forwardKeys = new HashSet<>(userText.getFocusTraversalKeys(
                KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS));
        forwardKeys.add(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0));
        userText.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, forwardKeys);

        // Set up custom backward focus traversal (password -> username) using up arrow
        Set<AWTKeyStroke> backwardKeys = new HashSet<>(passwordText.getFocusTraversalKeys(
                KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS));
        backwardKeys.add(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0));
        passwordText.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, backwardKeys);
    }

}

/**
 * Custom ScrollBar UI implementation for consistent and styled scrollbars
 * Extends BasicScrollBarUI to provide custom rendering
 */
class CustomScrollBarUI extends BasicScrollBarUI {

    /**
     * Configures the colors used for the scrollbar components.
     * Override from BasicScrollBarUI to set custom colors.
     */
    @Override
    protected void configureScrollBarColors() {
        // Set the thumb color to a medium blue with full opacity
        this.thumbColor = new Color(94, 174, 227, 255);

        // Set the track color to a light gray with partial transparency
        this.trackColor = new Color(230, 230, 230, 100);
    }

    /**
     * Customizes the appearance of the scrollbar thumb.
     * Override from BasicScrollBarUI to draw a rounded rectangle instead of the
     * default thumb.
     * 
     * @param g           The Graphics context to paint with
     * @param c           The JComponent being painted (the scrollbar)
     * @param thumbBounds The dimensions of the thumb area to paint
     */
    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
        // Create a copy of the Graphics object to avoid affecting other painting
        // operations
        Graphics2D g2 = (Graphics2D) g.create();

        // Set the color defined in configureScrollBarColors()
        g2.setColor(thumbColor);

        // Draw a filled rounded rectangle with 10-pixel corner radius
        g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, 10, 10);

        // Clean up the Graphics object to free resources
        g2.dispose();
    }

    /**
     * Customizes the appearance of the scrollbar track.
     * Override from BasicScrollBarUI to draw a rounded rectangle instead of the
     * default track.
     * 
     * @param g           The Graphics context to paint with
     * @param c           The JComponent being painted (the scrollbar)
     * @param trackBounds The dimensions of the track area to paint
     */
    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
        // Create a copy of the Graphics object to avoid affecting other painting
        // operations
        Graphics2D g2 = (Graphics2D) g.create();

        // Set the color defined in configureScrollBarColors()
        g2.setColor(trackColor);

        // Draw a filled rounded rectangle with 10-pixel corner radius
        g2.fillRoundRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height, 10, 10);

        // Clean up the Graphics object to free resources
        g2.dispose();
    }
}