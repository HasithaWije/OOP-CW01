package lk.ijse.dep.service;

public class HumanPlayer extends Player {
    Winner winner;

    public HumanPlayer(Board newBoard) {
        super(newBoard);
    }

    @Override
    public void movePiece(int col) {
        if (board.isLegalMove(col)) {
            board.updateMove(col, Piece.BLUE);
            board.getBoardUI().update(col, true);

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
}
