package GUIs;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import Models.Doctor;
import Models.Rating;

public class ViewRatingsDialog extends BaseDialog {
    private Doctor doctor;
    private JList<Rating> ratingList;
    private JLabel averageLabel;
    private JButton closeButton;

    public ViewRatingsDialog(MainFrame frame, Doctor doctor) {
        super(frame, "Ratings for " + doctor.getName());
        this.doctor = doctor;

        // Average rating, computed from the doctor's ratings each time
        ArrayList<Rating> ratings = doctor.getRatings();
        if (ratings.isEmpty()) {
            averageLabel = new JLabel("No ratings yet");
        } else {
            averageLabel = new JLabel(String.format("Average rating: %.1f / 5 (%d ratings)",
                    doctor.getAverageRating(), ratings.size()));
        }
        averageLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        // List of individual ratings
        DefaultListModel<Rating> model = new DefaultListModel<>();
        for (Rating r : ratings) {
            model.addElement(r);
        }
        ratingList = new JList<>(model);
        ratingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(ratingList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        closeButton = new JButton("Close");
        closeButton.addActionListener(this);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(closeButton);

        setLayout(new BorderLayout());
        add(averageLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        setSize(400, 300);
        setLocationRelativeTo(frame);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == closeButton) {
            dispose();
        }
    }
}