package com.turtleid;

import com.turtleid.agents.VisionAgent;
import com.turtleid.models.TurtleContext;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class AppGUI extends JFrame {
    private JLabel imageLabel;
    private JLabel resultLabel;

    public AppGUI() {

        setTitle("Kaplumbağa Tanımlama Sistemi - Ajan Mimarisi");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(15, 23, 42));
        setLayout(new BorderLayout());


        JLabel titleLabel = new JLabel("Yapay Zeka Destekli Kaplumbağa Tanıma", SwingConstants.CENTER);
        titleLabel.setForeground(new Color(56, 189, 248));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        imageLabel = new JLabel("Fotoğraf yüklemek için aşağıdaki butona tıklayın...", SwingConstants.CENTER);
        imageLabel.setForeground(Color.LIGHT_GRAY);
        imageLabel.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        add(imageLabel, BorderLayout.CENTER);


        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(15, 23, 42));
        bottomPanel.setLayout(new GridLayout(2, 1, 10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 30, 50));

        JButton uploadButton = new JButton("📷 Fotoğraf Seç ve Analiz Et");
        uploadButton.setBackground(new Color(16, 185, 129));
        uploadButton.setForeground(Color.WHITE);
        uploadButton.setFont(new Font("Segoe UI", Font.BOLD, 18));
        uploadButton.setFocusPainted(false);
        uploadButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        resultLabel = new JLabel("Durum: Resim bekleniyor...", SwingConstants.CENTER);
        resultLabel.setForeground(new Color(250, 204, 21));
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));


        uploadButton.addActionListener(e -> selectAndProcessImage());

        bottomPanel.add(uploadButton);
        bottomPanel.add(resultLabel);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void selectAndProcessImage() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {

                ImageIcon icon = new ImageIcon(new ImageIcon(selectedFile.getAbsolutePath()).getImage().getScaledInstance(400, 300, Image.SCALE_SMOOTH));
                imageLabel.setIcon(icon);
                imageLabel.setText("");


                File destFile = new File("test_kaplumbaga.jpg");
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                resultLabel.setText("Yapay Zeka Analiz Ediyor... Lütfen Bekleyin.");
                resultLabel.setForeground(Color.ORANGE);


                new Thread(() -> {
                    try {
                        TurtleContext context = new TurtleContext();
                        context.setPreProcessed(true);

                        VisionAgent visionAgent = new VisionAgent();
                        visionAgent.process(context);


                        SwingUtilities.invokeLater(() -> {
                            double conf = context.getConfidenceScore() * 100;
                            String tId = context.getTurtleId();


                            String species = "Deniz Kaplumbağası (Caretta / Chelonia)";

                            if (context.getConfidenceScore() >= 0.50) {
                                resultLabel.setText("✅ YÜKSEK EŞLEŞME: " + tId + " | " + species + " (Güven: %" + String.format("%.2f", conf) + ")");
                                resultLabel.setForeground(new Color(16, 185, 129)); // Yeşil
                            } else {

                                resultLabel.setText("⚠️ OLASI EŞLEŞME: " + tId + " | " + species + " (Güven: %" + String.format("%.2f", conf) + ")");
                                resultLabel.setForeground(new Color(250, 204, 21)); // Uyarı Sarısı
                            }
                        });
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> resultLabel.setText("HATA: Python Yapay Zeka Sunucusu Açık Değil!"));
                    }
                }).start();

            } catch (Exception ex) {
                resultLabel.setText("Resim yüklenirken bir hata oluştu!");
            }
        }
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppGUI gui = new AppGUI();
            gui.setLocationRelativeTo(null);
            gui.setVisible(true);
        });
    }
}
