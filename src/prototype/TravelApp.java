package prototype;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.time.LocalDateTime;

import java.util.Properties;
import java.util.Random;

import java.io.FileInputStream;
public class TravelApp {

    // JDBC credentials
   
   
   JFrame frame;
    String aadhaar, phone, otpGenerated;
    String userType;
    double startLat, startLong, endLat, endLong;
    double distanceTravelled;
    LocalDateTime tripDateTime;

    Connection conn;

    public static void main(String[] args) {
        // Run the app
        SwingUtilities.invokeLater(() -> {
            try {
                TravelApp app = new TravelApp();
                app.initDBConnection();
                app.showLoginPage();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    void initDBConnection() throws Exception {
        Properties props = new Properties();
        FileInputStream fis = new FileInputStream("db.properties");
        props.load(fis);
        String DRIVER = props.getProperty("db.driver");
        String DB_URL = props.getProperty("db.url");
        String USER = props.getProperty("db.user");
        String PASS = props.getProperty("db.password");
        Class.forName(DRIVER);
        conn = DriverManager.getConnection(DB_URL, USER, PASS);
    }

    // Login page: input Aadhaar and Phone number
    void showLoginPage() {
        frame = new JFrame("Travel App Login");
        frame.setSize(500, 500);
        frame.setBackground(Color.BLUE);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel titleLabel = new JLabel("Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 30));
        titleLabel.setBounds(200, 30, 100, 40);
        frame.add(titleLabel);

        JLabel aadhaarLabel = new JLabel("Aadhaar Number:");
        aadhaarLabel.setBounds(100, 100, 150, 25);
        frame.add(aadhaarLabel);

        JTextField aadhaarField = new JTextField();
        aadhaarField.setBounds(250, 100, 150, 25);
        frame.add(aadhaarField);

        JLabel phoneLabel = new JLabel("Phone Number:");
        phoneLabel.setBounds(100, 150, 150, 25);
        frame.add(phoneLabel);

        JTextField phoneField = new JTextField();
        phoneField.setBounds(250, 150, 150, 25);
        frame.add(phoneField);

        JButton loginButton = new JButton("Send OTP");
        loginButton.setBackground(Color.BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setBounds(190, 220, 120, 40);
        frame.add(loginButton);

        JLabel errorLabel = new JLabel("");
        errorLabel.setForeground(Color.RED);
        errorLabel.setBounds(100, 270, 350, 25);
        frame.add(errorLabel);

        loginButton.addActionListener(e -> {
            aadhaar = aadhaarField.getText().trim();
            phone = phoneField.getText().trim();

            if (!aadhaar.matches("\\d{12}")) {
                errorLabel.setText("Enter a valid 12-digit Aadhaar number.");
                return;
            }
            if (!phone.matches("\\d{10,15}")) {
                errorLabel.setText("Enter a valid phone number (10-15 digits).");
                return;
            }

            try {
                saveUserToDB(aadhaar, phone); // Save user to DB (Users table)
                generateAndShowOTPWindow();
            } catch (Exception ex) {
                ex.printStackTrace();
                errorLabel.setText("Database error: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    void saveUserToDB(String aadhaar, String phone) throws SQLException {
        String insertUser = "INSERT IGNORE INTO Users (Aadhaar, Phone) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertUser)) {
            ps.setString(1, aadhaar);
            ps.setString(2, phone);
            ps.executeUpdate();
        }
    }

    // OTP window generation and verification
    void generateAndShowOTPWindow() {
        otpGenerated = String.format("%06d", new Random().nextInt(1000000)); // 6 digit OTP
        System.out.println("Generated OTP (for debug): " + otpGenerated);

        JFrame otpFrame = new JFrame("OTP Verification");
        otpFrame.setSize(400, 300);
        otpFrame.setLayout(null);
        otpFrame.setLocationRelativeTo(frame);
        
        JLabel infoLabel = new JLabel("Enter OTP sent to your phone:");
        JLabel genOtp=new JLabel(otpGenerated);
        infoLabel.setBounds(100, 50, 200, 25);
        genOtp.setBounds(100,10,200,25);
        otpFrame.add(genOtp);        
        otpFrame.add(infoLabel);

        JTextField otpField = new JTextField();
        otpField.setBounds(100, 90, 200, 30);
        otpFrame.add(otpField);

        JLabel msgLabel = new JLabel("");
        msgLabel.setForeground(Color.RED);
        msgLabel.setBounds(100, 130, 250, 25);
        otpFrame.add(msgLabel);

        JButton verifyBtn = new JButton("Verify OTP");
        verifyBtn.setBounds(140, 180, 120, 40);
        otpFrame.add(verifyBtn);

        verifyBtn.addActionListener(ae -> {
            String enteredOtp = otpField.getText().trim();
            if (enteredOtp.equals(otpGenerated)) {
                otpFrame.dispose();
                frame.dispose();
                showUserTypePage();
            } else {
                msgLabel.setText("Incorrect OTP. Please try again.");
            }
        });

        otpFrame.setVisible(true);
        otpFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    // Page to select user type: Regular user or Tourist
    void showUserTypePage() {
        JFrame userTypeFrame = new JFrame("Select User Type");
        userTypeFrame.setBackground(Color.BLUE);
        userTypeFrame.setSize(500, 500);
        userTypeFrame.setLayout(null);
        userTypeFrame.setLocationRelativeTo(null);

        JLabel questionLabel = new JLabel("Are you a Regular user or Tourist?");
        questionLabel.setFont(new Font("Arial", Font.BOLD, 20));
        questionLabel.setBounds(90, 100, 350, 30);
        userTypeFrame.add(questionLabel);

        String[] options = {"Regular user", "Tourist"};
        JComboBox<String> userTypeComboBox = new JComboBox<>(options);
        userTypeComboBox.setBounds(170, 160, 150, 30);
        userTypeFrame.add(userTypeComboBox);

        JButton nextBtn = new JButton("Next");
        nextBtn.setBounds(200, 240, 100, 40);
        userTypeFrame.add(nextBtn);

        nextBtn.addActionListener(e -> {
            userType = (String) userTypeComboBox.getSelectedItem();
            userTypeFrame.dispose();
            showStartPage();
        });

        userTypeFrame.setVisible(true);
        userTypeFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    // Start page with Start button (green)
    void showStartPage() {
        JFrame startFrame = new JFrame("Trip Start");
        startFrame.setSize(500, 500);
        startFrame.setLayout(null);
        startFrame.setLocationRelativeTo(null);

        JLabel startLabel = new JLabel("Click Start to begin your trip");
        startLabel.setFont(new Font("Arial", Font.BOLD, 25));
        startLabel.setBounds(110, 150, 300, 40);
        startFrame.add(startLabel);

        JButton startBtn = new JButton("Start");
        startBtn.setBounds(200, 300, 100, 50);
        startBtn.setBackground(new Color(0, 153, 0)); // green
        startBtn.setForeground(Color.WHITE);
        startFrame.add(startBtn);

        startBtn.addActionListener(e -> {
            // Initialize random start coordinates
            Random r = new Random();
            startLat = 10 + r.nextDouble() * 80;  // Latitude from 10 to 90 approx
            startLong = 10 + r.nextDouble() * 80; // Longitude from 10 to 90 approx
            tripDateTime = LocalDateTime.now(); // system time

            startFrame.dispose();
            showEndPage();
        });

        startFrame.setVisible(true);
        startFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    // End page with End button (red)
    void showEndPage() {
        JFrame endFrame = new JFrame("Trip End");
        endFrame.setSize(500, 500);
        endFrame.setLayout(null);
        endFrame.setLocationRelativeTo(null);

        JLabel endLabel = new JLabel("Click End to finish your trip");
        endLabel.setFont(new Font("Arial", Font.BOLD, 25));
        endLabel.setBounds(110, 150, 300, 40);
        endFrame.add(endLabel);

        JButton endBtn = new JButton("End");
        endBtn.setBounds(200, 300, 100, 50);
        endBtn.setBackground(Color.RED);
        endBtn.setForeground(Color.WHITE);
        endFrame.add(endBtn);

        endBtn.addActionListener(e -> {
            // Initialize random end coordinates
            Random r = new Random();
            endLat = 10 + r.nextDouble() * 80;
            endLong = 10 + r.nextDouble() * 80;

            // Calculate distance (Haversine formula simplified approximation)
            distanceTravelled = distance(startLat, startLong, endLat, endLong);

            endFrame.dispose();
            showReviewPage();
        });

        endFrame.setVisible(true);
        endFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    // Calculate distance between two coordinates (in km)
    static double distance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2)
                * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    // Trip review page 1 to 5 using JButton scale
    void showReviewPage() {
        JFrame reviewFrame = new JFrame("Trip Review");
        reviewFrame.setSize(500, 500);
        reviewFrame.setLayout(null);
        reviewFrame.setLocationRelativeTo(null);

        JLabel questionLabel = new JLabel("Please rate your trip (1 to 5):");
        questionLabel.setFont(new Font("Arial", Font.BOLD, 20));
        questionLabel.setBounds(130, 100, 300, 30);
        reviewFrame.add(questionLabel);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBounds(100, 170, 300, 50);
        buttonPanel.setLayout(new GridLayout(1, 5, 15, 10));
        reviewFrame.add(buttonPanel);

        for (int i = 1; i <= 5; i++) {
            int score = i;
            JButton btn = new JButton(String.valueOf(i));
            btn.setFont(new Font("Arial", Font.BOLD, 20));
            btn.addActionListener(e -> {
                reviewFrame.dispose();
                saveTripInfo(score);
                showRewardPage();
            });
            buttonPanel.add(btn);
        }

        reviewFrame.setVisible(true);
        reviewFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    // Save the trip info to database
    void saveTripInfo(int review) {
        try {
            String insertTrip = "INSERT INTO Trips (Aadhaar, UserType, TripDateTime, OriginLat, OriginLong, DestinationLat, DestinationLong, Distance, Review, Reward) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(insertTrip);
            ps.setString(1, aadhaar);
            ps.setString(2, userType);
            ps.setTimestamp(3, Timestamp.valueOf(tripDateTime));
            ps.setDouble(4, startLat);
            ps.setDouble(5, startLong);
            ps.setDouble(6, endLat);
            ps.setDouble(7, endLong);
            ps.setDouble(8, distanceTravelled);
            ps.setInt(9, review);

            String reward = calculateReward(distanceTravelled);
            ps.setString(10, reward);

            ps.executeUpdate();
            ps.close();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Calculate reward based on distance travelled
    String calculateReward(double distance) {
        if (distance > 50) return "Gold Reward";
        else if (distance > 20) return "Silver Reward";
        else if (distance > 5) return "Bronze Reward";
        else return "Thank you for travelling!";
    }

    // Show reward in golden color window
    void showRewardPage() {
        JFrame rewardFrame = new JFrame("Reward");
        rewardFrame.setSize(500, 500);
        rewardFrame.setLocationRelativeTo(null);

        // Background golden color
        rewardFrame.getContentPane().setBackground(new Color(255, 215, 0));

        rewardFrame.setLayout(new BorderLayout());

        JLabel rewardLabel = new JLabel("<html><center>Thank you for travelling!<br>Distance Travelled: "
                + String.format("%.2f km", distanceTravelled) + "<br>Reward: " + calculateReward(distanceTravelled) + "</center></html>", SwingConstants.CENTER);
        rewardLabel.setFont(new Font("Georgia", Font.BOLD, 24));
        rewardLabel.setForeground(Color.BLACK);
        rewardFrame.add(rewardLabel, BorderLayout.CENTER);

        rewardFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        rewardFrame.setVisible(true);
        rewardFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

}

