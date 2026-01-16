package tracker;

import javax.swing.*;
import java.awt.*;
import java.time.*;
import java.util.Date;
import java.time.ZoneId;

public class TrackerPanel extends JPanel {

    private JComboBox<String> periodCombo;
    private DatabaseManager db;
    private StatsManager stats;
    private JSpinner dateSpinner;

    private JLabel fartLabel;
    private JLabel dumpLabel;

    public TrackerPanel(DatabaseManager db) {
        this.db = db;
        this.stats = new StatsManager(db);

        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5); // отступы
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Кнопки ---
        JButton fartButton = new JButton("Пук");
        JButton dumpButton = new JButton("Среньк");
        JButton resetButton = new JButton("Сбросить пуки с среньки");

        // --- Лейблы ---
        fartLabel = new JLabel("Количество пуков: 0", SwingConstants.CENTER);
        dumpLabel = new JLabel("Количество среньков: 0", SwingConstants.CENTER);

        // --- Календарь ---
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setValue(new Date()); // по умолчанию сегодня

        // --- Период ---
        String[] periods = {"День", "Неделя", "Месяц", "Год", "Все время"};
        periodCombo = new JComboBox<>(periods);
        periodCombo.setSelectedIndex(0);

        // --- Размещаем кнопки ---
        gbc.gridx = 0; gbc.gridy = 0; add(fartButton, gbc);
        gbc.gridx = 1; gbc.gridy = 0; add(dumpButton, gbc);

        // --- Размещаем лейблы ---
        gbc.gridx = 0; gbc.gridy = 1; add(fartLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; add(dumpLabel, gbc);

        // --- Размещаем календарь и период ---
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; add(new JLabel("Выберите дату:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; add(dateSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(new JLabel("Период:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; add(periodCombo, gbc);

        // --- Кнопка сброса ---
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        add(resetButton, gbc);

        // --- Слушатели ---
        fartButton.addActionListener(e -> {
            LocalDate today = LocalDate.now();
            db.addFart(today.toString());
            refresh();
        });

        dumpButton.addActionListener(e -> {
            LocalDate today = LocalDate.now();
            db.addDump(today.toString());
            refresh();
        });

        resetButton.addActionListener(e -> {
            db.resetAll();
            refresh();
        });

        periodCombo.addActionListener(e -> refresh());
        dateSpinner.addChangeListener(e -> refresh());

        refresh();
    }

    private void refresh() {
        Date spinnerDate = (Date) dateSpinner.getValue();
        LocalDate selectedDate = spinnerDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        String selectedPeriod = (String) periodCombo.getSelectedItem();

        StatsManager.Counts counts = stats.getStatsForDate(selectedDate, selectedPeriod);

        fartLabel.setText("Количество пуков: " + counts.farts);
        dumpLabel.setText("Количество среньков: " + counts.dumps);
    }
}