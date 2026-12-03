import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class HotelGUI extends JFrame {

    private final HotelService service = new HotelService();

    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"STANDARD", "DELUXE", "SUITE"});
    private final JTextField nameField = new JTextField(15);
    private final JTextField phoneField = new JTextField(15);
    private final JTextField nightsField = new JTextField(15);
    private final JCheckBox memberBox = new JCheckBox("Member");
    private final JTextField roomNoField = new JTextField(15);
    private final JTextArea output = new JTextArea(8, 30);

    public HotelGUI() {
        super("Hotel Management System");

        service.addRoom(new Room(101, "STANDARD"));
        service.addRoom(new Room(102, "STANDARD"));
        service.addRoom(new Room(201, "DELUXE"));
        service.addRoom(new Room(202, "DELUXE"));
        service.addRoom(new Room(301, "SUITE"));

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        form.add(new JLabel("Room type:"));        form.add(typeBox);
        form.add(new JLabel("Guest name:"));       form.add(nameField);
        form.add(new JLabel("Phone (11 digit):")); form.add(phoneField);
        form.add(new JLabel("Nights (1-30):"));    form.add(nightsField);
        form.add(new JLabel(""));                  form.add(memberBox);
        form.add(new JLabel("Room no (cancel):")); form.add(roomNoField);
        add(form, BorderLayout.NORTH);

        JButton bookBtn = new JButton("Book Room");
        JButton cancelBtn = new JButton("Cancel Booking");
        JButton billBtn = new JButton("Calculate Bill");
        JButton clearBtn = new JButton("Clear");

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(bookBtn);
        buttons.add(cancelBtn);
        buttons.add(billBtn);
        buttons.add(clearBtn);

        output.setEditable(false);
        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        center.add(buttons, BorderLayout.NORTH);
        center.add(new JScrollPane(output), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        bookBtn.addActionListener(e -> bookRoom());
        cancelBtn.addActionListener(e -> cancelRoom());
        billBtn.addActionListener(e -> showBill());
        clearBtn.addActionListener(e -> clearAll());

        pack();
        setLocationRelativeTo(null);
    }

    private void bookRoom() {
        try {
            int nights = Integer.parseInt(nightsField.getText().trim());
            LocalDate today = LocalDate.now();
            int room = service.bookRoom(
                    (String) typeBox.getSelectedItem(),
                    nameField.getText(),
                    phoneField.getText(),
                    today, today.plusDays(nights), today);
            output.append("Booked! Room number: " + room + "\n");
        } catch (NumberFormatException ex) {
            output.append("Error: Nights must be a number\n");
        } catch (Exception ex) {
            output.append("Error: " + ex.getMessage() + "\n");
        }
    }

    private void cancelRoom() {
        try {
            int no = Integer.parseInt(roomNoField.getText().trim());
            service.cancelBooking(no);
            output.append("Booking cancelled for room " + no + "\n");
        } catch (NumberFormatException ex) {
            output.append("Error: Room number must be a number\n");
        } catch (Exception ex) {
            output.append("Error: " + ex.getMessage() + "\n");
        }
    }

    private void showBill() {
        try {
            int nights = Integer.parseInt(nightsField.getText().trim());
            double bill = HotelBilling.calculateBill(
                    (String) typeBox.getSelectedItem(), nights, memberBox.isSelected());
            output.append("Bill: " + bill + " taka\n");
        } catch (NumberFormatException ex) {
            output.append("Error: Nights must be a number\n");
        } catch (Exception ex) {
            output.append("Error: " + ex.getMessage() + "\n");
        }
    }

    private void clearAll() {
        nameField.setText("");
        phoneField.setText("");
        nightsField.setText("");
        roomNoField.setText("");
        memberBox.setSelected(false);
        output.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelGUI().setVisible(true));
    }
}