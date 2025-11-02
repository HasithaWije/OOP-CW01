package lk.ijse.dep.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.lang.Math;

public class AiPlayer extends Player {
    public static final int NUM_OF_COLS = 6; // user said columns = 6
    public static final int NUM_OF_ROWS = 5; // user said rows = 5
    private static final double C = Math.sqrt(2); // EXPLORATION_CONSTANT
    private static final int ITERATIONS = 10;
    private static final double WIN_REWARD = 1.0;
    private static final double DRAW_REWARD = 0.5;
    private static final double LOSS_REWARD = 0.0;
    private static final Piece AI_PIECE = Piece.GREEN;

    public AiPlayer(Board newBoard) {
        super(newBoard);
    }

    @Override
    public void movePiece(int col) {
        Winner winner;

        /*
         * Random random = new Random();
         * col = random.nextInt(Board.NUM_OF_COLS);
         * while (board.isLegalMove(col) == false) {
         * col = random.nextInt(Board.NUM_OF_COLS);
         * }
         */

        Node root = new Node(board.getPieces(), -1, AI_PIECE, null);

        // ensure legal move
        do {
            try {
                Node bestNode = MctsAlgorithm.getBestNode(root);
                col = bestNode.moveCol;
                System.out.println(bestNode.wins + " wins out of " + bestNode.visits + " visits for column " + col);
            } catch (Exception e) {
                // e.printStackTrace();
            }

        } while (!board.isLegalMove(col));

        board.updateMove(col, Piece.GREEN);
        board.getBoardUI().update(col, false);

        winner = board.findWinner();

        if (winner.getWinningPiece() != Piece.EMPTY) {
            board.getBoardUI().notifyWinner(winner);
            System.out.println("Notify Winner");

        } else if (!board.existLegalMoves()) {
            board.getBoardUI().notifyWinner(new Winner(Piece.EMPTY));
            System.out.println("Draw");

        }

    }

    private static class MctsAlgorithm {
        static Random ran = new Random();

        public static Node getBestNode(Node root) throws Exception {
            if (root == null) {
                return null;
            }
            // set root player to HumanPlayer.
            // because first move is always by HumanPlayer.
            root.player = switchPlayer(AI_PIECE);

            for (int i = 0; i < ITERATIONS; i++) {

                // Step 01: Selection
                /*
                 * In the selection phase, the algorithm traverses the tree from the root node,
                 * choosing child nodes based on the highest UCT (Upper Confidence Bound for
                 * Trees) value.
                 * This process continues until it reaches a leaf node or a terminal game state.
                 */
                Node currentNode = root;
                while (!currentNode.isLeaf() && !isTerminal(currentNode.gameState)) {
                    Node bestChild = null;
                    double bestChildUCT = Double.NEGATIVE_INFINITY;
                    for (Node child : currentNode.children) {
                        double uctValue = uctValue(child, currentNode.visits);
                        if (uctValue > bestChildUCT) {
                            bestChildUCT = uctValue;
                            bestChild = child;
                        }
                    }
                    currentNode = bestChild;
                }

                // Step 02: Expansion
                /*
                 * In the expansion phase, if the selected node is not a terminal state, the
                 * algorithm generates all possible child nodes (i.e., all legal moves from the
                 * current game state) and adds them to the tree.
                 */
                if (currentNode.isLeaf() && !isTerminal(currentNode.gameState)) {
                    expandNode(currentNode);
                }

                // Step 03: Simulation
                /*
                 * In the simulation phase, the algorithm performs a random playout (also known
                 * as a rollout) from the selected node. It simulates random moves for both
                 * players until it reaches a terminal state (win, loss, or draw).
                 */
                Node nodeToExplore = currentNode;
                if (!currentNode.isLeaf()) {
                    nodeToExplore = currentNode.children.get(ran.nextInt(currentNode.children.size()));
                }

                double playoutResult = simulateRandomPlayout(nodeToExplore);

                // Step 04: Backpropagation
                /*
                 * In the backpropagation phase, the algorithm updates the statistics (number of
                 * visits and wins) for each node along the path from the explored node back to
                 * the root node based on the result of the simulation.
                 */
                backPropagate(nodeToExplore, playoutResult);

            }
            // return the child with the most win rate
            Node bestChild = null;
            double bestWinRate = Double.NEGATIVE_INFINITY;
            for (Node child : root.children) {
                // avoid division by zero
                double winRate = (child.visits == 0)
                        ? Double.NEGATIVE_INFINITY
                        : ((double) child.wins / child.visits);
                if (winRate > bestWinRate) {
                    bestWinRate = winRate;
                    bestChild = child;
                }
            }
            // fallback if all children have 0 visits
            if (bestChild == null && !root.children.isEmpty()) {
                bestChild = root.children.get(0);
            }
            if (bestChild != null)
                System.out.println("Best win rate: " + bestWinRate + " (visits: " + bestChild.visits + ")");
            return bestChild;

        }

