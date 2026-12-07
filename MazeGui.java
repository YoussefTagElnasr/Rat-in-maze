import javax.swing.*;
import java.awt.*;

// Main window: size input, Generate and Solve buttons, and the maze panel.
public class MazeGui {
    private final JFrame frame = new JFrame("Rat in a Maze");
    private final JTextField sizeField = new JTextField("6", 4);
    private final JLabel status = new JLabel("Click cells to make them dead blocks.");
    private final JPanel holder = new JPanel();
    private MazePanel mazePanel;

    public MazeGui() {
        frame.add(createTopBar(), BorderLayout.NORTH);
        frame.add(holder, BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }

    private JPanel createTopBar() {
        JButton generate = new JButton("Generate");
        JButton solve = new JButton("Solve");
        generate.addActionListener(e -> generateMaze());
        solve.addActionListener(e -> solveMaze());

        JPanel top = new JPanel();
        top.add(new JLabel("N:"));
        top.add(sizeField);
        top.add(generate);
        top.add(solve);
        return top;
    }

    private void generateMaze() {
        int n = readSize();
        if (n < 2) {
            status.setText("Enter a number >= 2");
            return;
        }
        showMaze(new MazePanel(n));
    }

    private int readSize() {
        try {
            return Integer.parseInt(sizeField.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void showMaze(MazePanel panel) {
        mazePanel = panel;
        holder.removeAll();
        holder.add(mazePanel);
        status.setText("Click cells to make them dead blocks.");
        frame.pack();
    }

    private void solveMaze() {
        if (mazePanel != null) mazePanel.solve();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MazeGui::new);
    }
}
