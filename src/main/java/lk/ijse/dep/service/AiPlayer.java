package lk.ijse.dep.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.lang.Math;

public class AiPlayer extends Player {
    public static final int NUM_OF_COLS = 6; // user said columns = 6
    public static final int NUM_OF_ROWS = 5; // user said rows = 5
    private static final double C = Math.sqrt(2); // EXPLORATION_CONSTANT
    private static final int ITERATIONS = 1000;

    public AiPlayer(Board newBoard) {
        super(newBoard);
    }

    @Override
    public void movePiece(int col) {
        Winner winner;

        Random random = new Random();

        col = random.nextInt(Board.NUM_OF_COLS);

        while (board.isLegalMove(col) == false) {
            col = random.nextInt(Board.NUM_OF_COLS);
        }

        // Node root = new Node(BoardImpl.pieces, -1, Piece.GREEN, null);
        // Node bestNode = MctsAlgorithm.MCTS(root, ITERATIONS);
        // col = bestNode.moveCol;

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

    private static class MctsAlgorithm {

        public static Node getBestNode(Node root) {
            if (root == null) {
                return null;
            }

            for (int i = 0; i < ITERATIONS; i++) {

                // Step 01: Selection
                Node currentNode = root;
                while(!currentNode.isLeaf() && !isTerminal(currentNode.gameState)){
                    Node bestChild = null;
                    double bestChildUCT = Double.NEGATIVE_INFINITY;
                    for(Node child : currentNode.children){
                        double uctValue = uctValue(child, currentNode.visits);
                        if(uctValue > bestChildUCT){
                            bestChildUCT = uctValue;
                            bestChild = child;
                        }
                    }
                    currentNode = bestChild;
                }

                // Step 02: Expansion
                if(currentNode.isLeaf() && !isTerminal(currentNode.gameState) ){
                    // expandNode(currentNode);
                }

            }

            return null;
        }

        // get uct value of each node
        public static double uctValue(Node node, int parentVisits) {
            if (node.visits == 0) {
                return Double.POSITIVE_INFINITY;
            }
            double exploitation = node.wins / node.visits;
            double exploration = C * Math.sqrt(Math.log(parentVisits) / node.visits);
            return exploitation + exploration;
        }

        public static Piece findWinner(Piece[][] pieces) {
            Piece winningPiece;

            for (int col = 0; col < NUM_OF_COLS; col++) {
                for (int row = 0; row < NUM_OF_ROWS; row++) {

                    if (pieces[col][row] == Piece.EMPTY) {
                        continue;
                    }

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
                }
            }
            // draw?
            if (!existLegalMoves(pieces)) {
                return Piece.EMPTY;

            }
            return null; // not terminal
        }

        private static List<Integer> getLegalMoves(Piece[][] state){
            ArrayList<Integer> legalMoves = new ArrayList<>();
            for(int col=0; col<NUM_OF_COLS; col++){
                if(isLegalMove(state, col)){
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

    private class Node {
        Piece[][] gameState;
        int moveCol;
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
            this.children = new ArrayList<Node>();
            this.visits = 0;
            this.wins = 0.0;
        }

        public boolean isLeaf() {
            return children.isEmpty();
        }
    }

}
