import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Semaphore;

// Logic only: the maze and the multithreaded rat search. No GUI code here.
public class Maze {
    static final int DELAY_MS = 200;

    private final int n;
    private final boolean[][] open;  // true = 1 (usable), false = 0 (dead end)
    private int[][] ratsOnCell;      // how many rats currently have this cell in their path
    private List<int[]> solution;
    private volatile boolean found;
    private Semaphore freeThreads;
    private final Runnable onChange; // called whenever the GUI should redraw

    public Maze(int n, Runnable onChange) {
        this.n = n;
        this.onChange = onChange;
        open = new boolean[n][n];
        ratsOnCell = new int[n][n];
        for (boolean[] row : open) Arrays.fill(row, true);
    }

    public int size() {
        return n;
    }

    public boolean isOpen(int r, int c) {
        return open[r][c];
    }

    public synchronized boolean hasRat(int r, int c) {
        return ratsOnCell[r][c] > 0;
    }

    public List<int[]> getSolution() {
        return solution;
    }

    public void toggle(int r, int c) {
        open[r][c] = !open[r][c];
    }

    public void solve() {
        found = false;
        solution = null;
        ratsOnCell = new int[n][n];
        freeThreads = new Semaphore(Runtime.getRuntime().availableProcessors() - 1);
        new Thread(() -> explore(0, 0, new ArrayList<>())).start();
    }

    private void explore(int r, int c, List<int[]> path) {
        if (found || !canGo(r, c)) return;
        enterCell(r, c, path);
        if (isDestination(r, c)) {
            saveSolution(path);
            return;
        }
        exploreNext(r, c, path);
        if (!found) leaveCell(r, c, path);
    }

    // The rat moves only forward (right) or down.
    private void exploreNext(int r, int c, List<int[]> path) {
        boolean right = canGo(r, c + 1);
        boolean down = canGo(r + 1, c);
        if (right && down && freeThreads.tryAcquire()) {
            exploreInNewThread(r + 1, c, path);
            explore(r, c + 1, path);
        } else {
            if (right) explore(r, c + 1, path);
            if (down) explore(r + 1, c, path);
        }
    }

    private void exploreInNewThread(int r, int c, List<int[]> path) {
        List<int[]> copy = new ArrayList<>(path);
        new Thread(() -> {
            explore(r, c, copy);
            freeThreads.release();
        }).start();
    }

    private boolean canGo(int r, int c) {
        return r < n && c < n && open[r][c];
    }

    private boolean isDestination(int r, int c) {
        return r == n - 1 && c == n - 1;
    }

    private void enterCell(int r, int c, List<int[]> path) {
        path.add(new int[]{r, c});
        changeRatCount(r, c, 1);
        onChange.run();
        pause();
    }

    private void leaveCell(int r, int c, List<int[]> path) {
        path.remove(path.size() - 1);
        changeRatCount(r, c, -1);
        onChange.run();
        pause();
    }

    private void saveSolution(List<int[]> path) {
        found = true;
        solution = new ArrayList<>(path);
        onChange.run();
    }

    private synchronized void changeRatCount(int r, int c, int delta) {
        ratsOnCell[r][c] += delta;
    }

    private void pause() {
        try {
            Thread.sleep(DELAY_MS);
        } catch (InterruptedException ignored) {
        }
    }
}
