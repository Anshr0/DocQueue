package GUIs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

// Template Method pattern: every form dialog is built and handled the same way
// (form rows, Submit/Cancel buttons, Cancel closes, Submit closes only if it worked).
// buildDialog() fixes those steps; subclasses only fill in the two hooks:
//   addFields() - which rows the form has
//   submit()    - what Submit does, returning true when the dialog can close
public abstract class FormDialogTemplate extends BaseDialog {
    private JPanel form;
    private GridBagConstraints constraints;
    private JButton submitButton;
    private JButton cancelButton;

    protected FormDialogTemplate(MainFrame frame, String title) {
        super(frame, title);
    }

    // The template method. Subclasses call it at the END of their constructor,
    // after their own fields are set, because addFields() uses those fields.
    protected final void buildDialog(String submitText) {
        form = new JPanel(new GridBagLayout());
        constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.gridy = 0;

        addFields();

        submitButton = new JButton(submitText);
        submitButton.addActionListener(this);
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(this);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(submitButton);
        buttons.add(cancelButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(frame);
    }

    // Adds one "label: field" row to the form. Only call this from addFields().
    protected final void addRow(String label, JComponent field) {
        // Multi-line fields (in a scroll pane) keep their label at the top
        constraints.anchor = (field instanceof JScrollPane)
                ? GridBagConstraints.NORTHWEST
                : GridBagConstraints.WEST;
        constraints.gridx = 0;
        form.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        form.add(field, constraints);
        constraints.gridy++;
    }

    @Override
    public final void actionPerformed(ActionEvent e) {
        if (e.getSource() == cancelButton) {
            dispose();
        } else if (e.getSource() == submitButton && submit()) {
            dispose();
        }
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // Hook: add the form's rows with addRow()
    protected abstract void addFields();

    // Hook: handle Submit. Return true to close the dialog, false to keep it open.
    protected abstract boolean submit();
}
