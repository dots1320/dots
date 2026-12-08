package cn.edu.gtiit.game2048;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * The 2048 game board: a square grid of {@link Cell}s plus the accumulated score.
 *
 * <p>Rules:
 * <ul>
 *   <li>A move (left, right, up or down) slides every tile as far as possible in that
 *       direction. When two tiles with the same value collide, they merge into a single
 *       tile with twice the value, and the score increases by the value of the new tile.</li>
 *   <li>A tile produced by a merge does not merge again during the same move:
 *       moving the row {@code [2, 2, 4, _]} left gives {@code [4, 4, _, _]}.</li>
 *   <li>When three or more equal tiles are in line, the tiles closest to the edge the
 *       tiles move towards merge first: moving {@code [2, 2, 2, _]} left gives
 *       {@code [4, 2, _, _]}, and moving it right gives {@code [_, _, 2, 4]}.</li>
 *   <li>A move returns {@code true} if and only if it changed the board. Moves never add
 *       tiles: the game calls {@link #addRandomTile()} after every move that changed the
 *       board.</li>
 *   <li>A new tile is a 2 with probability 0.9 and a 4 with probability 0.1, placed in an
 *       empty cell chosen uniformly at random.</li>
 *   <li>The player wins when some tile reaches {@link #WINNING_VALUE}, and loses when the
 *       board is full and no two adjacent cells (horizontally or vertically) can merge.</li>
 * </ul>
 *
 * <p>Representation invariant: {@code size > 0}; {@code grid} is a non-null
 * {@code size x size} matrix of non-null cells; {@code score >= 0}; {@code random != null}.
 *
 * <p>This class is not thread-safe.
 */
public final class Board {

    /**
     * Default number of rows (and columns) of a board.
     */
    public static final int DEFAULT_SIZE = 4;

    /**
     * A board containing a tile with at least this value is a winning board.
     */
    public static final int WINNING_VALUE = 2048;

    /**
     * Number of rows (and columns) of the board.
     */
    private final int size;

    /**
     * The cells of the board: {@code grid[row][col]} is the cell at row {@code row},
     * column {@code col}. Row 0 is the top row; column 0 is the leftmost column.
     */
    private final Cell[][] grid;

    /**
     * Source of randomness for new tiles. Passing a seeded {@link Random} makes a board
     * reproducible.
     */
    private final Random random;

    /**
     * Accumulated score.
     */
    private int score;

    /**
     * Creates a {@value #DEFAULT_SIZE} x {@value #DEFAULT_SIZE} board with two random tiles
     * and score 0.
     */
    public Board() {
        this(DEFAULT_SIZE);
    }

    /**
     * Creates a {@code size x size} board with two random tiles and score 0.
     *
     * @param size number of rows and columns
     * @throws IllegalArgumentException if {@code size <= 0}
     */
    public Board(int size) {
        this(size, new Random());
    }

    /**
     * Creates a {@code size x size} board with two random tiles and score 0, using the
     * given random generator for every random choice (pass a seeded {@link Random} to get
     * reproducible boards). On a 1 x 1 board, only one tile fits.
     *
     * @param size   number of rows and columns
     * @param random the random generator to use
     * @throws IllegalArgumentException if {@code size <= 0}
     * @throws NullPointerException     if {@code random} is {@code null}
     */
    public Board(int size, Random random) {
        if (size < 0) {
            throw new IllegalArgumentException("Board size must be positive: " + size);
        }
        this.size = size;
        this.random = Objects.requireNonNull(random, "random cannot be null");
        this.grid = new Cell[size][size];
        this.score = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                grid[r][c] = Cell.EMPTY;
            }
        }
        addRandomTile();
        addRandomTile();
    }

    /**
     * Copy constructor: creates a board with the same size, cells and score as
     * {@code other}. The new board is independent of {@code other}: changing one of them
     * does not change the other. Both boards share the random generator.
     *
     * @param other the board to copy
     * @throws NullPointerException if {@code other} is {@code null}
     */
    public Board(Board other) {
        this.size = other.size;
        this.random = other.random;
        this.score = other.score;
        this.grid = new Cell[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                this.grid[r][c] = other.grid[r][c];
            }
        }
    }

    /**
     * Creates a board with exactly the given cell values and score 0. No random tiles are
     * added, which makes this factory convenient for setting up specific game situations
     * (for instance, in tests).
     *
     * @param values {@code values[r][c]} is the value of the cell at row {@code r} and
     *               column {@code c} (0 for an empty cell); must be a non-empty square matrix
     * @return a new board with the given cells
     * @throws NullPointerException     if {@code values} or one of its rows is {@code null}
     * @throws IllegalArgumentException if {@code values} is empty or not square, or if it
     *                                  contains a value that is not a valid cell value
     */
    public static Board of(int[][] values) {
        return of(values, new Random());
    }

    /**
     * Same as {@link #of(int[][])}, but the board uses the given random generator for the
     * tiles added later by {@link #addRandomTile()}.
     *
     * @param values the cell values (see {@link #of(int[][])})
     * @param random the random generator to use
     * @return a new board with the given cells
     * @throws NullPointerException     if {@code values}, one of its rows, or {@code random}
     *                                  is {@code null}
     * @throws IllegalArgumentException if {@code values} is empty or not square, or if it
     *                                  contains a value that is not a valid cell value
     */
    public static Board of(int[][] values, Random random) {
        Objects.requireNonNull(values, "values cannot be null");
        Objects.requireNonNull(random, "random cannot be null");
        int n = values.length;
        if (n == 0) {
            throw new IllegalArgumentException("values cannot be empty");
        }
        Cell[][] cells = new Cell[n][n];
        for (int r = 0; r < n; r++) {
            Objects.requireNonNull(values[r], "row " + r + " cannot be null");
            if (values[r].length != n) {
                throw new IllegalArgumentException("values must be a square matrix");
            }
            for (int c = 0; c < n; c++) {
                cells[r][c] = values[r][c] == 0 ? Cell.EMPTY : new Cell(values[r][c]);
            }
        }
        return new Board(cells, random);
    }

    /**
     * Creates a board with the given (already validated) cells, score 0 and no random tiles.
     */
    private Board(Cell[][] cells, Random random) {
        this.size = cells.length;
        this.grid = cells;
        this.random = random;
        this.score = 0;
    }

    /**
     * Returns the number of rows (and columns) of this board.
     *
     * @return the size of this board
     */
    public int getSize() {
        return size;
    }

    /**
     * Returns the accumulated score.
     *
     * @return the score
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns the cell at the given position.
     *
     * @param row the row, from 0 (top) to {@code getSize() - 1}
     * @param col the column, from 0 (left) to {@code getSize() - 1}
     * @return the cell at row {@code row} and column {@code col}
     * @throws IndexOutOfBoundsException if the position is outside the board
     */
    public Cell getCell(int row, int col) {
        validatePosition(row, col);
        return grid[row][col];
    }

    /**
     * Replaces the cell at the given position. The score does not change.
     *
     * @param row  the row, from 0 (top) to {@code getSize() - 1}
     * @param col  the column, from 0 (left) to {@code getSize() - 1}
     * @param cell the new cell
     * @throws IndexOutOfBoundsException if the position is outside the board
     * @throws IllegalArgumentException  if {@code cell} is {@code null}
     */
    public void setCell(int row, int col, Cell cell) {
        validatePosition(row, col);
        if (cell == null) {
            throw new IllegalArgumentException("Cell cannot be null");
        }
        grid[row][col] = cell;
    }

    /**
     * Checks that a position is inside the board.
     *
     * @throws IndexOutOfBoundsException if the position is outside the board
     */
    private void validatePosition(int row, int col) {
        if (row < 0 || row >= size || col < 0 || col >= size) {
            throw new IndexOutOfBoundsException(String.format(
                    "Position (%d, %d) is out of bounds for a board of size %d", row, col, size));
        }
    }

    /**
     * Returns the positions of all empty cells.
     *
     * @return a new set with the position of every empty cell (empty if the board is full)
     */
    public Set<Position> getEmptyPositions() {
        // TODO (Phase 1): implement this method as specified above.
        Set<Position> emptyPositions = new HashSet<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (grid[r][c].isEmpty()) {
                    emptyPositions.add(new Position(r, c));
                }
            }
        }
        return emptyPositions;
    }

    /**
     * Checks whether the board has at least one empty cell.
     *
     * @return {@code true} if some cell is empty
     */
    public boolean hasEmptyCells() {
        // TODO (Phase 1): implement this method as specified above.
        return !getEmptyPositions().isEmpty();
    }

    /**
     * Checks whether the board is full.
     *
     * @return {@code true} if no cell is empty
     */
    public boolean isFull() {
        // TODO (Phase 1): implement this method as specified above.
        return !hasEmptyCells();
    }

    /**
     * Returns the largest value on the board.
     *
     * @return the largest cell value, or 0 if every cell is empty
     */
    public int getMaxValue() {
        // TODO (Phase 1): implement this method as specified above.
        int maxValue = 0;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int cellValue = grid[r][c].getValue();
                if (cellValue > maxValue) {
                    maxValue = cellValue;
                }
            }
        }
        return maxValue;
    }

    /**
     * Checks whether this is a winning board.
     *
     * @return {@code true} if some cell has a value greater than or equal to
     *         {@link #WINNING_VALUE}
     */
    public boolean isWinningBoard() {
        // TODO (Phase 1): implement this method as specified above.
        return getMaxValue() >= WINNING_VALUE;
    }

    /**
     * Checks whether this is a losing board: the board is full and no two adjacent cells
     * (horizontally or vertically) can merge, so no move can change the board.
     *
     * @return {@code true} if the game is over
     */
    public boolean isLosingBoard() {
        if (hasEmptyCells()) {
            return false;
        }
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size - 1; c++) {
                Cell current = grid[r][c];
                // right neighbour
                if (current.canMergeWith(grid[r][c + 1])) {
                    return false;
                }
                // lower neighbour
                if (r + 1 < size && current.canMergeWith(grid[r + 1][c])) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Moves the tiles in the given direction.
     *
     * @param direction the direction of the move
     * @return {@code true} if the board changed
     * @throws NullPointerException if {@code direction} is {@code null}
     */
    public boolean move(Direction direction) {
        // TODO (Phase 1): implement this method as specified above.
        if (direction == null) {
            throw new NullPointerException("Direction cannot be null");
        }
        switch (direction) {
            case UP:
                return moveUp();
            case DOWN:
                return moveDown();
            case LEFT:
                return moveLeft();
            case RIGHT:
                return moveRight();
            default:
                throw new IllegalArgumentException("Unknown direction: " + direction);
        }
    }

    // ======================= MOVES =======================

    /**
     * Moves all tiles to the left (see the rules in the class documentation).
     *
     * @return {@code true} if the board changed
     */
    public boolean moveLeft() {
        Board previous = new Board(this);
        for (int row = 0; row < size; row++) {
            // Collect the row, from left to right
            List<Cell> line = new ArrayList<>();
            for (int col = 0; col < size; col++) {
                line.add(grid[row][col]);
            }
            // Remove the empty cells
            List<Cell> tiles = new ArrayList<>();
            for (Cell cell : line) {
                if (!cell.isEmpty()) {
                    tiles.add(cell);
                }
            }
            // Merge equal neighbours, starting at the left edge
            List<Cell> merged = new ArrayList<>();
            int i = 0;
            while (i < tiles.size()) {
                if (i + 1 < tiles.size() && tiles.get(i).canMergeWith(tiles.get(i + 1))) {
                    Cell mergedCell = tiles.get(i).mergeWith(tiles.get(i + 1));
                    merged.add(mergedCell);
                    score += mergedCell.getValue();
                    i += 2;
                } else {
                    merged.add(tiles.get(i));
                    i++;
                }
            }
            // Fill up with empty cells
            while (merged.size() < size) {
                merged.add(Cell.EMPTY);
            }
            // Write the row back, from left to right
            for (int col = 0; col < size; col++) {
                grid[row][col] = merged.get(col);
            }
        }
        return !this.equals(previous);
    }

    /**
     * Moves all tiles to the right (see the rules in the class documentation).
     *
     * @return {@code true} if the board changed
     */
    public boolean moveRight() {
        Board previous = new Board(this);
        for (int row = 0; row < size; row++) {
            // Collect the row, from right to left
            List<Cell> line = new ArrayList<>();
            for (int col = size - 1; col >= 0; col--) {
                line.add(grid[row][col]);
            }
            // Remove the empty cells
            List<Cell> tiles = new ArrayList<>();
            for (Cell cell : line) {
                if (!cell.isEmpty()) {
                    tiles.add(cell);
                }
            }
            // Merge equal neighbours, starting at the right edge
            List<Cell> merged = new ArrayList<>();
            int i = 0;
            while (i < tiles.size()) {
                if (i + 1 < tiles.size() && tiles.get(i).canMergeWith(tiles.get(i + 1))) {
                    Cell mergedCell = tiles.get(i).mergeWith(tiles.get(i + 1));
                    merged.add(mergedCell);
                    score += tiles.get(i).getValue();
                    i += 2;
                } else {
                    merged.add(tiles.get(i));
                    i++;
                }
            }
            // Fill up with empty cells
            while (merged.size() < size) {
                merged.add(Cell.EMPTY);
            }
            // Write the row back, from right to left
            for (int k = 0; k < size; k++) {
                grid[row][size - 1 - k] = merged.get(k);
            }
        }
        return !this.equals(previous);
    }

    /**
     * Moves all tiles up (see the rules in the class documentation).
     *
     * @return {@code true} if the board changed
     */
    public boolean moveUp() {
        Board previous = new Board(this);
        for (int col = 0; col < size; col++) {
            // Collect the column, from top to bottom, skipping empty cells
            List<Cell> tiles = new ArrayList<>();
            for (int row = 0; row < size; row++) {
                if (!grid[row][col].isEmpty()) {
                    tiles.add(grid[row][col]);
                }
            }
            // Merge each tile into the previous one when possible, starting at the top edge
            List<Cell> merged = new ArrayList<>();
            for (Cell tile : tiles) {
                int last = merged.size() - 1;
                if (last >= 0 && merged.get(last).canMergeWith(tile)) {
                    Cell mergedCell = merged.get(last).mergeWith(tile);
                    merged.set(last, mergedCell);
                    score += mergedCell.getValue();
                } else {
                    merged.add(tile);
                }
            }
            // Fill up with empty cells
            while (merged.size() < size) {
                merged.add(Cell.EMPTY);
            }
            // Write the column back, from top to bottom
            for (int row = 0; row < size; row++) {
                grid[row][col] = merged.get(row);
            }
        }
        return !this.equals(previous);
    }

    /**
     * Moves all tiles down (see the rules in the class documentation).
     *
     * @return {@code true} if the board changed
     */
    public boolean moveDown() {
        Board previous = new Board(this);
        for (int col = 0; col < size; col++) {
            // Collect the column, from bottom to top
            List<Cell> line = new ArrayList<>();
            for (int row = size - 1; row >= 0; row--) {
                line.add(grid[row][col]);
            }
            // Remove the empty cells
            List<Cell> tiles = new ArrayList<>();
            for (Cell cell : line) {
                if (!cell.isEmpty()) {
                    tiles.add(cell);
                }
            }
            // Merge equal neighbours, starting at the bottom edge
            List<Cell> merged = new ArrayList<>();
            int i = 0;
            while (i < tiles.size()) {
                if (i + 1 < tiles.size() && tiles.get(i).canMergeWith(tiles.get(i + 1))) {
                    Cell mergedCell = tiles.get(i).mergeWith(tiles.get(i + 1));
                    merged.add(mergedCell);
                    score += mergedCell.getValue();
                    i += 2;
                } else {
                    merged.add(tiles.get(i));
                    i++;
                }
            }
            // Fill up with empty cells
            while (merged.size() < size) {
                merged.add(Cell.EMPTY);
            }
            // Write the column back, from bottom to top
            for (int k = 0; k < size; k++) {
                grid[size - 1 - k][col] = merged.get(k);
            }
        }
        return !this.equals(previous);
    }

    // ======================= RANDOM TILES =======================

    /**
     * Adds a new tile in an empty cell chosen uniformly at random. The new tile is a 2 with
     * probability 0.9 and a 4 with probability 0.1. The score does not change.
     *
     * @return {@code true} if a tile was added, {@code false} if the board was full
     *         (in which case the board does not change)
     */
    public boolean addRandomTile() {
        List<Position> empty = new ArrayList<>(getEmptyPositions());
        if (empty.isEmpty()) {
            return false;
        }
        // Sort the positions so that a seeded Random always picks the same cell
        empty.sort(Comparator.comparingInt(Position::row).thenComparingInt(Position::col));
        Position position = empty.get(random.nextInt(empty.size()));
        int value = random.nextInt(10) > 9 ? 4 : 2;
        grid[position.row()][position.col()] = new Cell(value);
        return true;
    }

    // ======================= OBJECT METHODS =======================

    /**
     * Two boards are equal if and only if they have the same size, the same cells and the
     * same score. The random generator is not taken into account.
     *
     * @param o the object to compare with
     * @return {@code true} if {@code o} is an equal board
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Board other = (Board) o;
        return size == other.size
                && score == other.score
                && Arrays.deepEquals(grid, other.grid);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code of this board
     */
    @Override
    public int hashCode() {
        return Objects.hash(size, score, grid);
    }

    /**
     * Returns the score followed by a drawing of the grid.
     *
     * @return a string representation of this board
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Score: ").append(score).append('\n');
        String separator = "+" + "------+".repeat(size) + "\n";
        for (int r = 0; r < size; r++) {
            sb.append(separator).append('|');
            for (int c = 0; c < size; c++) {
                Cell cell = grid[r][c];
                sb.append(cell.isEmpty() ? "      " : String.format("%6d", cell.getValue()));
                sb.append('|');
            }
            sb.append('\n');
        }
        sb.append(separator);
        return sb.toString();
    }

    // ======================= NESTED TYPES =======================

    /**
     * The four directions in which tiles can move.
     */
    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    /**
     * A position on the board.
     *
     * @param row the row (0 is the top row)
     * @param col the column (0 is the leftmost column)
     */
    public record Position(int row, int col) {
        @Override
        public String toString() {
            return "(" + row + ", " + col + ")";
        }
    }
}
