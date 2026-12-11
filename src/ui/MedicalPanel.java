package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import models.MedicalRecord;
import models.Patient;
import models.Person;
import storage.FileManager;
import storage.HospitalData;

public class MedicalPanel extends JPanel {
    private final HospitalData data;
    private final Person currentUser;
    private JTextField txtRecordId;
    private JTextField txtVisitDate;
    private JComboBox<Patient> cmbPatient;
    private JTextArea txtSymptoms;
    private JTextArea txtDiagnosis;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnAdd;
    private JButton btnUpdate;
    private boolean isUpdatingSelection = false;

    public MedicalPanel(HospitalData data, Person currentUser) {
        this.data = data;
        this.currentUser = currentUser;

        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        initHeader();
        initFormPanel();
        initTablePanel();

        populatePatients();
        applyUserPermissions();
        loadMedicalRecords();
    }

    private void initHeader() {
        JLabel title = new JLabel("Medical Records Management");
        title.setFont(UIStyle.HEADER_FONT);
        title.setForeground(UIStyle.PRIMARY_COLOR);
        add(title, BorderLayout.NORTH);
    }

    private void initFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBackground(UIStyle.BG_COLOR);
        formPanel.setBorder(BorderFactory.createTitledBorder("Medical Record Information"));
     
        txtRecordId = new JTextField();
        cmbPatient = new JComboBox<>();

        txtSymptoms = new JTextArea(3, 20);
        txtSymptoms.setLineWrap(true);
        txtSymptoms.setWrapStyleWord(true);

        txtDiagnosis = new JTextArea(3, 20);
        txtDiagnosis.setLineWrap(true);
        txtDiagnosis.setWrapStyleWord(true);

        txtVisitDate = new JTextField(LocalDate.now().toString());

        formPanel.add(new JLabel("Record ID:"));
        formPanel.add(txtRecordId);

        formPanel.add(new JLabel("Patient:"));
        formPanel.add(cmbPatient);

        formPanel.add(new JLabel("Symptoms:"));
        formPanel.add(new JScrollPane(txtSymptoms));

        formPanel.add(new JLabel("Diagnosis:"));
        formPanel.add(new JScrollPane(txtDiagnosis));

        formPanel.add(new JLabel("Visit Date (YYYY-MM-DD):"));
        formPanel.add(txtVisitDate);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(UIStyle.BG_COLOR);
        btnAdd = UIStyle.createPrimaryButton("Add Record");
        btnUpdate = UIStyle.createPrimaryButton("Update Record");

