import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

// Draws the maze and lets the user click cells to toggle dead blocks.
public class MazePanel extends JPanel {
    static final int CELL = 40;

    private final Maze maze;

    public MazePanel(int n) {
        maze = new Maze(n, this::repaint);
        setPreferredSize(new Dimension(n * CELL, n * CELL));
        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                toggleCell(e.getY() / CELL, e.getX() / CELL);
            }
        });
    }

    public void solve() {
        maze.solve();
    }

    private void toggleCell(int r, int c) {
        if (r >= maze.size() || c >= maze.size()) return;
        maze.toggle(r, c);
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawCells(g);
        drawSolution(g);
        drawGridLines(g);
    }

    private void drawCells(Graphics g) {
        for (int r = 0; r < maze.size(); r++) {
            for (int c = 0; c < maze.size(); c++) {
                g.setColor(cellColor(r, c));
                g.fillRect(c * CELL, r * CELL, CELL, CELL);
            }
        }
    }

    private Color cellColor(int r, int c) {
        if (!maze.isOpen(r, c)) return Color.BLACK;
        if (maze.hasRat(r, c)) return Color.ORANGE;
        return Color.WHITE;
    }

    private void drawSolution(Graphics g) {
        List<int[]> solution = maze.getSolution();
        if (solution == null) return;
        g.setColor(Color.GREEN);
        for (int[] cell : solution) {
            g.fillRect(cell[1] * CELL, cell[0] * CELL, CELL, CELL);
        }
    }

    private void drawGridLines(Graphics g) {
        int length = maze.size() * CELL;
        g.setColor(Color.GRAY);
        for (int i = 0; i <= maze.size(); i++) {
            g.drawLine(0, i * CELL, length, i * CELL);
            g.drawLine(i * CELL, 0, i * CELL, length);
        }
    }
}
