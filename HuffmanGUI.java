package File_compressor_using_HuffmanCode;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;

public class HuffmanGUI extends JFrame {
    private JTextField sourceFileField;
    private JTextField destinationFileField;
    private JTextArea logArea;
    private JProgressBar progressBar;
    private JButton compressButton;
    private JButton decompressButton;
    private JButton clearLogButton;
    
    // Colors for modern look
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color ERROR_COLOR = new Color(231, 76, 60);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    
    public HuffmanGUI() {
        initializeGUI();
    }
    
    private void initializeGUI() {
        setTitle("Huffman Compression Tool - Student Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Set application icon and close behavior
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                System.exit(0);
            }
        });
        
        //main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header Panel
        JPanel headerPanel = createHeaderPanel();
        
        // File Selection Panel
        JPanel filePanel = createFileSelectionPanel();
        
        // Control Panel
        JPanel controlPanel = createControlPanel();
        
        // Log Panel
        JPanel logPanel = createLogPanel();
        
        // Progress Panel
        JPanel progressPanel = createProgressPanel();
        
        // Assemble main layout
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(filePanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setOpaque(false);
        bottomPanel.add(controlPanel, BorderLayout.NORTH);
        bottomPanel.add(progressPanel, BorderLayout.CENTER);
        bottomPanel.add(logPanel, BorderLayout.SOUTH);
        
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        logMessage("Huffman Compression Tool initialized successfully!", true);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Huffman Compression Tool");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);
        
        JLabel subtitleLabel = new JLabel("Compress and decompress files using Huffman coding algorithm");
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitleLabel.setForeground(Color.GRAY);
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        
        panel.add(titlePanel);
        return panel;
    }
    
    private JPanel createFileSelectionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 2), 
            "File Selection", 
            0, 0, 
            new Font("Arial", Font.BOLD, 14), 
            PRIMARY_COLOR
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Source file
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Source File:"), gbc);
        
        sourceFileField = new JTextField(30);
        sourceFileField.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(sourceFileField, gbc);
        
        JButton browseSourceBtn = createStyledButton("Browse", PRIMARY_COLOR);
        browseSourceBtn.addActionListener(e -> browseFile(sourceFileField, "Select Source File", true));
        gbc.gridx = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(browseSourceBtn, gbc);
        
        // Destination file
        gbc.gridx = 0; gbc.gridy = 1; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Destination File:"), gbc);
        
        destinationFileField = new JTextField(30);
        destinationFileField.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(destinationFileField, gbc);
        
        JButton browseDestBtn = createStyledButton("Browse", PRIMARY_COLOR);
        browseDestBtn.addActionListener(e -> browseFile(destinationFileField, "Select Destination File", false));
        gbc.gridx = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panel.add(browseDestBtn, gbc);
        
        return panel;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setOpaque(false);
        
        compressButton = createStyledButton("Compress File", SUCCESS_COLOR);
        compressButton.addActionListener(new CompressActionListener());
        
        decompressButton = createStyledButton("Decompress File", SECONDARY_COLOR);
        decompressButton.addActionListener(new DecompressActionListener());
        
        clearLogButton = createStyledButton("Clear Log", Color.GRAY);
        clearLogButton.addActionListener(e -> {
            logArea.setText("");
            logMessage("Log cleared.", true);
        });
        
        panel.add(compressButton);
        panel.add(decompressButton);
        panel.add(clearLogButton);
        
        return panel;
    }
    
    private JPanel createProgressPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("Ready");
        progressBar.setForeground(PRIMARY_COLOR);
        
        panel.add(progressBar, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR, 1), 
            "Activity Log", 
            0, 0, 
            new Font("Arial", Font.BOLD, 12), 
            PRIMARY_COLOR
        ));
        
        logArea = new JTextArea(8, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        logArea.setBackground(Color.WHITE);
        logArea.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void browseFile(JTextField field, String title, boolean isOpen) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle(title);
        
        if (isOpen) {
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        } else {
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        }
        
        int result = isOpen ? fileChooser.showOpenDialog(this) : fileChooser.showSaveDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            field.setText(selectedFile.getAbsolutePath());
            logMessage("Selected file: " + selectedFile.getName(), true);
        }
    }
    
    private void logMessage(String message, boolean isSuccess) {
        String timestamp = java.time.LocalTime.now().toString().substring(0, 8);
        String status = isSuccess ? "[INFO]" : "[ERROR]";
        String logEntry = String.format("[%s] %s %s%n", timestamp, status, message);
        
        SwingUtilities.invokeLater(() -> {
            logArea.append(logEntry);
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    
    private class CompressActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String sourcePath = sourceFileField.getText().trim();
            String destPath = destinationFileField.getText().trim();
            
            if (sourcePath.isEmpty() || destPath.isEmpty()) {
                logMessage("Please select both source and destination files.", false);
                return;
            }
            
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setIndeterminate(true);
                        progressBar.setString("Compressing...");
                        compressButton.setEnabled(false);
                        decompressButton.setEnabled(false);
                    });
                    
                    try {
                        File sourceFile = new File(sourcePath);
                        long originalSize = sourceFile.length();
                        
                        HuffCompression.compress(sourcePath, destPath);
                        
                        File compressedFile = new File(destPath);
                        long compressedSize = compressedFile.length();
                        double compressionRatio = (double) compressedSize / originalSize * 100;
                        
                        logMessage("Compression completed successfully!", true);
                        logMessage(String.format("Original size: %d bytes", originalSize), true);
                        logMessage(String.format("Compressed size: %d bytes (%.1f%% of original)", 
                                compressedSize, compressionRatio), true);
                        
                    } catch (Exception ex) {
                        logMessage("Compression failed: " + ex.getMessage(), false);
                        ex.printStackTrace();
                    }
                    
                    return null;
                }
                
                @Override
                protected void done() {
                    progressBar.setIndeterminate(false);
                    progressBar.setString("Ready");
                    compressButton.setEnabled(true);
                    decompressButton.setEnabled(true);
                }
            };
            
            worker.execute();
        }
    }
    
    private class DecompressActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String sourcePath = sourceFileField.getText().trim();
            String destPath = destinationFileField.getText().trim();
            
            if (sourcePath.isEmpty() || destPath.isEmpty()) {
                logMessage("Please select both source and destination files.", false);
                return;
            }
            
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    SwingUtilities.invokeLater(() -> {
                        progressBar.setIndeterminate(true);
                        progressBar.setString("Decompressing...");
                        compressButton.setEnabled(false);
                        decompressButton.setEnabled(false);
                    });
                    
                    try {
                        HuffCompression.decompress(sourcePath, destPath);
                        logMessage("Decompression completed successfully!", true);
                        
                        File decompressedFile = new File(destPath);
                        logMessage(String.format("Decompressed file size: %d bytes", decompressedFile.length()), true);
                        
                    } catch (Exception ex) {
                        logMessage("Decompression failed: " + ex.getMessage(), false);
                        ex.printStackTrace();
                    }
                    
                    return null;
                }
                
                @Override
                protected void done() {
                    progressBar.setIndeterminate(false);
                    progressBar.setString("Ready");
                    compressButton.setEnabled(true);
                    decompressButton.setEnabled(true);
                }
            };
            
            worker.execute();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HuffmanGUI().setVisible(true);
        });
    }
}