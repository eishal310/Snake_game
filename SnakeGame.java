package snakegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.Timer;

public class SnakeGame extends JFrame implements ActionListener {

    private final int TILE_SIZE = 25;
    private final int WIDTH, HEIGHT;
    private final Timer timer;

    // 0=UP, 1=DOWN, 2=LEFT, 3=RIGHT
    private int currentDirection = 3;

    // ===== DSA =====
    private ArrayList<Integer> scoreHistory = new ArrayList<>();
    private Stack<GameState> undoStack = new Stack<>();
    private Queue<Point> foodQueue = new LinkedList<>();
    private HashSet<Point> snakeSet = new HashSet<>();
    // ===============

    private LinkedList<Point> snake;
    private Point food;

    private boolean gameOver = false;
    private boolean gameStarted = false;

    // ===== GAME STATE FOR UNDO =====
    class GameState {
        LinkedList<Point> snake;
        Point food;
        int direction;

        GameState(LinkedList<Point> s, Point f, int d) {
            this.snake = new LinkedList<>(s);
            this.food = new Point(f);
            this.direction = d;
        }
    }
    // ==============================

    public SnakeGame() {

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle screenBounds = ge.getMaximumWindowBounds();
        WIDTH = screenBounds.width;
        HEIGHT = screenBounds.height;

        setTitle("Snake Game");
        setSize(WIDTH, HEIGHT);
        setUndecorated(true);
        setResizable(false);
        setBackground(Color.BLACK);
        setLocationRelativeTo(null);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {

                if (!gameStarted) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        gameStarted = true;
                        repaint();
                    }
                    return;
                }

                if (gameOver) {
                    if (e.getKeyCode() == KeyEvent.VK_R) restartGame();
                    else if (e.getKeyCode() == KeyEvent.VK_Q) System.exit(0);
                    return;
                }

                // ===== UNDO =====
                if (e.getKeyCode() == KeyEvent.VK_U) {
                    undoMove();
                    return;
                }

                // SAVE STATE ONLY ON USER MOVE
                undoStack.push(new GameState(snake, food, currentDirection));

                if (e.getKeyCode() == KeyEvent.VK_UP && currentDirection != 1) currentDirection = 0;
                else if (e.getKeyCode() == KeyEvent.VK_DOWN && currentDirection != 0) currentDirection = 1;
                else if (e.getKeyCode() == KeyEvent.VK_LEFT && currentDirection != 3) currentDirection = 2;
                else if (e.getKeyCode() == KeyEvent.VK_RIGHT && currentDirection != 2) currentDirection = 3;
            }
        });

        snake = new LinkedList<>();
        Point start = new Point(WIDTH / 2 / TILE_SIZE * TILE_SIZE,
                                HEIGHT / 2 / TILE_SIZE * TILE_SIZE);
        snake.add(start);
        snakeSet.add(start);

        spawnFood();

        timer = new Timer(100, this);
        timer.start();
    }

    // ===== QUEUE FOOD =====
    private void spawnFood() {
        while (foodQueue.size() < 3) {
            int x = (int) (Math.random() * (WIDTH / TILE_SIZE)) * TILE_SIZE;
            int y = (int) (Math.random() * (HEIGHT / TILE_SIZE)) * TILE_SIZE;
            Point p = new Point(x, y);
            if (!snake.contains(p)) foodQueue.offer(p);
        }
        food = foodQueue.poll();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameStarted && !gameOver) {
            moveSnake();
            checkCollision();
            repaint();
        }
    }

    private void moveSnake() {
        Point head = snake.getFirst();
        Point newHead = switch (currentDirection) {
            case 0 -> new Point(head.x, head.y - TILE_SIZE);
            case 1 -> new Point(head.x, head.y + TILE_SIZE);
            case 2 -> new Point(head.x - TILE_SIZE, head.y);
            default -> new Point(head.x + TILE_SIZE, head.y);
        };

        snake.addFirst(newHead);
        snakeSet.add(newHead);

        if (newHead.equals(food)) {
            spawnFood();
        } else {
            Point tail = snake.removeLast();
            snakeSet.remove(tail);
        }
    }

    private void checkCollision() {
        Point head = snake.getFirst();

        if (head.x < 0 || head.x >= WIDTH || head.y < 0 || head.y >= HEIGHT) {
            endGame();
            return;
        }

        if (snakeSet.contains(head) && snake.indexOf(head) != 0) {
            endGame();
        }
    }

    // ===== FIXED UNDO =====
    private void undoMove() {
        if (!undoStack.isEmpty()) {
            GameState prev = undoStack.pop();
            snake = prev.snake;
            food = prev.food;
            currentDirection = prev.direction;

            snakeSet.clear();
            snakeSet.addAll(snake);

            gameOver = false;
            repaint();
        }
    }

    private void endGame() {
        gameOver = true;
        scoreHistory.add(snake.size());
    }

    private void restartGame() {
        gameOver = false;
        gameStarted = true;

        snake.clear();
        snakeSet.clear();
        undoStack.clear();

        Point start = new Point(WIDTH / 2 / TILE_SIZE * TILE_SIZE,
                                HEIGHT / 2 / TILE_SIZE * TILE_SIZE);
        snake.add(start);
        snakeSet.add(start);

        foodQueue.clear();
        spawnFood();

        currentDirection = 3;
        repaint();
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        if (!gameStarted) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Snake Game", WIDTH / 2 - 70, HEIGHT / 2 - 80);
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.drawString("Press ENTER to Start", WIDTH / 2 - 100, HEIGHT / 2 + 20);
            g.drawString("Press U to Undo Move", WIDTH / 2 - 100, HEIGHT / 2 + 50);
            return;
        }

        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("GAME OVER!", WIDTH / 2 - 100, HEIGHT / 2 - 60);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("Your Score: " + (snake.size() - 1),
                         WIDTH / 2 - 80, HEIGHT / 2 - 20);
            g.drawString("Press R to Restart or Q to Quit",
                         WIDTH / 2 - 180, HEIGHT / 2 + 30);
            return;
        }

        g.setColor(Color.GREEN);
        for (Point p : snake) g.fillRect(p.x, p.y, TILE_SIZE, TILE_SIZE);

        g.setColor(Color.RED);
        g.fillOval(food.x, food.y, TILE_SIZE, TILE_SIZE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SnakeGame game = new SnakeGame();
            game.setVisible(true);
        });
    }
}
