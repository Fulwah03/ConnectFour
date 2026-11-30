/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package connectfour;

/**
 *
 * @author razan
 */
import java.util.ArrayList;
import java.util.Random;

public class MCTSAgent{

    private final int aiPlayer;
    private final int opponentPlayer;
    private final Random random = new Random();
    private static final double EXPLORATION = Math.sqrt(2);

    // Constructor
    public MCTSAgentt(int aiPlayer) {

        if (aiPlayer != GameEngine.YELLOW && aiPlayer != GameEngine.RED) {
            throw new IllegalArgumentException("Invalid AI player");
        }

        this.aiPlayer = aiPlayer;
        if (aiPlayer == GameEngine.YELLOW) {
            this.opponentPlayer = GameEngine.RED;
        } else {
            this.opponentPlayer = GameEngine.YELLOW;
        }
    }

    // Node class
    private static class Node {

        int[][] board;
        int nextPlayer;
        int moveColumn;
        Node parent;
        ArrayList<Node> children;
        ArrayList<Integer> untriedMoves;
        int visits;
        double winScore;

        Node(int[][] board, int nextPlayer, Node parent, int moveColumn) {

            this.board = copyBoard(board);
            this.nextPlayer = nextPlayer;
            this.parent = parent;
            this.moveColumn = moveColumn;
            this.children = new ArrayList<>();
            this.untriedMoves = GameEngine.getLegalMoves(this.board);
            this.visits = 0;
            this.winScore = 0;
        }
    }

    // Copy board
    private static int[][] copyBoard(int[][] board) {

        int[][] copy = new int[GameEngine.ROWS][GameEngine.COLS];

        for (int row = 0; row < GameEngine.ROWS; row++) {
            for (int col = 0; col < GameEngine.COLS; col++) {
                copy[row][col] = board[row][col];
            }
        }
        return copy;
    }

    // Validate board
private void validateBoard(int[][] board) {
    if (board == null || board.length != GameEngine.ROWS) {
        throw new IllegalArgumentException("Invalid board");
    }
    for (int row = 0; row < GameEngine.ROWS; row++) {
        if (board[row] == null || board[row].length != GameEngine.COLS) {
            throw new IllegalArgumentException("Invalid board");
        }
        for (int col = 0; col < GameEngine.COLS; col++) {
            int cell = board[row][col];
            if (cell != GameEngine.EMPTY && cell != GameEngine.YELLOW && cell != GameEngine.RED) {
                throw new IllegalArgumentException("Invalid board cell");
            }
            // Check gravity rule
            if (cell != GameEngine.EMPTY && row < GameEngine.ROWS - 1) {
                if (board[row + 1][col] == GameEngine.EMPTY) {
                    throw new IllegalArgumentException("Invalid board: floating piece");
                }
            }
        }
    }
}
    // Check if the game is finish
    private boolean isTerminal(int[][] board) {
        return GameEngine.checkWin(board, GameEngine.YELLOW) || GameEngine.checkWin(board, GameEngine.RED) || GameEngine.isDraw(board);
    }

    // Selection
    private Node selectNode(Node node) {

        while (node.untriedMoves.isEmpty() && !node.children.isEmpty() && !isTerminal(node.board)) {
            node = selectBestChild(node);
        }
        return node;
    }

    // Select best child using UCT
    private Node selectBestChild(Node node) {

        Node bestChild = null;
        double bestScore;

        boolean maximizing = (node.nextPlayer == aiPlayer);

        if (maximizing) {
            bestScore = Double.NEGATIVE_INFINITY;
        } else {
            bestScore = Double.POSITIVE_INFINITY;
        }

        for (Node child : node.children) {

            double score;

            if (child.visits == 0) {
                if (maximizing) {
                    score = Double.POSITIVE_INFINITY;
                } else {
                    score = Double.NEGATIVE_INFINITY;
                }

            } else {

                double winRate = child.winScore / child.visits;

                double exploration = EXPLORATION * Math.sqrt(Math.log(node.visits) / child.visits);

                if (maximizing) {
                    score = winRate + exploration;
                } else {
                    score = winRate - exploration;
                }
            }

            if (maximizing && score > bestScore) {
                bestScore = score;
                bestChild = child;
            }

            if (!maximizing && score < bestScore) {
                bestScore = score;
                bestChild = child;
            }
        }

        return bestChild;
    }

    // Expansion
    private Node expandNode(Node node) {

        if (node.untriedMoves.isEmpty() || isTerminal(node.board)) {
            return node;
        }

        int index = random.nextInt(node.untriedMoves.size());
        int column = node.untriedMoves.remove(index);

        int[][] newBoard = copyBoard(node.board);

        if (!GameEngine.dropPiece(newBoard, column, node.nextPlayer)) {
            throw new IllegalStateException("Invalid move");
        }

        int nextPlayer;
        if (node.nextPlayer == GameEngine.YELLOW) {
            nextPlayer = GameEngine.RED;
        } else {
            nextPlayer = GameEngine.YELLOW;
        }

        Node child = new Node(newBoard, nextPlayer, node, column);
        node.children.add(child);
        return child;
    }

    // Simulation
    private double simulateRandomGame(Node node) {

        int[][] board = copyBoard(node.board);

        if (GameEngine.checkWin(board, aiPlayer)) {
            return 1;
        }
        if (GameEngine.checkWin(board, opponentPlayer)) {
            return -1;
        }
        if (GameEngine.isDraw(board)) {
            return 0;
        }

        int currentPlayer = node.nextPlayer;
        while (true) {
            ArrayList<Integer> moves = GameEngine.getLegalMoves(board);

            if (moves.isEmpty()) {
                return 0;
            }

            int column = moves.get(random.nextInt(moves.size()));

            if (!GameEngine.dropPiece(board, column, currentPlayer)) {
                throw new IllegalStateException("Invalid simulation move");
            }

            if (GameEngine.checkWin(board, currentPlayer)) {

                if (currentPlayer == aiPlayer) {
                    return 1;
                } else {
                    return -1;
                }
            }

            if (GameEngine.isDraw(board)) {
                return 0;
            }

            if (currentPlayer == GameEngine.YELLOW) {
                currentPlayer = GameEngine.RED;
            } else {
                currentPlayer = GameEngine.YELLOW;
            }
        }
    }
    // Backpropagation
    private void backpropagate(Node node, double result) {
        while (node != null) {
            node.visits++;
            node.winScore += result;

            node = node.parent;
        }
    }
    // Get best move
    public int getBestMove(int[][] board, int simulations) {
        validateBoard(board);
        if (simulations <= 0) {
            throw new IllegalArgumentException("Invalid simulations");
        }
        if (isTerminal(board)) {
            return -1;
        }

        ArrayList<Integer> legalMoves = GameEngine.getLegalMoves(board);
        if (legalMoves.isEmpty()) {
            return -1;
        }

        Node root = new Node(board, aiPlayer, null, -1);
        for (int i = 0; i < simulations; i++) {
            Node selected = selectNode(root);
            Node expanded = expandNode(selected);
            double result = simulateRandomGame(expanded);
            backpropagate(expanded, result);
        }
        Node bestChild = null;
        int mostVisits = -1;

        for (Node child : root.children) {
            if (child.visits > mostVisits) {
                mostVisits = child.visits;
                bestChild = child;
            }
        }

        if (bestChild == null) {
            return legalMoves.get(0);
        }
        return bestChild.moveColumn;
    }
}
