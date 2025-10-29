package lk.ijse.dep.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.lang.Math;

public class AiPlayer extends Player {
    public static final int NUM_OF_COLS = 6; // user said columns = 6
    public static final int NUM_OF_ROWS = 5; // user said rows = 5
    private static final double c = Math.sqrt(2); // EXPLORATION_CONSTANT
    private static final int ITERATIONS = 1000;

    public AiPlayer(Board newBoard) {
        super(newBoard);
    }

    @Override
    public void movePiece(int col) {
        Winner winner;

        // Random random = new Random();

        // col = random.nextInt(Board.NUM_OF_COLS);

        // while (board.isLegalMove(col) == false) {
        // col = random.nextInt(Board.NUM_OF_COLS);
        // }

        Node root = new Node(BoardImpl.pieces, -1, Piece.GREEN, null);
        Node bestNode = MctsAlgorithm.MCTS(root, ITERATIONS);
        col = bestNode.moveCol;

        board.updateMove(col, Piece.GREEN);
        board.getBoardUI().update(col, false);

        winner = board.findWinner();

        if (winner.getWinningPiece() != Piece.EMPTY && winner != null) {
            board.getBoardUI().notifyWinner(winner);
            System.out.println("Notify Winner");

        } else if (!board.existLegalMoves() && winner != null) {
            board.getBoardUI().notifyWinner(new Winner(Piece.EMPTY));
            System.out.println("Draw");

        }

    }

    private static class MctsAlgorithm extends BoardImpl {
        static Random ran = new Random();

        public static double uctValue(Node node, int parentVisits) {
            if (node.visits == 0) {
                return Double.POSITIVE_INFINITY;
            }
            double exploitation = node.wins / node.visits;
            double exploration = c * Math.sqrt(Math.log(parentVisits) / node.visits);
            return exploitation + exploration;
        }

        public static Node MCTS(Node root, int iterations) {

            // Node roots = new Node(copyBoard(rootS), null, getOpponent(aiPiece), -1);
            for (int i = 0; i < iterations; i++) {
                // Selection
                Node node = root;
                while (!node.getLegalMoves().isEmpty()) {
                    Node bestChild = null;
                    double bestUctValue = Double.NEGATIVE_INFINITY;
                    for (Node child : node.children) {
                        double uctValue = uctValue(child, node.visits);
                        if (uctValue > bestUctValue) {
                            bestUctValue = uctValue;
                            bestChild = child;
                        }
                    }
                    node = bestChild;
                }
                // Expansion
                if (!isTerminal(node.gameState)) {
                    expandNode(node);
                }

                // Simulation

                Node nodeToExplore = node;
                if (!node.children.isEmpty()) {
                    nodeToExplore = node.children.get(ran.nextInt(node.children.size()));
                }

                double playoutResult = simulateRandomPlayout(nodeToExplore, Piece.GREEN);

                // Backpropagation
                backPropagate(nodeToExplore, playoutResult);

            }
            // 5. Choose the best move (most visits)
            Node bestChild = null;
            int maxVisits = -1;
            for (Node child : root.children) {
                if (child.visits > maxVisits) {
                    maxVisits = child.visits;
                    bestChild = child;
                }
            }
            System.out.println("hi");
            return bestChild;

        }

        private static void backPropagate(Node node, double result) {
            Node temp = node;
            while (temp != null) {
                temp.visits++;
                // We add result from the viewpoint of the player who moved to this node.
                // If the AI won the playout, nodes reached by AI's moves get +1; opponent nodes
                // get +0.
                temp.wins += result;
                temp = temp.parent;
            }
        }

        private static double simulateRandomPlayout(Node node, Piece aiPiece) {
            Piece[][] tempState = copyBoard(node.gameState);
            Piece currentPlayer = getOpponent(node.player); // next to move

            // if node is terminal, return immediate reward
            if (isTerminal(tempState)) {
                Piece winner = getWinner(tempState);
                if (winner == aiPiece)
                    return 1.0;
                if (winner == Piece.EMPTY)
                    return 0.5; // draw
                return 0.0;
            }

            // play random moves until terminal
            while (!isTerminal(tempState)) {
                List<Integer> moves = getLegalMoves(tempState);
                int move = moves.get(ran.nextInt(moves.size()));
                makeMoveInPlace(tempState, currentPlayer, move);
                currentPlayer = getOpponent(currentPlayer);
            }

            Piece winner = getWinner(tempState);
            if (winner == aiPiece)
                return 1.0;
            if (winner == Piece.EMPTY)
                return 0.5;
            return 0.0;
        }

        private static Piece[][] copyBoard(Piece[][] gameState) {
            Piece[][] copy = new Piece[NUM_OF_COLS][NUM_OF_ROWS];
            for (int i = 0; i < gameState.length; i++) {
                for (int j = 0; j < gameState[i].length; j++) {
                    copy[i][j] = gameState[i][j];
                }
            }
            return copy;
        }

