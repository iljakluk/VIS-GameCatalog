package cz.vis.ui;

import cz.vis.domain.model.Review;
import cz.vis.service.IReviewService;

import javax.swing.*;
import java.awt.*;

public class ReviewForm extends JDialog {

    private final int gameId;
    private final transient IReviewService reviewService;
    private final JSpinner ratingField = new JSpinner(new SpinnerNumberModel(8, 1, 10, 1));
    private final JTextField titleField = new JTextField();
    private final JTextField hoursField = new JTextField();
    private final JTextArea reviewField = new JTextArea(8, 35);
    private final JCheckBox spoilersBox = new JCheckBox("Contains spoilers");

    public ReviewForm(JDialog owner, int gameId, IReviewService reviewService) {
        super(owner, "My review", true);
        this.gameId = gameId;
        this.reviewService = reviewService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(content);
        JPanel fields = new JPanel(new GridLayout(4, 2, 8, 8));
        fields.add(new JLabel("Rating (1-10):"));
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) ratingField.getEditor();
        editor.getTextField().setHorizontalAlignment(SwingConstants.LEFT);
        fields.add(ratingField);
        fields.add(new JLabel("Title (optional):"));
        fields.add(titleField);
        fields.add(new JLabel("Hours played (optional):"));
        fields.add(hoursField);
        fields.add(new JLabel());
        fields.add(spoilersBox);
        content.add(fields, BorderLayout.NORTH);

        reviewField.setLineWrap(true);
        reviewField.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(reviewField);
        scroll.setBorder(BorderFactory.createTitledBorder("Review text (optional)"));
        content.add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton saveButton = new JButton("Save review");
        saveButton.addActionListener(_ -> saveReview());
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(_ -> dispose());
        buttons.add(saveButton);
        buttons.add(cancelButton);
        content.add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveButton);
        loadReview();
        pack();
        setLocationRelativeTo(owner);
    }

    private void loadReview() {
        Review review = reviewService.getMyReview(gameId);
        if (review != null) {
            ratingField.setValue(review.getRating());
            titleField.setText(review.getTitle());
            reviewField.setText(review.getReviewText());
            hoursField.setText(review.getHoursPlayed() == null ? "" : review.getHoursPlayed().toString());
            spoilersBox.setSelected(review.isContainsSpoilers());
        }
    }

    private void saveReview() {
        try {
            ratingField.commitEdit();
            Review review = new Review();
            review.setGameId(gameId);
            review.setRating((Integer) ratingField.getValue());
            review.setTitle(titleField.getText().trim());
            review.setReviewText(reviewField.getText().trim());
            String hours = hoursField.getText().trim();
            review.setHoursPlayed(hours.isEmpty() ? null : Integer.valueOf(hours));
            review.setContainsSpoilers(spoilersBox.isSelected());
            reviewService.saveReview(review);
            dispose();
        } catch (NumberFormatException | java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid rating and number of hours. " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
