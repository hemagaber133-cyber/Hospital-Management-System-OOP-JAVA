package ui;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import models.Appointment;
import models.Person;
import storage.FileManager;
import storage.HospitalData;
public class AppointmentPanel extends JPanel {
    private final HospitalData data;
    private final Person currentUser;
    private JTextField txtAppointmentId;
    private JComboBox<Person> cmbPatient;
    private JComboBox<Person> cmbDoctor;
    private JTextField txtDate;
    private JTextField txtTime;
    private JComboBox<String> cmbStatus;
    private JTable table;
    private DefaultTableModel tableModel;
    public AppointmentPanel(HospitalData data, Person currentUser) {
        this.data = data;
        this.currentUser = currentUser;
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        initHeader();
        initFormPanel();
        initTablePanel();
        populateUserComboBoxes();
        applyUserDefaults();
        loadAppointmentsTable();
    }
    private void initHeader() {
        JLabel lblTitle = new JLabel("Appointments Management");
        lblTitle.setFont(UIStyle.HEADER_FONT);
        lblTitle.setForeground(UIStyle.SIDEBAR_COLOR);
        add(lblTitle, BorderLayout.NORTH);
    }
    private void initFormPanel() {
        JPanel formContainer = new JPanel(new BorderLayout(10, 10));
        formContainer.setBackground(UIStyle.BG_COLOR);
        JPanel fieldsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        fieldsPanel.setBackground(UIStyle.BG_COLOR);
        txtAppointmentId = new JTextField();
        cmbPatient = new JComboBox<>();
        cmbDoctor = new JComboBox<>();
        txtDate = new JTextField(LocalDate.now().toString());
        txtTime = new JTextField("10:00");
        cmbStatus = new JComboBox<>(new String[]{"Scheduled", "Completed", "Cancelled"});
        fieldsPanel.add(createLabeledField("Appointment ID:", txtAppointmentId));
        fieldsPanel.add(createLabeledField("Patient:", cmbPatient));
        fieldsPanel.add(createLabeledField("Doctor:", cmbDoctor));
        fieldsPanel.add(createLabeledField("Date (YYYY-MM-DD):", txtDate));
        fieldsPanel.add(createLabeledField("Time (HH:mm):", txtTime));
        fieldsPanel.add(createLabeledField("Status:", cmbStatus));
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttonsPanel.setBackground(UIStyle.BG_COLOR);
        JButton btnBook = UIStyle.createPrimaryButton("Book Appointment");
        JButton btnUpdateStatus = UIStyle.createPrimaryButton("Update Status");
        JButton btnCancel = UIStyle.createDangerButton("Cancel Appointment");
        JButton btnClear = UIStyle.createSidebarButton("Clear");
        btnBook.addActionListener(e -> bookAppointment());
        btnUpdateStatus.addActionListener(e -> updateSelectedStatus());
        btnCancel.addActionListener(e -> cancelSelectedAppointment());
        btnClear.addActionListener(e -> clearForm());
        buttonsPanel.add(btnBook);
        buttonsPanel.add(btnUpdateStatus);
        buttonsPanel.add(btnCancel);
        buttonsPanel.add(btnClear);
        formContainer.add(fieldsPanel, BorderLayout.CENTER);
        formContainer.add(buttonsPanel, BorderLayout.SOUTH);

        add(formContainer, BorderLayout.SOUTH);
    }
    private JPanel createLabeledField(String labelText, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(5, 3));
        p.setBackground(UIStyle.BG_COLOR);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UIStyle.REGULAR_FONT);
        field.setFont(UIStyle.REGULAR_FONT);
        p.add(lbl, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }
    private void populateUserComboBoxes() {
        cmbPatient.removeAllItems();
        cmbDoctor.removeAllItems();
        if (data == null || data.users == null) {
            return;
        }
        for (Person p : data.users) {
            if ("PATIENT".equalsIgnoreCase(p.getRole())) {
                cmbPatient.addItem(p);
            } else if ("DOCTOR".equalsIgnoreCase(p.getRole())) {
                cmbDoctor.addItem(p);
            }
        }
    }
    private void applyUserDefaults() {
        if (currentUser == null) {
            return;
        }
        if ("PATIENT".equalsIgnoreCase(currentUser.getRole())) {
            selectPersonInCombo(cmbPatient, currentUser.getId());
            cmbPatient.setEnabled(false);
        } else if ("DOCTOR".equalsIgnoreCase(currentUser.getRole())) {
            selectPersonInCombo(cmbDoctor, currentUser.getId());
            cmbDoctor.setEnabled(false);
        }
    }
    private void selectPersonInCombo(JComboBox<Person> combo, String personId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Person item = combo.getItemAt(i);
            if (item != null && item.getId().equals(personId)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
    private void initTablePanel() {
        String[] columns = {"Appointment ID", "Patient ID", "Doctor ID", "Date", "Time", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(UIStyle.REGULAR_FONT);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtAppointmentId.setText(tableModel.getValueAt(row, 0).toString());
                txtAppointmentId.setEditable(false);
                selectPersonInCombo(cmbPatient, tableModel.getValueAt(row, 1).toString());
                selectPersonInCombo(cmbDoctor, tableModel.getValueAt(row, 2).toString());
                txtDate.setText(tableModel.getValueAt(row, 3).toString());
                txtTime.setText(tableModel.getValueAt(row, 4).toString());
                cmbStatus.setSelectedItem(tableModel.getValueAt(row, 5).toString());
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }
    private boolean isVisibleToCurrentUser(Appointment a) {
        if (currentUser == null || currentUser.getRole() == null) {
            return true;
        }
        if ("DOCTOR".equalsIgnoreCase(currentUser.getRole())) {
            return a.getDoctorId().equals(currentUser.getId());
        }
        if ("PATIENT".equalsIgnoreCase(currentUser.getRole())) {
            return a.getPatientId().equals(currentUser.getId());
        }
        return true;
    }
    private void loadAppointmentsTable() {
        tableModel.setRowCount(0);
        if (data == null || data.appointments == null) {
            return;
        }
        for (Appointment a : data.appointments) {
            if (isVisibleToCurrentUser(a)) {
                tableModel.addRow(new Object[]{
                    a.getAppointmentId(),
                    a.getPatientId(),
                    a.getDoctorId(),
                    a.getDate(),
                    a.getTime(),
                    a.getStatus()
                });
            }
        }
    }
    private boolean hasConflict(String doctorId, LocalDate date, LocalTime time) {
        if (data == null || data.appointments == null) {
            return false;
        }
        for (Appointment a : data.appointments) {
            if (!"Cancelled".equalsIgnoreCase(a.getStatus())
                    && a.getDoctorId().equalsIgnoreCase(doctorId)
                    && a.getDate().equals(date)
                    && a.getTime().equals(time)) {
                return true;
            }
        }
        return false;
    }

    private boolean isDuplicateId(String appointmentId) {
        if (data == null || data.appointments == null) {
            return false;
        }
        for (Appointment a : data.appointments) {
            if (a.getAppointmentId().equalsIgnoreCase(appointmentId)) {
                return true;
            }
        }
        return false;
    }
    private void bookAppointment() {
        String appId = txtAppointmentId.getText().trim();
        Person selectedPatient = (Person) cmbPatient.getSelectedItem();
        Person selectedDoctor = (Person) cmbDoctor.getSelectedItem();
        if (appId.isEmpty() || selectedPatient == null || selectedDoctor == null) {
            JOptionPane.showMessageDialog(this, "Please enter Appointment ID and select both Patient and Doctor.");
            return;
        }
        if (isDuplicateId(appId)) {
            JOptionPane.showMessageDialog(this, "Appointment ID already exists!");
            return;
        }
        LocalDate date;
        LocalTime time;
        try {
            date = LocalDate.parse(txtDate.getText().trim());
            time = LocalTime.parse(txtTime.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date (use YYYY-MM-DD) or Time (use HH:mm).");
            return;
        }
        if (hasConflict(selectedDoctor.getId(), date, time)) {
            JOptionPane.showMessageDialog(this, "This doctor already has an active appointment at this date and time!");
            return;
        }
        Appointment appointment = new Appointment(appId, selectedPatient.getId(), selectedDoctor.getId(), date, time);
        data.appointments.add(appointment);
        FileManager.saveData(data);
        loadAppointmentsTable();
        clearForm();
        JOptionPane.showMessageDialog(this, "Appointment booked successfully!");
    }
    private void updateSelectedStatus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment from the table first.");
            return;
        }
        String appId = tableModel.getValueAt(row, 0).toString();
        String newStatus = cmbStatus.getSelectedItem().toString();
        for (Appointment a : data.appointments) {
            if (a.getAppointmentId().equals(appId)) {
                a.setStatus(newStatus);
                break;
            }
        }
        FileManager.saveData(data);
        loadAppointmentsTable();
        JOptionPane.showMessageDialog(this, "Appointment status updated!");
    }
    private void cancelSelectedAppointment() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment from the table first.");
            return;
        }
        String appId = tableModel.getValueAt(row, 0).toString();
        for (Appointment a : data.appointments) {
            if (a.getAppointmentId().equals(appId)) {
                a.setStatus("Cancelled");
                break;
            }
        }
        FileManager.saveData(data);
        loadAppointmentsTable();
        JOptionPane.showMessageDialog(this, "Appointment cancelled!");
    }
    private void clearForm() {
        txtAppointmentId.setText("");
        txtAppointmentId.setEditable(true);
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
        applyUserDefaults();
    }
}