        // get uct value of each node
        public static double uctValue(Node node, int parentVisits) {
            if (node.visits == 0) {
                return Double.POSITIVE_INFINITY;
            }
            double exploitation = node.wins / node.visits;
            // guard log(0)
            double exploration = C * Math.sqrt(Math.log(Math.max(1, parentVisits)) / node.visits);
            return exploitation + exploration;
        }

        private static void backPropagate(Node node, double result) {
            Node temp = node;
            while (temp != null) {
                temp.visits++;

                if (temp.player == Piece.GREEN) {
                    temp.wins += result;
                } else {
                    temp.wins += (1 - result);
                }
                temp = temp.parent;// move up the tree
            }
        }

        private static double simulateRandomPlayout(Node node) {
            Piece[][] tempState = copyState(node.gameState);
            Piece currentPlayer = switchPlayer(node.player); // next to move

            // if node is terminal, return immediate reward
            if (isTerminal(tempState)) {
                Piece winner = findWinner(tempState);
                if (winner == AI_PIECE)
                    return WIN_REWARD;
                if (winner == Piece.EMPTY)
                    return DRAW_REWARD;
                return LOSS_REWARD;
            }

            // play random moves until terminal
            while (!isTerminal(tempState)) {
                List<Integer> moves = getLegalMoves(tempState);
                int move = moves.get(ran.nextInt(moves.size()));
                makeMoveInPlace(tempState, currentPlayer, move);
                currentPlayer = switchPlayer(currentPlayer);
            }
            // evaluate terminal state
            Piece winner = findWinner(tempState);
            if (winner == AI_PIECE)
                return WIN_REWARD;
            if (winner == Piece.EMPTY)
                return DRAW_REWARD;
            return LOSS_REWARD;
        }

        // expand node by adding all possible children
        private static void expandNode(Node node) {
            List<Integer> legalMoves = getLegalMoves(node.gameState);
            for (int col : legalMoves) {
                // if already expanded for this column, skip
                boolean exists = false;
                for (Node ch : node.children) {
                    if (ch.moveCol == col) {
                        exists = true;
                        break;
                    }
                }
                if (exists)
                    continue;

                Piece[][] newState = copyState(node.gameState);
                Piece currentPlayer = switchPlayer(node.player);
                makeMoveInPlace(newState, currentPlayer, col);
                Node child = new Node(newState, col, currentPlayer, node);
                node.children.add(child);
            }
        }

        private static Piece switchPlayer(Piece player) {
            if (player == Piece.BLUE)
                return Piece.GREEN;
            if (player == Piece.GREEN)
                return Piece.BLUE;
            return Piece.EMPTY; // for unmatched, but shouldn't happen
        }

        // make move in the given column for the player
        private static void makeMoveInPlace(Piece[][] newState, Piece player, int col) {
            int availableRow = findNextAvailableSpot(newState, col);
            if (isLegalMove(newState, col)) {
                newState[col][availableRow] = player;
            }

        }

