package lk.ijse.dep.service;

import java.util.Random;
import java.lang.Math;

public class AiPlayer extends Player {

    public AiPlayer(Board newBoard) {
        super(newBoard);
    }

    @Override
    public void movePiece(int col) {
        Random random = new Random();
        Winner winner;

        col = random.nextInt(Board.NUM_OF_COLS);

        while (board.isLegalMove(col) == false) {
            col = random.nextInt(Board.NUM_OF_COLS);
        }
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

}
