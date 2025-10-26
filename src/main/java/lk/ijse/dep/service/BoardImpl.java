package lk.ijse.dep.service;

public class BoardImpl implements Board {

    Piece[][] pieces = new Piece[6][5];
    private BoardUI boardUI;

    public BoardImpl(BoardUI boardUI) {
        this.boardUI = boardUI;
    }

    @Override
    public BoardUI getBoardUI() {
        return boardUI;
    }

    public void setBoardUI(BoardUI boardUI) {
        this.boardUI = boardUI;
    }

    @Override
    public int findNextAvailableSpot(int col) {
        return 0;

    }

    @Override
    public boolean isLegalMove(int col) {
        return false;

    }

    @Override
    public boolean existsLegalMoves() {
        return false;

    }

    @Override
    public void updateMove(int col, Piece Move) {

    }

    @Override
    public Winner findWinner() {
        return null;
    }

}
