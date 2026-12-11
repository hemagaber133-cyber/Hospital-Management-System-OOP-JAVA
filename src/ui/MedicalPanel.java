// Tasneem Sadek
package ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import models.Person;
import storage.HospitalData;

public class MedicalPanel extends JPanel {
    private HospitalData data;
    private Person currentUser;

    public MedicalPanel(HospitalData data, Person currentUser) {
        this.data = data;
        this.currentUser = currentUser;
        setLayout(new BorderLayout());
        setBackground(UIStyle.BG_COLOR);

        JLabel lbl = new JLabel("Medical Records Panel (Under Construction)", SwingConstants.CENTER);
        lbl.setFont(UIStyle.HEADER_FONT);
        add(lbl, BorderLayout.CENTER);
    }
}