        JButton btnClear = UIStyle.createDangerButton("Clear");
        btnAdd.addActionListener(e -> addMedicalRecord());
        btnUpdate.addActionListener(e -> updateMedicalRecord());
        btnClear.addActionListener(e -> clearForm());
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnClear);

        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBackground(UIStyle.BG_COLOR);
        container.add(formPanel, BorderLayout.CENTER);
        container.add(buttonPanel, BorderLayout.SOUTH);
        add(container, BorderLayout.CENTER);
    }

    private void initTablePanel() {
        String[] columns = {"Record ID", "Patient ID", "Doctor ID", "Symptoms", "Diagnosis", "Visit Date"  };   
       
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;}
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(700, 250));
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UIStyle.BG_COLOR);
        tablePanel.setBorder(BorderFactory.createTitledBorder("Medical Records"));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedRecord();}
        });
    }

    private void populatePatients() {
        cmbPatient.removeAllItems();
        for (Person person : data.users) {
            if (person instanceof Patient) {
                cmbPatient.addItem((Patient) person);}
        }
        cmbPatient.addActionListener(e -> {
            if (!isUpdatingSelection) {
                clearMedicalFields();
                loadMedicalRecords();
            }
        });
    }
    private Patient getSelectedPatient() {
        return (Patient) cmbPatient.getSelectedItem();}
    
    private void selectPatient(String patientId) {
        if (patientId == null) {
            return;}
        isUpdatingSelection = true;
        try {
            for (int i = 0; i < cmbPatient.getItemCount(); i++) {
                Patient patient = cmbPatient.getItemAt(i);
                if (patient.getId().equals(patientId)) {
                    cmbPatient.setSelectedIndex(i);
                    break;
                }
            }
        } finally {
            isUpdatingSelection = false;}
    }

    private boolean isDoctor() {
        return currentUser != null
                && "DOCTOR".equalsIgnoreCase(currentUser.getRole());
    }
    private boolean isPatient() {
        return currentUser != null
                && "PATIENT".equalsIgnoreCase(currentUser.getRole());
    }
    private void applyUserPermissions() {
        if (currentUser == null) {
            return;
        }
        if (isPatient()) {
            selectPatient(currentUser.getId());
            cmbPatient.setEnabled(false);
        }

        btnAdd.setVisible(isDoctor());
        btnUpdate.setVisible(isDoctor());
        txtRecordId.setEditable(isDoctor());
        txtSymptoms.setEditable(isDoctor());
        txtDiagnosis.setEditable(isDoctor());
        txtVisitDate.setEditable(isDoctor());
    }
    private void loadMedicalRecords() {
        tableModel.setRowCount(0);
        if (currentUser == null) {
            return;
        }
        Patient selectedPatient = getSelectedPatient();
        for (MedicalRecord record : data.medicalRecords) {
            boolean canView = false;
            if (isPatient()) {
                canView = record.getPatientId().equals(currentUser.getId());
            }
            else if (selectedPatient != null) {
                canView = record.getPatientId().equals(selectedPatient.getId());
            }
            if (canView) {
                Object[] row = {
                    record.getRecordId(),
                    record.getPatientId(),
                    record.getDoctorId(),
                    record.getSymptoms(),
                    record.getDiagnosis(),
                    record.getVisitDate()
                };
                tableModel.addRow(row);
            }
        }
    }

    private void showSelectedRecord() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        String recordId = tableModel.getValueAt(selectedRow, 0).toString();
        
        for (MedicalRecord record : data.medicalRecords) {
            if (record.getRecordId().equals(recordId)) {
                txtRecordId.setText(record.getRecordId());
                txtRecordId.setEditable(false);
                selectPatient(record.getPatientId());
                txtSymptoms.setText(record.getSymptoms());
                txtDiagnosis.setText(record.getDiagnosis());
                txtVisitDate.setText(record.getVisitDate().toString());
                return;
            }
        }
    }

    private void addMedicalRecord() {
        if (!isDoctor()) {
            JOptionPane.showMessageDialog(
                    this,"Only doctors can add medical records.","Access Denied",JOptionPane.WARNING_MESSAGE);
            return;}
        
        String recordId = txtRecordId.getText().trim();
        String symptoms = txtSymptoms.getText().trim();
        String diagnosis = txtDiagnosis.getText().trim();
        String dateText = txtVisitDate.getText().trim();
        Patient selectedPatient = getSelectedPatient();

        if (recordId.isEmpty() || symptoms.isEmpty() || diagnosis.isEmpty() || dateText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,"Please fill in all fields.","Missing Information",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedPatient == null) {
            JOptionPane.showMessageDialog(
                    this,"Please select a patient.","Missing Patient",JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (isDuplicateId(recordId)) {
            JOptionPane.showMessageDialog(
                    this,"This Record ID already exists.","Duplicate ID",JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate visitDate;
        try {visitDate = LocalDate.parse(dateText);}
        catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                    this,"Invalid date format. Use YYYY-MM-DD.","Invalid Date",JOptionPane.ERROR_MESSAGE);
            return;
        }
        MedicalRecord record = new MedicalRecord(recordId, selectedPatient.getId(), currentUser.getId(), symptoms, diagnosis, visitDate);
        data.medicalRecords.add(record);
        FileManager.saveData(data);
        JOptionPane.showMessageDialog(this,"Medical record added successfully.");
        loadMedicalRecords();
        clearForm();
    }

    private void updateMedicalRecord() {
        if (!isDoctor()) {
            JOptionPane.showMessageDialog(this,"Only doctors can update medical records.", "Access Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,"Please select a record from the table first.","No Record Selected",JOptionPane.WARNING_MESSAGE);
            return;
        }

        Patient selectedPatient = getSelectedPatient();
        if (selectedPatient == null) {
            JOptionPane.showMessageDialog(this,"Please select a patient.","Missing Patient",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String recordId = txtRecordId.getText().trim();
        String symptoms = txtSymptoms.getText().trim();
        String diagnosis = txtDiagnosis.getText().trim();
        String dateText = txtVisitDate.getText().trim();

        if (symptoms.isEmpty() || diagnosis.isEmpty() || dateText.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Please fill in all fields.","Missing Information",JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate visitDate;
        try {visitDate = LocalDate.parse(dateText);} 

            catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,"Invalid date format. Use YYYY-MM-DD.","Invalid Date",JOptionPane.ERROR_MESSAGE);
            return;
        }

        for (MedicalRecord record : data.medicalRecords) {
            if (record.getRecordId().equals(recordId)) {
                if (!record.getDoctorId().equals(currentUser.getId())) {
                    JOptionPane.showMessageDialog(this,"You can only update your own medical records.","Access Denied",JOptionPane.WARNING_MESSAGE);
                    return;
                }

                record.setPatientId(selectedPatient.getId());
                record.setSymptoms(symptoms);
                record.setDiagnosis(diagnosis);
                record.setVisitDate(visitDate);

                FileManager.saveData(data);
                JOptionPane.showMessageDialog(this,"Medical record updated successfully.");
                loadMedicalRecords();
                clearForm();
                return;
            }
        }
        JOptionPane.showMessageDialog(this,"Medical record not found.","Error",JOptionPane.ERROR_MESSAGE);
    }

    private boolean isDuplicateId(String recordId) {
        for (MedicalRecord record : data.medicalRecords) {
            if (record.getRecordId().equalsIgnoreCase(recordId)) {
                return true;
            }
        }
        return false;
    }

    private void clearForm() {
        txtRecordId.setText("");
        txtSymptoms.setText("");
        txtDiagnosis.setText("");
        txtVisitDate.setText(LocalDate.now().toString());
        table.clearSelection();
        txtRecordId.setEditable(isDoctor());
    }

    private void clearMedicalFields() {
        txtRecordId.setText("");
        txtSymptoms.setText("");
        txtDiagnosis.setText("");
        txtVisitDate.setText(LocalDate.now().toString());
        table.clearSelection();
    }
}
