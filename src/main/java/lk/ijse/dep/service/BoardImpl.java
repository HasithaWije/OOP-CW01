package lk.ijse.dep.service;

import lk.ijse.dep.controller.BoardController;

public class BoardImpl implements Board {

    static Piece[][] pieces = new Piece[NUM_OF_COLS][NUM_OF_ROWS];
    private BoardUI boardUI;

     public BoardImpl() {
        for (int i = 0; i < NUM_OF_COLS; i++) {
            for (int j = 0; j < NUM_OF_ROWS; j++) {
                this.pieces[i][j] = Piece.EMPTY;
            }
        }
    }   
    public BoardImpl(BoardUI boardUI) {
        this.boardUI = boardUI;
        for (int i = 0; i < NUM_OF_COLS; i++) {
            for (int j = 0; j < NUM_OF_ROWS; j++) {
                this.pieces[i][j] = Piece.EMPTY;
            }
        }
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

        for (int i = 0; i < NUM_OF_ROWS; i++) {
            if (this.pieces[col][i] == (Piece.EMPTY)) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public boolean isLegalMove(int col) {
        if (findNextAvailableSpot(col) == -1) {
            return false;
        }
        return true;
    }

    @Override
    public boolean existLegalMoves() {
        for (int i = 0; i < NUM_OF_COLS; i++) {
            if (!(findNextAvailableSpot(i) == -1)) {
                return true;
            }
        }
        return false;

    }

    @Override
    public void updateMove(int col, Piece move) {
        int row = findNextAvailableSpot(col);

        try {
            pieces[col][row] = move;

        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    @Override
    public void updateMove(int col, int row, Piece move){
        pieces[col][row] = move;
    }


    @Override
    public Winner findWinner() {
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

                        return new Winner(winningPiece, col, row, col, row+3);
                    }
                }

                if(col < NUM_OF_COLS - 3 ){
                    if(pieces[col][row] == pieces[col+1][row]&&
                    pieces[col+1][row] == pieces[col+2][row]&&
                    pieces[col+2][row] == pieces[col+3][row]){
                        if (pieces[col][row] == Piece.BLUE) {
                            winningPiece = Piece.BLUE;
                            System.out.println("player Win!");
                        } else {
                            winningPiece = Piece.GREEN;
                            System.out.println("Ai Win!");
                        }

                        return new Winner(winningPiece, col, row, col+3, row);
                    }
                }
            }
        }
        return new Winner(Piece.EMPTY);
    }
    
}