package cz.vis.ui;

import cz.vis.domain.model.Favorite;
import cz.vis.service.IFavoriteService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FavoritesForm extends JDialog {

    private final transient IFavoriteService favoriteService;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Game ID", "Title", "Added at", "Personal note"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public FavoritesForm(JFrame owner, IFavoriteService favoriteService) {
        super(owner, "My favorites", true);
        this.favoriteService = favoriteService;
        setSize(780, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(owner);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(content);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(75);
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton removeButton = new JButton("Remove selected");
        removeButton.addActionListener(_ -> removeFavorite());
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(_ -> dispose());
        buttons.add(removeButton);
        buttons.add(closeButton);
        content.add(buttons, BorderLayout.SOUTH);
        loadFavorites();
    }

    private void loadFavorites() {
        tableModel.setRowCount(0);
        for (Favorite item : favoriteService.getMyFavorites()) {
            tableModel.addRow(new Object[]{item.getGame().getId(), item.getGame().getTitle(),
                    item.getAddedAt(), item.getPersonalNote()});
        }
    }

    private void removeFavorite() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a favorite first.");
            return;
        }
        int gameId = (Integer) tableModel.getValueAt(row, 0);
        try {
            favoriteService.removeFavorite(gameId);
            loadFavorites();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
