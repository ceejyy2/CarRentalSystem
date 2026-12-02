import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

public class Admin {
    private JTabbedPane tabbedPane1;
    private JPanel mainPanel;
    private JTextField txtPlate;
    private JTextField txtBrand;
    private JTextField txtModel;
    private JTextField txtSeats;
    private JComboBox cmbCarType;
    private JTextField txtRate;
    private JButton btnAdd;
    private JRadioButton rbAutomatic;
    private JRadioButton rbManual;
    private JTable tblCarInfo;
    private JTable tblCustom;
    private JTextField txtTotalCars;
    private JTextField txtTotalRenters;
    private JComboBox cmbRenter;
    private JTextField txtCarPlate;
    private JTextField txtCarType;
    private JTextField txtRateDay;
    private JTextField txtTotalDay;
    private JTextField txtAmountPay;
    private JTextField txtTotalAmount;
    private JTextField txtPayment;
    private JTextField txtBalance;
    private JButton btnPay;
    private JButton btnLogOut;
    private JButton btnClear1;
    private JTextArea textArea2;
    private JComboBox cmbName;
    private JTextField txtAmount;
    private JTextField txtBalance1;
    private JTable table1;
    private JButton btnClearPayment;
    private JTable tblPaymentRecords;
    private JRadioButton rbCard;
    private JComboBox cmbCar;
    private JTextField txtCar;
    private JTextField txtDay;
    private JTextField txtRenterName;
    private JTextField txtContact;
    private JTextField txtAddress;
    private JTextField txtLicense;
    private JComboBox cmbMonth;
    private JComboBox cmbDay;
    private JComboBox cmbYear;
    private JComboBox cmbMonth2;
    private JComboBox cmbDay2;
    private JComboBox cmbYear2;
    private JPasswordField txtNoDays;
    private JCheckBox cbDriver;
    private JCheckBox cbChildSeat;
    private JCheckBox cbGPS;
    private JRadioButton rbCash;
    private JButton btnCompute;
    private JButton btnBook;
    private JButton btnClear;
    private JScrollPane tblPaymentRecord;
    private JPanel tabPanel;

    // ---------- Open the window depending on who logged in ----------
    static void showAdmin() {
        openWindow("ADMIN");
    }

    static void showCashier() {
        openWindow("CASHIER");
    }

    private static void openWindow(String role) {
        String title = role.equals("ADMIN") ? "CAR RENTAL - ADMIN" : "CAR RENTAL - CASHIER";
        JFrame frame = new JFrame(title);
        Admin myForm = new Admin(role);

        frame.setContentPane(myForm.mainPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 480);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ---------- Table models (cells can't be edited by the user) ----------
    DefaultTableModel tableCarInfo = makeModel("PLATE NO.", "BRAND", "MODEL", "CAR TYPE",
            "SEATS", "TRANSMISSION", "RATE PER DAY");
    DefaultTableModel tableCustomerInfo = makeModel("BOOKING ID", "RENTER NAME", "CONTACT NO.",
            "ADDRESS", "LICENSE NO.", "CAR", "PICK-UP", "RETURN", "DAYS", "TOTAL");
    DefaultTableModel tablePaymentInfo = makeModel("PAYMENT ID", "RENTER", "CAR PLATE",
            "METHOD", "AMOUNT PAID", "BALANCE AFTER", "DATE");
    DefaultTableModel tableRecordInfo = makeModel("BOOKING ID", "RENTER", "CAR",
            "TOTAL", "PAID", "BALANCE", "STATUS");

    ButtonGroup transmissionGroup = new ButtonGroup();
    ButtonGroup paymentModeGroup = new ButtonGroup();
    DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    // Matches the Payments "renter" drop-down: position 1 in the drop-down = first booking here
    ArrayList<Booking> payableBookings = new ArrayList<>();

    private static DefaultTableModel makeModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public Admin(String role) {
        // --- connect tables ---
        tblCarInfo.setModel(tableCarInfo);
        tblCustom.setModel(tableCustomerInfo);
        tblPaymentRecords.setModel(tablePaymentInfo);
        table1.setModel(tableRecordInfo);

        // --- radio buttons: only one can be chosen in each group ---
        transmissionGroup.add(rbAutomatic);
        transmissionGroup.add(rbManual);
        paymentModeGroup.add(rbCash);
        paymentModeGroup.add(rbCard);
        rbCash.setSelected(true);

        // --- read-only fields ---
        JTextField[] readOnly = {txtCar, txtDay, txtTotalCars, txtTotalRenters, txtCarPlate,
                txtCarType, txtRateDay, txtTotalDay, txtTotalAmount, txtBalance,
                txtAmount, txtBalance1, txtPayment};
        for (JTextField f : readOnly) {
            f.setEditable(false);
        }
        txtNoDays.setEchoChar((char) 0);   // shows the days as normal text (not dots)
        textArea2.setFont(new Font("Monospaced", Font.PLAIN, 12));

        // ================= CAR INFORMATION TAB =================
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCar();
            }
        });