        public static Piece findWinner(Piece[][] pieces) {
            Piece winningPiece;

            for (int col = 0; col < NUM_OF_COLS; col++) {
                for (int row = 0; row < NUM_OF_ROWS; row++) {

                    if (pieces[col][row] == Piece.EMPTY) {
                        continue;
                    }

                    // check vertical
                    if (row < NUM_OF_ROWS - 3) {
                        if (pieces[col][row] == pieces[col][row + 1] &&
                                pieces[col][row + 1] == pieces[col][row + 2] &&
                                pieces[col][row + 2] == pieces[col][row + 3]) {
                            if (pieces[col][row] == Piece.BLUE) {
                                winningPiece = Piece.BLUE;
                                System.out.println("player Win!");
                            } else {
                                winningPiece = Piece.GREEN;
                                System.out.println("Ai Win!");
                            }

                            return winningPiece;
                        }
                    }

                    // check horizontal
                    if (col < NUM_OF_COLS - 3) {
                        if (pieces[col][row] == pieces[col + 1][row] &&
                                pieces[col + 1][row] == pieces[col + 2][row] &&
                                pieces[col + 2][row] == pieces[col + 3][row]) {
                            if (pieces[col][row] == Piece.BLUE) {
                                winningPiece = Piece.BLUE;
                                System.out.println("player Win!");
                            } else {
                                winningPiece = Piece.GREEN;
                                System.out.println("Ai Win!");
                            }

                            return winningPiece;
                        }
                    }

                    // // check diagonal up right
                    // if (col < NUM_OF_COLS - 3 && row < NUM_OF_ROWS - 3) {
                    // if (pieces[col][row] == pieces[col + 1][row + 1] &&
                    // pieces[col + 1][row + 1] == pieces[col + 2][row + 2] &&
                    // pieces[col + 2][row + 2] == pieces[col + 3][row + 3]) {
                    // if (pieces[col][row] == Piece.BLUE) {
                    // winningPiece = Piece.BLUE;
                    // System.out.println("player Win!");
                    // } else {
                    // winningPiece = Piece.GREEN;
                    // System.out.println("Ai Win!");
                    // }

                    // return winningPiece;
                    // }
                    // }

                    // // check diagonal down right
                    // if (col >= 3 && row < NUM_OF_ROWS - 3) {
                    // if (pieces[col][row] == pieces[col - 1][row + 1] &&
                    // pieces[col - 1][row + 1] == pieces[col - 2][row + 2] &&
                    // pieces[col - 2][row + 2] == pieces[col - 3][row + 3]) {
                    // if (pieces[col][row] == Piece.BLUE) {
                    // winningPiece = Piece.BLUE;
                    // System.out.println("player Win!");
                    // } else {
                    // winningPiece = Piece.GREEN;
                    // System.out.println("Ai Win!");
                    // }

                    // return winningPiece;
                    // }
                    // }
                }
            }
            // draw?
            if (!existLegalMoves(pieces)) {
                return Piece.EMPTY;

            }
            return null; // not terminal
        }

        private static List<Integer> getLegalMoves(Piece[][] state) {
            ArrayList<Integer> legalMoves = new ArrayList<>();
            for (int col = 0; col < NUM_OF_COLS; col++) {
                if (isLegalMove(state, col)) {
                    legalMoves.add(col);
                }
            }
            return legalMoves;
        }

        public static boolean isTerminal(Piece[][] state) {
            return findWinner(state) != null || !existLegalMoves(state);
        }

        public static boolean existLegalMoves(Piece[][] state) {

            for (int i = 0; i < NUM_OF_COLS; i++) {
                if (isLegalMove(state, i)) {
                    return true;
                }
            }
            return false;

        }

        public static boolean isLegalMove(Piece[][] state, int col) {
            return findNextAvailableSpot(state, col) != -1;
        }

        public static int findNextAvailableSpot(Piece[][] state, int col) {

            for (int i = 0; i < NUM_OF_ROWS; i++) {
                if (state[col][i] == (Piece.EMPTY)) {
                    return i;
                }
            }

            return -1;
        }

        // get copy of game state
        public static Piece[][] copyState(Piece[][] gameState) {

            Piece[][] copy = new Piece[NUM_OF_COLS][NUM_OF_ROWS];
            for (int i = 0; i < gameState.length; i++) {
                for (int j = 0; j < gameState[i].length; j++) {
                    copy[i][j] = gameState[i][j];
                }
            }
            return copy;
        }

    }

    /*explain  
     * Node class to represent each state in the MCTS tree.
     * Each node contains:
     * - gameState: The current state of the game (2D array of Pieces).  
     * - moveCol: The column where the move was made to reach this state.
     * - player: The player who made the move to reach this state.
     * - parent: Reference to the parent node.
     * - children: List of child nodes.
     * - visits: Number of times this node has been visited.
     * - wins: Number of wins from this node.
     */
    private static class Node {
        Piece[][] gameState;
        int moveCol; // the column where the move was made to reach this state
        Piece player;
        Node parent;
        List<Node> children;
        int visits;
        double wins;

        public Node(Piece[][] gameState, int moveCol, Piece player, Node parent) {
            this.gameState = MctsAlgorithm.copyState(gameState);
            this.moveCol = moveCol;
            this.player = player;
            this.parent = parent;
            this.children = new ArrayList<>();
            this.visits = 0;
            this.wins = 0.0;
        }

        public boolean isLeaf() {
            return children.isEmpty();
        }
    }

}
