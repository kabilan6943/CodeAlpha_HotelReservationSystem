import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.util.List;

// --- CORE MODELS (OOP) ---
class Room implements Serializable {
    String number;
    String category; // Standard, Deluxe, Suite
    double price;
    boolean isBooked;

    public Room(String number, String category, double price) {
        this.number = number;
        this.category = category;
        this.price = price;
        this.isBooked = false;
    }
}

class Booking implements Serializable {
    String guestName;
    Room room;
    String date;

    public Booking(String guestName, Room room, String date) {
        this.guestName = guestName;
        this.room = room;
        this.date = date;
    }
}

// --- MAIN SYSTEM ---
public class HotelSystem extends JFrame {
    private List<Room> rooms = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private JTextArea displayArea;
    private final String FILE_NAME = "hotel_data.dat";

    public HotelSystem() {
        initializeRooms();
        loadData();
        setupGUI();
    }

    private void initializeRooms() {
        rooms.add(new Room("101", "Standard", 100.0));
        rooms.add(new Room("102", "Standard", 100.0));
        rooms.add(new Room("201", "Deluxe", 200.0));
        rooms.add(new Room("202", "Deluxe", 200.0));
        rooms.add(new Room("301", "Suite", 500.0));
    }

    private void setupGUI() {
        setTitle("LuxeStay Hotel Reservation System");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        displayArea = new JTextArea();
        displayArea.setEditable(false);
        add(new JScrollPane(displayArea), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 4));
        JButton viewBtn = new JButton("View Rooms");
        JButton bookBtn = new JButton("Book Room");
        JButton cancelBtn = new JButton("Cancel");
        JButton exitBtn = new JButton("Save & Exit");

        btnPanel.add(viewBtn);
        btnPanel.add(bookBtn);
        btnPanel.add(cancelBtn);
        btnPanel.add(exitBtn);
        add(btnPanel, BorderLayout.SOUTH);

        // Listeners
        viewBtn.addActionListener(e -> updateDisplay());
        bookBtn.addActionListener(e -> handleBooking());
        cancelBtn.addActionListener(e -> handleCancellation());
        exitBtn.addActionListener(e -> { saveData(); System.exit(0); });

        updateDisplay();
    }

    private void updateDisplay() {
        StringBuilder sb = new StringBuilder("--- ROOM AVAILABILITY ---\n");
        for (Room r : rooms) {
            sb.append(String.format("Room %s [%s] - $%.2f - %s\n", 
                r.number, r.category, r.price, r.isBooked ? "BOOKED" : "AVAILABLE"));
        }
        displayArea.setText(sb.toString());
    }

    private void handleBooking() {
        String name = JOptionPane.showInputDialog("Enter Guest Name:");
        String roomNum = JOptionPane.showInputDialog("Enter Room Number (e.g. 101, 201):");

        for (Room r : rooms) {
            if (r.number.equals(roomNum) && !r.isBooked) {
                // Payment Simulation
                int confirm = JOptionPane.showConfirmDialog(null, 
                    "Total Price: $" + r.price + "\nProceed to Payment?", "Payment", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    r.isBooked = true;
                    bookings.add(new Booking(name, r, "2025-12-28"));
                    JOptionPane.showMessageDialog(null, "Booking Successful for " + name);
                    updateDisplay();
                }
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "Room not available or doesn't exist.");
    }

    private void handleCancellation() {
        String roomNum = JOptionPane.showInputDialog("Enter Room Number to Cancel:");
        bookings.removeIf(b -> b.room.number.equals(roomNum));
        for (Room r : rooms) {
            if (r.number.equals(roomNum)) r.isBooked = false;
        }
        JOptionPane.showMessageDialog(null, "Reservation Cancelled.");
        updateDisplay();
    }

    // --- FILE I/O ---
    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(rooms);
            oos.writeObject(bookings);
        } catch (IOException e) { e.printStackTrace(); }
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        File f = new File(FILE_NAME);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            rooms = (List<Room>) ois.readObject();
            bookings = (List<Booking>) ois.readObject();
        } catch (Exception e) { System.out.println("No existing data found. Starting fresh."); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelSystem().setVisible(true));
    }
}
/*  Run this Code as,
    javac HotelSystem.java
    java HotelSystem */