        private static void expandNode(Node node) {
            List<Integer> legalMoves = node.getLegalMoves();
            for (int col : legalMoves) {
                // if already expanded for this column, skip
                boolean exists = false;
                for (Node ch : node.children) {
                    if (ch.moveCol == col) {
                        exists = true;
                        break; // stop checking once found
                    }
                }
                if (exists)
                    continue;

                Piece[][] newState = copyBoard(node.gameState);
                int newMoveCol = col;
                Piece currentPlayer = Piece.GREEN; // next mover
                makeMoveInPlace(newState, currentPlayer, col);
                Node child = new Node(newState, col, currentPlayer, node);
                node.children.add(child);
            }
        }

        private static Piece getOpponent(Piece p) {
            if (p == Piece.BLUE)
                return Piece.GREEN;
            if (p == Piece.GREEN)
                return Piece.BLUE;
            return Piece.EMPTY; // for unmatched, but shouldn't happen
        }

        public static boolean isTerminal(Piece[][] state) {
            return getWinner(state) != null || getLegalMoves(state).isEmpty();
        }

        private static boolean isLegalMove(Piece[][] state, int col) {
            if (findNextAvailableSpot(state, col) == -1) {
                return false;
            }
            return true;
        }

        public static int findNextAvailableSpot(Piece[][] state, int col) {

            for (int i = 0; i < NUM_OF_ROWS; i++) {
                if (state[col][i] == (Piece.EMPTY)) {
                    return i;
                }
            }

            return -1;
        }

        public static List<Integer> getLegalMoves(Piece[][] state) {
            ArrayList<Integer> availableMoves = new ArrayList<Integer>();
            for (int i = 0; i < NUM_OF_COLS; i++) {
                int spot = findNextAvailableSpot(state, i);
                if (spot == -1) {
                    continue;
                }
                availableMoves.add(spot);
            }
            return availableMoves;
        }

        public static boolean existLegalMoves(Piece[][] state) {
            for (int i = 0; i < NUM_OF_COLS; i++) {
                if (!(findNextAvailableSpot(state, i) == -1)) {
                    return true;
                }
            }
            return false;

        }

        private static void makeMoveInPlace(Piece[][] newState, Piece player, int col) {

            int availableRow = findNextAvailableSpot(newState, col);
            if (availableRow != -1) {
                newState[col][availableRow] = player;
            }

        }

        public static Piece getWinner(Piece[][] state) {
            Piece winningPiece;

            for (int col = 0; col < NUM_OF_COLS; col++) {
                for (int row = 0; row < NUM_OF_ROWS; row++) {

                    if (state[col][row] == Piece.EMPTY) {
                        continue;
                    }

                    if (row < NUM_OF_ROWS - 3) {
                        if (state[col][row] == state[col][row + 1] &&
                                state[col][row + 1] == state[col][row + 2] &&
                                state[col][row + 2] == state[col][row + 3]) {
                            if (state[col][row] == Piece.BLUE) {
                                winningPiece = Piece.BLUE;
                                System.out.println("player Win!");
                            } else {
                                winningPiece = Piece.GREEN;
                                System.out.println("Ai Win!");
                            }

                            return winningPiece;
                        }
                    }

                    if (col < NUM_OF_COLS - 3) {
                        if (state[col][row] == state[col + 1][row] &&
                                state[col + 1][row] == state[col + 2][row] &&
                                state[col + 2][row] == state[col + 3][row]) {
                            if (state[col][row] == Piece.BLUE) {
                                winningPiece = Piece.BLUE;
                                System.out.println("player Win!");
                            } else {
                                winningPiece = Piece.GREEN;
                                System.out.println("Ai Win!");
                            }

                            return winningPiece;
                        }
                    }
                }
            }
            // draw?
            if (getLegalMoves(state).isEmpty())
                return Piece.EMPTY;
            return null; // not terminal
        }

    }

    private static class Node {
        // The game state (your 2D array of pieces)
        // The player to move
        // The move that led to this state
        // The number of wins
        // The number of visits
        // The children nodes
        // The parent node

        Piece[][] gameState;
        Piece player;
        Node parent;
        int moveCol;
        List<Node> children = new ArrayList<Node>();
        int visits = 0;
        double wins = 0;

        public Node(Piece[][] gameState, int moveCol, Piece player, Node parent) {

            this.gameState = new Piece[NUM_OF_COLS][NUM_OF_ROWS];
            for (int i = 0; i < gameState.length; i++) {
                for (int j = 0; j < gameState[i].length; j++) {
                    this.gameState[i][j] = gameState[i][j];
                }
            }
            this.moveCol = moveCol;
            this.player = player;
            this.parent = parent;
        }

        public List<Integer> getLegalMoves() {
            ArrayList<Integer> availableMoves = new ArrayList<Integer>();
            for (int i = 0; i < NUM_OF_COLS; i++) {
                int spot = findNextAvailableSpot(gameState, i);
                if (spot == -1) {
                    continue;
                }
                availableMoves.add(spot);
            }
            return availableMoves;
        }

        public int findNextAvailableSpot(Piece[][] state, int col) {

            for (int i = 0; i < NUM_OF_ROWS; i++) {
                if (state[col][i] == (Piece.EMPTY)) {
                    return i;
                }
            }

            return -1;
        }

        public boolean isFullyExpanded() {
            List<Integer> legal = getLegalMoves();
            return children.size() == legal.size();
        }

        public boolean isLeaf() {
            return children.isEmpty();
        }

    }

}
