// Ziad Mahmoud
package ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import storage.HospitalData;

public class ReportsPanel extends JPanel {
    private HospitalData data;

    public ReportsPanel(HospitalData data) {
        this.data = data;
        setLayout(new BorderLayout());
        setBackground(UIStyle.BG_COLOR);

        JLabel lbl = new JLabel("Reports & Statistics Panel (Under Construction)", SwingConstants.CENTER);
        lbl.setFont(UIStyle.HEADER_FONT);
        add(lbl, BorderLayout.CENTER);
    }
}