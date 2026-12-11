// Alaa Osama
package ui;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import storage.HospitalData;
import models.Appointment;
import models.MedicalRecord;

public class ReportsPanel extends JPanel {

    private HospitalData data;
    private JTable appointmentTable;
    private JTable medicalTable;
    private JTable doctorTable;

    public ReportsPanel(HospitalData data) {
        this.data = data;

        setLayout(new BorderLayout(15, 15));
        setBackground(UIStyle.BG_COLOR);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("Reports & Statistics");
        lblTitle.setFont(UIStyle.HEADER_FONT);
        lblTitle.setForeground(UIStyle.PRIMARY_COLOR);

        add(lblTitle, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.setFont(UIStyle.REGULAR_FONT);
        tabbedPane.setBackground(UIStyle.BG_COLOR);
        tabbedPane.setForeground(UIStyle.PRIMARY_COLOR);

        appointmentTable = createTable(new String[]{
            "Appointment ID",
            "Patient ID",
            "Doctor ID",
            "Date",
            "Time",
            "Status"
        });

        loadAppointmentReports();

        tabbedPane.addTab(
            "Appointment Reports",
            createTablePanel(appointmentTable)
        );
        
        medicalTable = createTable(new String[]{
        "Record ID",
        "Patient ID",
        "Doctor ID",
        "Symptoms",
        "Diagnosis",
        "Visit Date"
        });

        loadMedicalRecords();

        tabbedPane.addTab(
            "Medical Records",
            createTablePanel(medicalTable)
        );
        
        doctorTable = createTable(new String[]{
            "Doctor ID",
            "Number of Appointments"
        });

        loadDoctorStatistics();

        tabbedPane.addTab(
            "Appointments Per Doctor",
            createTablePanel(doctorTable)
        );

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JTable createTable(String[] columns) {

        DefaultTableModel model =
                new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);

        table.setFont(UIStyle.REGULAR_FONT);
        table.setRowHeight(30);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(202, 232, 245));
        table.setSelectionForeground(Color.BLACK);

        table.getTableHeader().setFont(UIStyle.BUTTON_FONT);
        table.getTableHeader().setBackground(UIStyle.SIDEBAR_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        return table;
    }

    private void loadAppointmentReports() {

        if (data == null || data.appointments == null) {
            return;
        }

        DefaultTableModel model =
                (DefaultTableModel) appointmentTable.getModel();

        for (Appointment appointment : data.appointments) {

            model.addRow(new Object[]{
                appointment.getAppointmentId(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getDate(),
                appointment.getTime(),
                appointment.getStatus()
            });
        }
    }

    private void loadMedicalRecords() {

        if (data == null || data.medicalRecords == null) {
            return;
        }

        DefaultTableModel model =
                (DefaultTableModel) medicalTable.getModel();

        for (MedicalRecord record : data.medicalRecords) {

            model.addRow(new Object[]{
                record.getRecordId(),
                record.getPatientId(),
                record.getDoctorId(),
                record.getSymptoms(),
                record.getDiagnosis(),
                record.getVisitDate()
            });
        }
    }
    private void loadDoctorStatistics() {

        if (data == null || data.appointments == null) {
            return;
        }

        Map<String, Integer> doctorCounts =
                new LinkedHashMap<>();

        for (Appointment appointment : data.appointments) {

            String doctorId = appointment.getDoctorId();

            doctorCounts.put(
                doctorId,
                doctorCounts.getOrDefault(doctorId, 0) + 1
            );
        }

        DefaultTableModel model =
                (DefaultTableModel) doctorTable.getModel();

        for (Map.Entry<String, Integer> entry
                : doctorCounts.entrySet()) {

            model.addRow(new Object[]{
                entry.getKey(),
                entry.getValue()
            });
        }
    }

    private JPanel createTablePanel(JTable table) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(UIStyle.BG_COLOR);
        panel.setBorder(new EmptyBorder(15, 5, 5, 5));
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
}
