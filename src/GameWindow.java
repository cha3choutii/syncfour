import java.awt.*;
import javax.swing.*;

public class GameWindow extends JFrame {
    private GameState game = new GameState();

    private final JLabel status = new JLabel(
        "", SwingConstants.CENTER
    );

    private final JButton[] columnButtons =
        new JButton[GameState.COLUMNS];

    private final BoardPanel boardPanel = new BoardPanel();

    public GameWindow() {
        super("SyncFour - Local Game");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        status.setFont(new Font("SansSerif", Font.BOLD, 20));
        status.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 5, 10)
        );

        JPanel controls = new JPanel(
            new GridLayout(1, GameState.COLUMNS, 8, 0)
        );
        controls.setBorder(
            BorderFactory.createEmptyBorder(5, 20, 5, 20)
        );

        for (int column = 0; column < GameState.COLUMNS; column++) {
            final int selectedColumn = column;

            JButton button = new JButton(
                Integer.toString(column + 1)
            );

            button.addActionListener(
                event -> playColumn(selectedColumn)
            );

            columnButtons[column] = button;
            controls.add(button);
        }

        JPanel header = new JPanel(new BorderLayout());
        header.add(status, BorderLayout.NORTH);
        header.add(controls, BorderLayout.SOUTH);

        JButton restart = new JButton("New game");
        restart.addActionListener(event -> {
            game = new GameState();
            refresh();
        });

        JPanel footer = new JPanel();
        footer.add(restart);

        add(header, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        refresh();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void playColumn(int column) {
        try {
            game.play(column);
            refresh();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Move rejected",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void refresh() {
        if (game.getWinner() != 0) {
            status.setText(
                playerName(game.getWinner()) + " wins!"
            );
        } else if (game.isDraw()) {
            status.setText("Draw!");
        } else {
            status.setText(
                playerName(game.getCurrentPlayer())
                + "'s turn - choose a column"
            );
        }

        for (int column = 0; column < GameState.COLUMNS; column++) {
            columnButtons[column].setEnabled(
                !game.isGameOver()
                && game.getCell(0, column) == 0
            );
        }

        boardPanel.repaint();
    }

    private String playerName(int player) {
        return player == 1 ? "Red" : "Yellow";
    }

    private class BoardPanel extends JPanel {
        BoardPanel() {
            setPreferredSize(new Dimension(630, 540));
            setBackground(new Color(30, 70, 150));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            try {
                g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                double cellWidth =
                    getWidth() / (double) GameState.COLUMNS;
                double cellHeight =
                    getHeight() / (double) GameState.ROWS;

                int diameter = (int) (
                    Math.min(cellWidth, cellHeight) * 0.78
                );

                for (int row = 0; row < GameState.ROWS; row++) {
                    for (int column = 0;
                            column < GameState.COLUMNS;
                            column++) {

                        int value = game.getCell(row, column);

                        Color discColor = switch (value) {
                            case 1 -> new Color(225, 65, 65);
                            case 2 -> new Color(250, 205, 55);
                            default -> new Color(235, 240, 250);
                        };

                        int x = (int) (
                            column * cellWidth
                            + (cellWidth - diameter) / 2
                        );

                        int y = (int) (
                            row * cellHeight
                            + (cellHeight - diameter) / 2
                        );

                        g.setColor(discColor);
                        g.fillOval(x, y, diameter, diameter);
                    }
                }
            } finally {
                g.dispose();
            }
        }
    }
}