        btnClear1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearCarForm();
            }
        });

        // ================= BOOKINGS TAB =================
        cmbCar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showSelectedCarInfo();
            }
        });

        // The 6 date combo boxes all do the same thing: recompute the number of days
        ActionListener dateListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateNoDays();
            }
        };
        cmbMonth.addActionListener(dateListener);
        cmbDay.addActionListener(dateListener);
        cmbYear.addActionListener(dateListener);
        cmbMonth2.addActionListener(dateListener);
        cmbDay2.addActionListener(dateListener);
        cmbYear2.addActionListener(dateListener);

        btnCompute.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Booking b = buildBooking();
                if (b != null) {
                    textArea2.setText(buildQuotation(b));
                }
            }
        });

        btnBook.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bookCar();
            }
        });

        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearBookingForm();
            }
        });

        // ================= PAYMENTS TAB =================
        cmbRenter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showPaymentDetails();
            }
        });

        txtAmountPay.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                updateBalanceAfter();
            }
        });

        btnPay.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                recordPayment();
            }
        });

        btnClearPayment.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearPaymentForm();
            }
        });

        // ================= PAYMENT RECORD TAB =================
        cmbName.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showRecord();
            }
        });

        // ================= LOG OUT =================
        btnLogOut.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int choice = JOptionPane.showConfirmDialog(mainPanel,
                        "Are you sure you want to log out?", "Log Out",
                        JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(btnLogOut);
                    if (frame != null) {
                        frame.dispose();
                    }
                    LogIn.main(new String[]{});
                }
            }
        });

        styleUI();
        refreshAll();
        applyRole(role);   // hides the tabs this role is not allowed to use
    }

    // =====================================================================
    //                         ROLE ACCESS
    //   ADMIN   -> Car Information, Customers, Payment Record
    //   CASHIER -> Bookings, Payments, Customers
    // =====================================================================
    private void applyRole(String role) {
        boolean isAdmin = role.equals("ADMIN");

        for (int i = tabbedPane1.getTabCount() - 1; i >= 0; i--) {
            String title = tabbedPane1.getTitleAt(i);

            // Tabs only the ADMIN can see
            boolean adminOnly = title.equals("Car Information")
                    || title.equals("Payment Record");

            // Tabs only the CASHIER can see
            boolean cashierOnly = title.equals("Bookings")
                    || title.equals("Payments");

            // "Customers" is not in either list, so BOTH roles can see it

            if ((isAdmin && cashierOnly) || (!isAdmin && adminOnly)) {
                tabbedPane1.removeTabAt(i);
            }
        }

        if (!isAdmin) {
            setLoggedInText("Logged in as Cashier - CASHIER");
        }
    }

    // Changes the "Logged in as ..." label in the header bar
    private void setLoggedInText(String text) {
        Container header = btnLogOut.getParent();   // the bar that holds the labels and Log Out button
        for (Component c : header.getComponents()) {
            if (c.getClass() == JLabel.class) {      // only the labels
                JLabel label = (JLabel) c;
                if (label.getText() != null && label.getText().startsWith("Logged in as")) {
                    label.setText(text);
                }
            }
        }
    }

    // =====================================================================
    //                         CAR INFORMATION
    // =====================================================================
    private void addCar() {
        String plate = txtPlate.getText().trim().toUpperCase();
        String brand = txtBrand.getText().trim();
        String model = txtModel.getText().trim();

        if (plate.isEmpty() || brand.isEmpty() || model.isEmpty()
                || txtSeats.getText().trim().isEmpty() || txtRate.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Please fill in all the car information.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!rbAutomatic.isSelected() && !rbManual.isSelected()) {
            JOptionPane.showMessageDialog(mainPanel, "Please choose a transmission (Automatic or Manual).",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int seats;
        double rate;
        try {
            seats = Integer.parseInt(txtSeats.getText().trim());
            rate = Double.parseDouble(txtRate.getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(mainPanel, "Seats and Rate per day must be numbers.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (seats < 1 || seats > 20) {
            JOptionPane.showMessageDialog(mainPanel, "Seats must be between 1 and 20.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (rate <= 0) {
            JOptionPane.showMessageDialog(mainPanel, "Rate per day must be greater than 0.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // One plate number can only belong to 1 car
        Vehicle existing = DataStore.findByPlate(plate);
        if (existing != null) {
            JOptionPane.showMessageDialog(mainPanel, "Plate number " + plate + " is already assigned to "
                            + existing.getBrand() + " " + existing.getModel()
                            + " (" + existing.getCarType() + ").\nEach plate number can only belong to 1 car.",
                    "Duplicate Plate Number", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String transmission = rbAutomatic.isSelected() ? "Automatic" : "Manual";
        String type = cmbCarType.getSelectedItem().toString();

        // Polymorphism: Vehicle variable holds a Sedan / SUV / PickUp / SportsCar
        Vehicle car = Vehicle.create(type, plate, brand, model, seats, transmission, rate);
        DataStore.cars.add(car);

        refreshAll();   // updates the table; the form is NOT cleared (use the CLEAR button)
        JOptionPane.showMessageDialog(mainPanel,
                "Car " + car + " (" + car.getCarType() + ") was added successfully!",
                "Car Added", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearCarForm() {
        txtPlate.setText("");
        txtBrand.setText("");
        txtModel.setText("");
        txtSeats.setText("");
        txtRate.setText("");
        cmbCarType.setSelectedIndex(0);
        transmissionGroup.clearSelection();
        txtPlate.requestFocus();
    }

    // =====================================================================
    //                             BOOKINGS
    // =====================================================================
    private void showSelectedCarInfo() {
        int carIndex = cmbCar.getSelectedIndex();   // 0 = "-- Select Car --"
        if (carIndex > 0) {
            Vehicle v = DataStore.cars.get(carIndex - 1);
            txtCar.setText(v.getCarType());
            txtDay.setText(money(v.getRatePerDay()));
        } else {
            txtCar.setText("");
            txtDay.setText("");
        }
    }

    private LocalDate getDate(JComboBox month, JComboBox day, JComboBox year) {
        int m = month.getSelectedIndex() + 1;
        int d = Integer.parseInt(day.getSelectedItem().toString());
        int y = Integer.parseInt(year.getSelectedItem().toString());
        return LocalDate.of(y, m, d);   // throws DateTimeException for dates like Feb 30
    }

    private void updateNoDays() {
        try {
            LocalDate pickUp = getDate(cmbMonth, cmbDay, cmbYear);
            LocalDate back = getDate(cmbMonth2, cmbDay2, cmbYear2);
            long days = ChronoUnit.DAYS.between(pickUp, back);
            txtNoDays.setText(days > 0 ? String.valueOf(days) : "");
        } catch (Exception ex) {
            txtNoDays.setText("");
        }
    }

    // Validates the form. Returns a Booking, or null if something is wrong.
    private Booking buildBooking() {
        int carIndex = cmbCar.getSelectedIndex();   // 0 = "-- Select Car --"
        if (carIndex <= 0) {
            JOptionPane.showMessageDialog(mainPanel, "Please select a car.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Vehicle car = DataStore.cars.get(carIndex - 1);

        String name = txtRenterName.getText().trim();
        String contact = txtContact.getText().trim();
        String address = txtAddress.getText().trim();
        String license = txtLicense.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Please enter the renter's name.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (!contact.matches("\\d{7,11}")) {
            JOptionPane.showMessageDialog(mainPanel, "Contact number must contain 7 to 11 digits only.",
                    "Invalid Contact Number", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Please enter the address.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (license.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Please enter the license number.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        LocalDate pickUp, returnDate;
        try {
            pickUp = getDate(cmbMonth, cmbDay, cmbYear);
            returnDate = getDate(cmbMonth2, cmbDay2, cmbYear2);
        } catch (DateTimeException ex) {
            JOptionPane.showMessageDialog(mainPanel,
                    "One of the selected dates is invalid (for example, February 30).",
                    "Invalid Date", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (pickUp.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(mainPanel, "Pick-up date cannot be in the past.",
                    "Invalid Date", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!returnDate.isAfter(pickUp)) {
            JOptionPane.showMessageDialog(mainPanel, "Return date must be after the pick-up date.",
                    "Invalid Date", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        if (!DataStore.isCarAvailable(car, pickUp, returnDate)) {
            JOptionPane.showMessageDialog(mainPanel, "That car is already booked for the selected dates.",
                    "Car Not Available", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        Renter renter = new Renter(name, contact, address, license);
        return new Booking(DataStore.nextBookingId(), renter, car, pickUp, returnDate,
                cbDriver.isSelected(), cbChildSeat.isSelected(), cbGPS.isSelected(),
                rbCash.isSelected());
    }

    private String buildQuotation(Booking b) {
        StringBuilder sb = new StringBuilder();
        sb.append("====== CAR RENTAL QUOTATION ======\n");
        sb.append(String.format("%-12s: %s%n", "Booking ID", b.getBookingId()));
        sb.append(String.format("%-12s: %s%n", "Renter", b.getRenter().getName()));
        sb.append(String.format("%-12s: %s%n", "Car", b.getCar()));
        sb.append(String.format("%-12s: %s%n", "Type", b.getCar().getCarType()));
        sb.append(String.format("%-12s: %s%n", "Pick-up", b.getPickUp().format(dateFmt)));
        sb.append(String.format("%-12s: %s%n", "Return", b.getReturnDate().format(dateFmt)));
        sb.append(String.format("%-12s: %d%n", "No. of Days", b.getDays()));
        sb.append("----------------------------------\n");
        sb.append(String.format("Rental (%d x %s)%n  = PHP %s%n", b.getDays(),
                money(b.getCar().getRatePerDay()), money(b.getRentalFee())));
        if (b.isWithDriver())
            sb.append(String.format("With Driver  : PHP %s%n", money(Booking.DRIVER_FEE * b.getDays())));
        if (b.isChildSeat())
            sb.append(String.format("Child Seat   : PHP %s%n", money(Booking.CHILD_SEAT_FEE * b.getDays())));
        if (b.isGps())
            sb.append(String.format("GPS          : PHP %s%n", money(Booking.GPS_FEE * b.getDays())));
        sb.append(String.format("Extras Total : PHP %s%n", money(b.getExtrasFee())));
        sb.append(String.format("Payment Mode : %s%n", b.getPaymentMethod()));
        if (b.isCashPayment())
            sb.append(String.format("Discount 10%% : - PHP %s%n", money(b.getDiscount())));
        sb.append("----------------------------------\n");
        sb.append(String.format("TOTAL AMOUNT : PHP %s%n", money(b.getTotalAmount())));
        return sb.toString();
    }

    private void bookCar() {
        Booking b = buildBooking();
        if (b == null) {
            return;
        }
        DataStore.addBooking(b);
        textArea2.setText(buildQuotation(b));
        refreshAll();   // the form is NOT cleared (use the CLEAR button)
        JOptionPane.showMessageDialog(mainPanel, "Booking " + b.getBookingId() + " saved!\n"
                        + b.getRenter().getDetails()
                        + "\nTotal amount: PHP " + money(b.getTotalAmount()),
                "Booking Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearBookingForm() {
        if (cmbCar.getItemCount() > 0) cmbCar.setSelectedIndex(0);
        txtCar.setText("");
        txtDay.setText("");
        txtRenterName.setText("");
        txtContact.setText("");
        txtAddress.setText("");
        txtLicense.setText("");
        cmbMonth.setSelectedIndex(0);
        cmbDay.setSelectedIndex(0);
        cmbYear.setSelectedIndex(0);
        cmbMonth2.setSelectedIndex(0);
        cmbDay2.setSelectedIndex(0);
        cmbYear2.setSelectedIndex(0);
        txtNoDays.setText("");
        cbDriver.setSelected(false);
        cbChildSeat.setSelected(false);
        cbGPS.setSelected(false);
        rbCash.setSelected(true);
        textArea2.setText("");
    }

    // =====================================================================
    //                              PAYMENTS
    // =====================================================================
    // Returns the booking chosen in the renter drop-down, or null if none is chosen
    private Booking selectedBooking() {
        int index = cmbRenter.getSelectedIndex();   // 0 = "-- Select Renter --"
        if (index > 0 && index <= payableBookings.size()) {
            return payableBookings.get(index - 1);
        }
        return null;
    }

    private void showPaymentDetails() {
        Booking b = selectedBooking();
        txtAmountPay.setText("");
        txtBalance.setText("");
        if (b == null) {
            txtCarPlate.setText("");
            txtCarType.setText("");
            txtRateDay.setText("");
            txtTotalDay.setText("");
            txtTotalAmount.setText("");
            txtPayment.setText("");
            return;
        }
        txtCarPlate.setText(b.getCar().getPlateNo());
        txtCarType.setText(b.getCar().getCarType());
        txtRateDay.setText(money(b.getCar().getRatePerDay()));
        txtTotalDay.setText(String.valueOf(b.getDays()));
        txtTotalAmount.setText(money(b.getBalance()));   // amount still due
        txtPayment.setText(b.getPaymentMethod());        // Cash or Card from the booking
    }

    private void updateBalanceAfter() {
        Booking b = selectedBooking();
        if (b == null) {
            txtBalance.setText("");
            return;
        }
        try {
            double amt = Double.parseDouble(txtAmountPay.getText().trim().replace(",", ""));
            txtBalance.setText(money(Math.max(0, b.getBalance() - amt)));
        } catch (NumberFormatException ex) {
            txtBalance.setText("");
        }
    }

    private void recordPayment() {
        Booking b = selectedBooking();
        if (b == null) {
            JOptionPane.showMessageDialog(mainPanel, "Please select a renter first.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(txtAmountPay.getText().trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(mainPanel, "Please enter a valid amount to pay.",
                    "Invalid Amount", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (amount <= 0) {
            JOptionPane.showMessageDialog(mainPanel, "Amount to pay must be greater than 0.",
                    "Invalid Amount", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (amount > b.getBalance() + 0.005) {
            JOptionPane.showMessageDialog(mainPanel,
                    "Amount is more than the remaining balance (PHP " + money(b.getBalance()) + ").",
                    "Invalid Amount", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String method = b.getPaymentMethod();   // taken from the booking, not typed
        b.addPayment(amount);
        Payment p = new Payment(DataStore.nextPaymentId(), b, method, amount, b.getBalance());
        DataStore.addPayment(p);

        refreshAll();   // renter stays selected
        JOptionPane.showMessageDialog(mainPanel, "PAYMENT RECEIPT\n\nPayment ID: " + p.getPaymentId()
                        + "\nRenter: " + b.getRenter().getName()
                        + "\nMethod: " + method
                        + "\nAmount Paid: PHP " + money(amount)
                        + "\nRemaining Balance: PHP " + money(b.getBalance()),
                "Payment Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearPaymentForm() {
        if (cmbRenter.getItemCount() > 0) cmbRenter.setSelectedIndex(0);
        txtAmountPay.setText("");
        txtBalance.setText("");
        txtPayment.setText("");
    }

    // =====================================================================
    //                          PAYMENT RECORD
    // =====================================================================
    private void showRecord() {
        Object sel = cmbName.getSelectedItem();
        if (sel == null) {
            return;
        }
        String filter = sel.toString();
        tableRecordInfo.setRowCount(0);
        double total = 0, balance = 0;

        for (Booking b : DataStore.bookings) {
            if (filter.equals("All Renters") || b.getRenter().getName().equalsIgnoreCase(filter)) {
                tableRecordInfo.addRow(new Object[]{
                        b.getBookingId(), b.getRenter().getName(), b.getCar().toString(),
                        money(b.getTotalAmount()), money(b.getAmountPaid()),
                        money(b.getBalance()), b.getStatus()});
                total += b.getTotalAmount();
                balance += b.getBalance();
            }
        }
        txtAmount.setText(money(total));
        txtBalance1.setText(money(balance));
    }

    // =====================================================================
    //                       REFRESH / HELPERS
    // =====================================================================
    private void refreshAll() {
        // remember what is selected, so the screen is not reset
        int carIndex = cmbCar.getSelectedIndex();
        Booking selRenter = selectedBooking();
        Object selName = cmbName.getSelectedItem();

        // Car drop-down in Bookings tab
        cmbCar.removeAllItems();
        cmbCar.addItem("-- Select Car --");
        for (Vehicle v : DataStore.cars) {
            cmbCar.addItem(v.toString());
        }
        if (carIndex > 0 && carIndex <= DataStore.cars.size()) {
            cmbCar.setSelectedIndex(carIndex);
        }

        // Car table
        tableCarInfo.setRowCount(0);
        for (Vehicle v : DataStore.cars) {
            tableCarInfo.addRow(v.toRow());
        }

        // Customers tab
        tableCustomerInfo.setRowCount(0);
        Set<String> licenses = new HashSet<>();
        for (Booking b : DataStore.bookings) {
            Renter r = b.getRenter();
            tableCustomerInfo.addRow(new Object[]{
                    b.getBookingId(), r.getName(), r.getContact(), r.getAddress(),
                    r.getLicenseNo(), b.getCar().toString(),
                    b.getPickUp().format(dateFmt), b.getReturnDate().format(dateFmt),
                    b.getDays(), money(b.getTotalAmount())});
            licenses.add(r.getLicenseNo().toUpperCase());
        }
        txtTotalCars.setText(String.valueOf(DataStore.cars.size()));
        txtTotalRenters.setText(String.valueOf(licenses.size()));

        // Payments tab: renter drop-down (only bookings that still have a balance)
        payableBookings.clear();
        cmbRenter.removeAllItems();
        cmbRenter.addItem("-- Select Renter --");
        for (Booking b : DataStore.bookings) {
            if (b.getBalance() > 0) {
                payableBookings.add(b);
                cmbRenter.addItem(b.toString());
            }
        }
        int renterIndex = payableBookings.indexOf(selRenter);   // -1 if not in the list
        if (renterIndex >= 0) {
            cmbRenter.setSelectedIndex(renterIndex + 1);
        }
        tablePaymentInfo.setRowCount(0);
        for (Payment p : DataStore.payments) {
            tablePaymentInfo.addRow(p.toRow());
        }
        showPaymentDetails();

        // Payment Record tab
        cmbName.removeAllItems();
        cmbName.addItem("All Renters");
        Set<String> names = new LinkedHashSet<>();
        for (Booking b : DataStore.bookings) {
            names.add(b.getRenter().getName());
        }
        for (String n : names) {
            cmbName.addItem(n);
        }
        if (selName != null) {
            cmbName.setSelectedItem(selName.toString());
        }
        showRecord();
    }

    // =====================================================================
    //                     COLORS AND DESIGN  (CHANGE COLORS HERE)
    // =====================================================================
    private void styleUI() {
        // ====== CHANGE YOUR COLORS HERE (header, buttons and table headers all match) ======
        Color mainColor      = new Color(16, 24, 57);      // header + buttons + table headers
        Color selectionColor = new Color(100, 118, 179);   // color when a table row is clicked
        Color logoutColor    = new Color(139, 141, 147);   // log out button
        Color textColor      = Color.WHITE;                // text on header/buttons
        // ====================================================================================

        Font btnFont = new Font("Segoe UI", Font.BOLD, 12);

        // Buttons
        JButton[] buttons = {btnAdd, btnClear1, btnCompute, btnBook, btnClear,
                btnPay, btnClearPayment, btnLogOut};
        for (JButton b : buttons) {
            b.setBackground(mainColor);
            b.setForeground(textColor);
            b.setFont(btnFont);
            b.setFocusPainted(false);
            b.setOpaque(true);
            b.setBorderPainted(false);
        }
        btnLogOut.setBackground(logoutColor);

        // Tables
        JTable[] tables = {tblCarInfo, table1, tblCustom, tblPaymentRecords};
        for (JTable t : tables) {
            t.setRowHeight(22);
            t.setBackground(Color.WHITE);          // cell background
            t.setForeground(Color.BLACK);          // cell text (keeps rows visible)
            t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            t.setGridColor(selectionColor);
            t.setSelectionBackground(selectionColor);
            t.setSelectionForeground(Color.BLACK);
            t.getTableHeader().setBackground(mainColor);
            t.getTableHeader().setForeground(textColor);
            t.getTableHeader().setFont(btnFont);
        }

        // Tabs
        tabbedPane1.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Header bar (same color as the table headers)
        styleHeader(mainColor, textColor);
    }

    // Colors the top bar: the panel that holds the title, the "Logged in as" label and Log Out
    private void styleHeader(Color bg, Color fg) {
        Container header = btnLogOut.getParent();
        header.setBackground(bg);
        for (Component c : header.getComponents()) {
            c.setForeground(fg);   // labels and button text become the header text color
        }
    }

    private static String money(double value) {
        return String.format("%,.2f", value);
    }
}