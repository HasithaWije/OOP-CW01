package lk.ijse.dep.service;

public class BoardImpl implements Board {

    private final Piece[][] pieces;
    private final BoardUI boardUI;

    public BoardImpl(BoardUI boardUI) {
        this.boardUI = boardUI;
        this.pieces = new Piece[NUM_OF_COLS][NUM_OF_ROWS];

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

    @Override
    public Piece[][] getPieces() {
        return pieces;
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
    public void updateMove(int col, int row, Piece move) {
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

                        return new Winner(winningPiece, col, row, col, row + 3);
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

                        return new Winner(winningPiece, col, row, col + 3, row);
                    }
                }
                
                // // check diagonal up right
                // if (col < NUM_OF_COLS - 3 && row < NUM_OF_ROWS - 3) {
                //     if (pieces[col][row] == pieces[col + 1][row + 1] &&
                //             pieces[col + 1][row + 1] == pieces[col + 2][row + 2] &&
                //             pieces[col + 2][row + 2] == pieces[col + 3][row + 3]) {
                //         if (pieces[col][row] == Piece.BLUE) {
                //             winningPiece = Piece.BLUE;
                //             System.out.println("player Win!");
                //         } else {
                //             winningPiece = Piece.GREEN;
                //             System.out.println("Ai Win!");
                //         }

                //         return new Winner(winningPiece, col, row, col + 3, row + 3);
                //     }
                // }

                // // check diagonal down right
                // if (col >= 3 && row < NUM_OF_ROWS - 3) {
                //     if (pieces[col][row] == pieces[col - 1][row + 1] &&
                //             pieces[col - 1][row + 1] == pieces[col - 2][row + 2] &&
                //             pieces[col - 2][row + 2] == pieces[col - 3][row + 3]) {
                //         if (pieces[col][row] == Piece.BLUE) {
                //             winningPiece = Piece.BLUE;
                //             System.out.println("player Win!");
                //         } else {
                //             winningPiece = Piece.GREEN;
                //             System.out.println("Ai Win!");
                //         }

                //         return new Winner(winningPiece, col, row, col - 3, row + 3);
                //     }
                // }
            }
        }
        return new Winner(Piece.EMPTY);
    }

}