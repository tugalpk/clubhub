package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Etiket + alan satırlarından oluşan kayıt penceresi. Hata olursa kapanmaz, girilenler kaybolmaz. */
class FormDialog extends JDialog {

    interface SaveAction {
        void save() throws Exception;
    }

    private final JPanel fields = new JPanel(new GridBagLayout());
    private int rowCount = 0;

    FormDialog(Window owner, String title, SaveAction onSave) {
        super(owner, title, ModalityType.APPLICATION_MODAL);

        JButton btnSave = UITheme.primaryButton("Kaydet");
        JButton btnClose = UITheme.secondaryButton("Vazgeç");
        btnClose.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> {
            try {
                onSave.save();
                dispose();
            } catch (Exception ex) {
                PanelHelper.showError(this, ex);
            }
        });

        fields.setOpaque(false);
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(UITheme.CARD_BG);
        root.setBorder(new EmptyBorder(22, 26, 20, 26));
        root.add(fields, BorderLayout.CENTER);
        root.add(PanelHelper.flow(FlowLayout.RIGHT, btnClose, btnSave), BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnSave);
    }

    void addRow(String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = rowCount++;
        c.insets = new Insets(5, 0, 5, 12);
        c.anchor = GridBagConstraints.WEST;
        fields.add(PanelHelper.mutedLabel(label), c);
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        fields.add(field, c);
    }

    void open() {
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }
}
