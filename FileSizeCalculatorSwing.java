import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.Files;
import java.text.DecimalFormat;

public class FileSizeCalculatorSwing extends JFrame implements ActionListener {

    private JButton selectButton;
    private JTextArea resultArea;
    private JLabel titleLabel;

    public FileSizeCalculatorSwing() {

        setTitle("Algonive - File Size Calculator");
        setSize(600, 500);
        setMinimumSize(new Dimension(600, 480));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Root panel with padding and subtle background color
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));
        rootPanel.setBackground(new Color(245, 247, 250));

        // Header section with title and subtitle
        titleLabel = new JLabel("File Size Calculator for Documents", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(40, 40, 55));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        JLabel subtitleLabel = new JLabel("Analyze file size, word count, and more in a single glance.", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(90, 96, 110));
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(new JSeparator());

        selectButton = new JButton("Select File");
        selectButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        selectButton.setFocusPainted(false);
        selectButton.setBackground(new Color(33, 150, 243));
        selectButton.setForeground(Color.WHITE);
        selectButton.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        selectButton.addActionListener(this);

        resultArea = new JTextArea();
        resultArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setMargin(new Insets(10, 12, 10, 12));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 234)),
                "Analysis Report",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.ABOVE_TOP,
                new Font("Segoe UI", Font.PLAIN, 12),
                new Color(90, 96, 110)
        ));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        JLabel hintLabel = new JLabel("Select a document file to generate a detailed report.");
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hintLabel.setForeground(new Color(120, 126, 140));
        hintLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(selectButton);

        bottomPanel.add(hintLabel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        rootPanel.add(headerPanel, BorderLayout.NORTH);
        rootPanel.add(scrollPane, BorderLayout.CENTER);
        rootPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(rootPanel);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        JFileChooser chooser = new JFileChooser();

        int option = chooser.showOpenDialog(this);

        if(option == JFileChooser.APPROVE_OPTION){

            File file = chooser.getSelectedFile();

            analyzeFile(file);
        }
    }

    private void analyzeFile(File file){

        try {

            long fileSizeBytes = file.length();
            double fileSizeKB = fileSizeBytes / 1024.0;
            double fileSizeMB = fileSizeKB / 1024.0;

            DecimalFormat df = new DecimalFormat("#.##");

            String content = new String(Files.readAllBytes(file.toPath()));
            int characterCount = content.length();

            String trimmedContent = content.trim();
            String[] words = trimmedContent.isEmpty() ? new String[0] : trimmedContent.split("\\s+");

            int wordCount = words.length;

            String longestWord = "";

            for(String word : words){

                if(word.length() > longestWord.length()){

                    longestWord = word;
                }
            }

            double avgWordLength = 0;

            if(wordCount > 0){

                avgWordLength = (double) characterCount / wordCount;
            }

            resultArea.setText("");

            resultArea.append("===== FILE ANALYSIS REPORT =====\n\n");

            resultArea.append("File Name : " + file.getName() + "\n");
            resultArea.append("File Path : " + file.getAbsolutePath() + "\n\n");

            String fileSizeDisplay = (fileSizeKB < 1024)
                    ? df.format(fileSizeKB) + " KB"
                    : df.format(fileSizeMB) + " MB";

            resultArea.append("--------------- FILE SIZE ---------------\n");
            resultArea.append("                 " + fileSizeDisplay + "\n");
            resultArea.append("-----------------------------------------\n\n");

            resultArea.append("Word Count       : " + wordCount);

            resultArea.append("\nCharacter Count: " + characterCount);

            resultArea.append("\nLongest Word   : " + longestWord);

            resultArea.append("\nAverage Word Length: " + df.format(avgWordLength));

        }

        catch(Exception ex){

            JOptionPane.showMessageDialog(this,"Error reading file");
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            // Use a modern look and feel if available (e.g., Nimbus)
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // Fallback to default look and feel
            }

            new FileSizeCalculatorSwing();
        });
    }
}
