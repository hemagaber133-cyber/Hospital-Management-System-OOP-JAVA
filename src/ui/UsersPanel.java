// Ziad mahmoud
package ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import storage.HospitalData;

public class UsersPanel extends JPanel {
    private HospitalData data;

    public UsersPanel(HospitalData data) {
        this.data = data;
        setLayout(new BorderLayout());
        setBackground(UIStyle.BG_COLOR);

        JLabel lbl = new JLabel("Users Management Panel (Under Construction)", SwingConstants.CENTER);
        lbl.setFont(UIStyle.HEADER_FONT);
        add(lbl, BorderLayout.CENTER);
    }
}