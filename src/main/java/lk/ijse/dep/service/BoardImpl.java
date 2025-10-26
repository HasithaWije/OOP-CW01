package lk.ijse.dep.service;

public class BoardImpl implements Board {

    Piece[][] pieces = new Piece[NUM_OF_COLS][NUM_OF_ROWS];
    private BoardUI boardUI;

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
            if (this.pieces[col][i].equals(Piece.EMPTY)) {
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
    public boolean existsLegalMoves() {
        for (int i = 0; i < NUM_OF_COLS; i++) {
            if (!(findNextAvailableSpot(i) == -1)) {
                return true;
            }
        }
        return false;

    }

    @Override
    public void updateMove(int col, Piece move) {
        int raw = findNextAvailableSpot(col);
        pieces[col][raw] = move;
    }

    @Override
    public Winner findWinner() {
        Piece winningPiece = Piece.EMPTY;
        int col1 = -1;
        int row1 = -1;
        int col2 = -1;
        int row2 = -1;
        int count = 1;

        // check horizontally
        for (int i = 0; i < NUM_OF_COLS; i++) {
            for (int j = 0; j < NUM_OF_ROWS; j++) {

                if (!(count == 1 && j > NUM_OF_ROWS - 3) && count < 4) {
                    if (pieces[i][j] == pieces[i][j + 1]) {
                        if (count == 1) {
                            col1 = i;
                            row1 = j;
                        }
                        count++;
                        continue;
                    } else {
                        count = 1;
                    }
                }

                if (count == 4) {
                    col2 = i;
                    row2 = j;
                }
            }

        }

        // check vertically
        for (int i = 0; i < NUM_OF_ROWS; i++) {
            for (int j = 0; j < NUM_OF_COLS; j++) {

                if (!(count == 1 && j > NUM_OF_COLS - 3) && count < 4) {
                    if (pieces[j][i] == pieces[j + 1][i]) {
                        if (count == 1) {
                            col1 = j;
                            row1 = i;
                        }
                        count++;
                        continue;
                    } else {
                        count = 1;
                    }
                }
                if (count == 4) {
                    col2 = j;
                    row2 = i;
                }
            }
        }

        // player win!
        if (col1 != -1 && (pieces[col1][row1] == (Piece.BLUE))) {
            winningPiece = Piece.BLUE;
            return new Winner(winningPiece, col1, row1, col2, row2);

        // Ai win!
        } else if (col1 != -1 && (pieces[col1][row1] == (Piece.GREEN))) {
            winningPiece = Piece.GREEN;
            return new Winner(winningPiece, col1, row1, col2, row2);

        } else {
            winningPiece = Piece.EMPTY;
        }

        // draw
        return new Winner(winningPiece);
    }

}
