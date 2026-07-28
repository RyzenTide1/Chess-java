/*
 1) Keep track of king
 2) Check for checks, look at every move the king could be possible checked from
 3) Find all king moves and blocks to get out of check
 4) If there are 0  

*/
import java.util.ArrayList;
public class King extends Piece {
    private ArrayList <Piece> checkingPiece = new ArrayList<>();
    private String[][] board;
    private final int boardSize = 8;
    protected int[][] checkLocation = new int[boardSize][boardSize];
    private final int safe = 0, check = 1, checkMate = 2;
    private Piece[][] gameBoardClone;

    private final int[][] movesAroundSquare = {
        {1, 0},
        {1, 1},
        {1, -1},
        {-1, 0},
        {-1, 1},
        {-1,-1},
        {0, -1},
        {0, 1}};
    

    public King(int row, int col, int color, PieceType type) {
        super(row, col, color, type);
        this.board = new String[boardSize][boardSize];
        this.checkLocation = new int[boardSize][boardSize];
        updateKingLocation();
    }  

    protected int[][] legalMoves() {
        this.board = ChessBoard.getChessBoard();
        updateKingLocation();
        checkMoves();
        return getLegalMoves();
    } 

    @Override
    public void updateKingLocation() {
        if (color == black) {
            blackKingRow = row;
            blackKingCol = col;
        }
        else if (color == white) {
            whiteKingRow = row;
            whiteKingCol = col;
        }
    }

    protected void checkMoves() { // everything in here used to be temp row and col but I switched it back to normal row and col
        // for moves above the king
        if (checkBounds(row + 1, col - 1)) {pieceLegalMoves(row + 1,  col - 1, board);}
        if (checkBounds(row + 1, col)) {pieceLegalMoves(row + 1,  col, board);}
        if (checkBounds(row + 1, col + 1)) {pieceLegalMoves(row + 1,  col + 1, board);}

        // for moves next to the king
        if (checkBounds(row, col - 1)) {pieceLegalMoves(row,  col - 1, board);}
        if (checkBounds(row, col + 1)) {pieceLegalMoves(row,  col + 1, board);}

        // for moves under the king
        if (checkBounds(row - 1, col - 1)) {pieceLegalMoves(row - 1,  col - 1, board);}
        if (checkBounds(row - 1, col)) {pieceLegalMoves(row - 1,  col, board);}
        if (checkBounds(row - 1, col + 1)) {pieceLegalMoves(row - 1,  col + 1, board);}
        allowedMoves[row][col] = invalid;
        oneLegalMove = false;
    }

    
    

    @Override
    public int isMoveInCheck(int fromRow, int fromCol, int toRow, int toCol) {
        int tempRow, tempCol;
        int[][] kingCheckLocation = new int[boardSize][boardSize];
        gameBoardClone = ChessBoard.getChessBoardObject();
        Piece pieceBeingMoved = gameBoardClone[fromRow][fromCol];
        checkingPiece.clear();

        if (pieceBeingMoved instanceof King) {
            tempRow = toRow;
            tempCol = toCol;
        }
        else {
            tempRow = row;
            tempCol = col;
        }
        gameBoardClone[fromRow][fromCol] = null;
        gameBoardClone[toRow][toCol] = pieceBeingMoved;
        isPieceCheck(tempRow, tempCol, color, true, false);
        kingCheckLocation = copyCheckLocation();
        
        //if the king is in checkmate 
        if (kingCheckLocation[row][col] == check && isCheckMate()) {
            return checkMate;
        }
        //if the king is trying to move into check
        if (ChessBoard.chessPiecesLocation[fromRow][fromCol] instanceof King && kingCheckLocation[toRow][toCol] == check) {
            return check;
        }
        //if another piece moves but leaves the king in check
        if (kingCheckLocation[tempRow][tempCol] == check) {
            return check;
        }

        return safe;
    }

    
    private void isPieceCheck(int tempRow, int tempCol, int colorOfPiece, boolean addPieceToChecks, boolean ignorePawnChecks) {
        resetCheckSquares();

        strightChecks(tempRow, tempCol, colorOfPiece, addPieceToChecks);
        diagonalChecks(tempRow, tempCol, colorOfPiece, addPieceToChecks);
        knightChecks(tempRow, tempCol, colorOfPiece, addPieceToChecks);
        pawnChecks(tempRow, tempCol, colorOfPiece, addPieceToChecks, ignorePawnChecks);
        
        //printCheckLocation();
    }

    private void strightChecks(int tempRow, int tempCol, int colorOfPiece, boolean addPieceToChecks) {// checks from rooks and queens
        //vertical
        for (int r = tempRow; r < boardSize; r++) {
            if (!isStrightCheck(r,  tempCol, colorOfPiece, addPieceToChecks)) {continue;}

            for (int addCheck = r - 1; addCheck >= 0; addCheck--) {
                if (addCheck(addCheck,  tempCol)) {break;}
            }
        }
        for (int r = tempRow; r >= 0; r--) {
            if (!isStrightCheck(r, tempCol, colorOfPiece, addPieceToChecks)) {continue;}

            for (int addCheck = r + 1; addCheck < boardSize; addCheck++) {
                if (addCheck(addCheck, tempCol)) {break;}
            }
        }
        //horizontal
        for (int c = tempCol; c < boardSize; c++) {
            if (!isStrightCheck(tempRow, c, colorOfPiece, addPieceToChecks)) {continue;}

            for (int addCheck = c - 1; addCheck >= 0; addCheck--) {
                if (addCheck(tempRow, addCheck)) {break;}
            }
        }
        for (int c = tempCol; c >= 0; c--) {
            if (!isStrightCheck(tempRow, c, colorOfPiece, addPieceToChecks)) {continue;} 

            for (int addCheck = c + 1; addCheck < boardSize; addCheck++) {
                if (addCheck(tempRow, addCheck)) {break;}
            }
        }
    }

    private boolean addCheck(int r, int c) {
        //breaks the loop
        if (gameBoardClone[r][c] != null) {
            checkLocation[r][c] = check;
            return true;
        }
        //doesn't break the loop
        else {
            checkLocation[r][c] = check;
            return false;
        }
    }

    private Boolean isStrightCheck(int r, int c, int colorOfPiece, boolean addPieceToChecks) {
        if ((gameBoardClone[r][c] instanceof Rook || gameBoardClone[r][c] instanceof Queen) 
            && gameBoardClone[r][c].color != colorOfPiece) {
                if (addPieceToChecks) {
                    checkingPiece.add(gameBoardClone[r][c]);
                }
                return true;
        }
        return false;
    }

    private Boolean isDiagonalCheck(int r, int c, int colorOfPiece, boolean addPieceToChecks) {
        if ((gameBoardClone[r][c] instanceof Bishop || gameBoardClone[r][c] instanceof Queen) 
            && gameBoardClone[r][c].color != colorOfPiece) {
                if (addPieceToChecks) {
                    checkingPiece.add(gameBoardClone[r][c]);
                }
                return true;
        }
        return false;
    }

    private void diagonalChecks(int tempRow, int tempCol, int colorOfPiece, boolean addPieceToChecks) {
         //Positive diagonals
        for (int r =tempRow, c = tempCol; r < boardSize && c < boardSize; r++,c++) {
            if (!isDiagonalCheck(r, c, colorOfPiece, addPieceToChecks)) {continue;}

            for (int checkRow = r -1, checkCol = c -1; checkRow >= 0 && checkCol >= 0; checkRow--,checkCol--) {
                if (addCheck(checkRow, checkCol)) {break;}
            }
        }
        for (int r =tempRow, c = tempCol; r >= 0 && c >= 0; r--,c--) {
            if (!isDiagonalCheck(r, c, colorOfPiece, addPieceToChecks)) {continue;}

            for (int checkRow = r +1, checkCol = c +1; checkRow < boardSize && checkCol < boardSize; checkRow++,checkCol++) {
                if (addCheck(checkRow,checkCol)) {break;}
            }
        }
        //negative diagonals
        for (int r =tempRow, c = tempCol; r < boardSize && c >= 0; r++,c--) {
            if (!isDiagonalCheck(r, c, colorOfPiece, addPieceToChecks)) {continue;}

            for (int checkRow = r -1, checkCol = c +1; checkRow >= 0 && checkCol < boardSize; checkRow--,checkCol++) {
                if (addCheck(checkRow, checkCol)) {break;}
            }
        }
        for (int r =tempRow, c = tempCol; r >= 0 && c < boardSize; r--,c++) {
            if (!isDiagonalCheck(r, c, colorOfPiece, addPieceToChecks)) {continue;}

            for (int checkRow = r +1, checkCol = c -1; checkRow < boardSize && checkCol >= 0; checkRow++,checkCol--) {
                if (addCheck(checkRow,checkCol)) {break;}
            }
        }
    }

    private void pawnChecks(int tempRow, int tempCol, int colorOfPiece, boolean addPieceToChecks, boolean ignorePawnChecks) {
        if (ignorePawnChecks) {
            return;
        }
        if (color == white) {
            if (checkBounds(tempRow + 1, tempCol - 1)) {
                if (gameBoardClone[tempRow + 1][tempCol - 1] instanceof Pawn 
                && gameBoardClone[tempRow + 1][tempCol - 1].color != colorOfPiece) {
                    if (addPieceToChecks) {
                        checkingPiece.add(gameBoardClone[tempRow + 1][tempCol - 1]);
                    }
                    checkLocation[tempRow][tempCol] = check;
                }
            }
            if (checkBounds(tempRow + 1, tempCol + 1)) {
                if (gameBoardClone[tempRow + 1][tempCol + 1] instanceof Pawn
                && gameBoardClone[tempRow + 1][tempCol + 1].color != colorOfPiece) {
                    if (addPieceToChecks) {
                        checkingPiece.add(gameBoardClone[tempRow + 1][tempCol + 1]);
                    }
                    checkLocation[tempRow][tempCol] = check;
                }
            }
        }
        else if (color == black) {
            if (checkBounds(tempRow - 1, tempCol - 1)) {
                if (gameBoardClone[tempRow - 1][tempCol - 1] instanceof Pawn
                && gameBoardClone[tempRow - 1][tempCol - 1].color != colorOfPiece) {
                    if (addPieceToChecks) {
                        checkingPiece.add(gameBoardClone[tempRow - 1][tempCol - 1]);
                    }
                    checkLocation[tempRow][tempCol] = check;
                }
            }
            if (checkBounds(tempRow - 1, tempCol + 1)) {
                if (gameBoardClone[tempRow - 1][tempCol + 1] instanceof Pawn
                && gameBoardClone[tempRow - 1][tempCol + 1].color != colorOfPiece) {
                    if (addPieceToChecks) {
                        checkingPiece.add(gameBoardClone[tempRow - 1][tempCol + 1]);
                    }
                    checkLocation[tempRow][tempCol] = check;
                }
            }
        }
    }

    private void knightChecks(int tempRow, int tempCol, int colorOfPiece, boolean addPieceToChecks) {
        final int[][] knightJumps = {
            {-2,1},
            {-2,-1},
            {2,1},
            {2,-1},
            {1,2},
            {1,-2},
            {-1,2},
            {-1,-2}
        };

        for (int[] jump : knightJumps) {
            int r = jump[0] + tempRow, c = jump[1] + tempCol;

            if (r >= 0 && r < boardSize && c >= 0 && c < boardSize && gameBoardClone[r][c] instanceof Knight && gameBoardClone[r][c].color != colorOfPiece) {
                if (addPieceToChecks) {
                    checkingPiece.add(gameBoardClone[tempRow][tempCol]);
                }
                checkLocation[tempRow][tempCol] = check;
            }
        }
    }
    
    public void printCheckLocation() {
        for (int r = boardSize - 1; r >= 0; r--) {
            System.out.println();
            for (int c = 0; c < boardSize; c++) {
                System.out.print(checkLocation[r][c] + " ");
            }
        }
    }

    private void resetCheckSquares() {
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                checkLocation[r][c] = 0;
            }
        }
    }
    private int[][] copyCheckLocation() {
        int[][] copy = new int[boardSize][boardSize];
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                copy[r][c] = checkLocation[r][c];
            }
        }
        return copy;
    }
    
    private boolean isCheckMate() {
        Piece pieceCheckingKing;

        // if there is no piece checking the king
        if (checkingPiece.size() == 0) {
            return false;
        }
        pieceCheckingKing = checkingPiece.get(0);
        
        
        // if the king can just walk out of check
        
        for (int[] move : movesAroundSquare) {
            int r = row + move[0], c = col + move[1]; 
            if (checkBounds(r, c) && (ChessBoard.chessPiecesLocation[r][c] == null || ChessBoard.chessPiecesLocation[r][c].color != color)) {
                gameBoardClone[r][c] = this;
                isPieceCheck(r, c, color, false,false);
                if (checkLocation[r][c] == check) {
                }
                if (checkLocation[r][c] != check) {
                    return false;
                }
                gameBoardClone[r][c] = null;
            }
        }
        
        
        // if we can capture the Piece
        if (checkingPiece.size() == 1) {
            int checkingPieceRow = pieceCheckingKing.row, checkingPieceCol = pieceCheckingKing.col, checkingPieceColor = pieceCheckingKing.color;
            isPieceCheck(checkingPieceRow, checkingPieceCol, checkingPieceColor, false, false);
            if (checkLocation[checkingPieceRow][checkingPieceCol] == check) {
                return false;
            }
        }

        //if we can block the check 
        if (blockCheckMate(pieceCheckingKing)) {
            return false;
        }

        return true;
    }

    private boolean blockCheckMate(Piece pieceCheckingKing) {
        gameBoardClone = ChessBoard.getChessBoardObject();
        final int pieceRow = pieceCheckingKing.row;
        final int pieceCol = pieceCheckingKing.col;
        int nextRow = 0, nextCol = 0;
        int currentRow = row, currentCol = col;
        if (!(pieceCheckingKing instanceof Knight) && checkingPiece.size() == 1) {
            if (pieceRow < row) {
                nextRow = -1;
            }
            else if (pieceRow > row) {
                nextRow = 1;
            }
            if (pieceCol < col) {
                nextCol = -1;
            }
            if (pieceCol > col) {
                nextCol = 1;
            }
            while (true) {
                if (currentRow != pieceRow) {
                    currentRow += nextRow;
                }
                if (currentCol != pieceCol) {
                    currentCol += nextCol;
                }
                if (pieceRow == currentRow && pieceCol == currentCol) {
                    break;
                }
                if (startSearchingForBlock(currentRow, currentCol, pieceCheckingKing)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean startSearchingForBlock(int blockRow, int blockCol, Piece pieceCheckingKing) {
        gameBoardClone[blockRow][blockCol] = pieceCheckingKing;
        isPieceCheck(blockRow, blockCol, pieceCheckingKing.color, false, true);
        if (checkLocation[blockRow][blockCol] == check) {
            return true;
        }
        if (blockWithPawn(blockRow, blockCol, pieceCheckingKing.color)) {
            return true;
        }
        return false;
    }

    private boolean blockWithPawn(int blockRow, int blockCol, int color) {
        int oneStep = 0, twoStep = 0;
        switch (color) {
            case black -> {
                oneStep = -1;
                twoStep = -2;
            }     
            case white -> {
                oneStep = 1;
                twoStep = 2;
            }
        }
        if (checkBounds(blockRow + oneStep, blockCol) && gameBoardClone[blockRow + oneStep][blockCol] instanceof Pawn) {
            return true;
        }
        if (checkBounds(blockRow + twoStep, blockCol) && gameBoardClone[blockRow + oneStep][blockCol] instanceof Pawn && !gameBoardClone[blockRow + oneStep][blockCol].hasMoved) {
            return true;
        }
        return false;
    }

    public boolean noCastlingInCheck(int direction, Piece king) {
        final int left = 0, right = 1;
        final int leftCastle = 0, rightCastle = col + 2;
        gameBoardClone = ChessBoard.getChessBoardObject();

        if (direction == left) {
            for (int c = col -1; c > leftCastle; c-- ) {
                gameBoardClone[row][c] = king;
                isPieceCheck(row, c, king.color, false, false); 
                if (checkLocation[row][c] == check) {
                    return false;
                }
                gameBoardClone[row][c] = null;
            }
        }
        else if (direction == right) {
            for (int c = col +1; c < rightCastle; c++ ) {
                gameBoardClone[row][c] = king;
                isPieceCheck(row, c, king.color, false, false);  
                if (checkLocation[row][c] == check) {
                    return false;
                }  
                gameBoardClone[row][c] = null;
            }
        }
        return true;
    }

    @Override
    public boolean isStalemate() {
        // at least one king move
        gameBoardClone = ChessBoard.getChessBoardObject();

        //Only 2 kings left
        boolean notEnoughMaterial = false;
        for (int r = 0; r < boardSize; r++) {
            for (int c = 0; c < boardSize; c++) {
                if (!(ChessBoard.chessPiecesLocation[r][c] instanceof King) && ChessBoard.chessPiecesLocation[r][c] != null) {
                    notEnoughMaterial = true;
                }
            }
        }
        if (!notEnoughMaterial) {
            return true;
        }
        //if the king has a legal move
        for (int move[] : movesAroundSquare) {
            int r = row + move[0], c = col + move[1];//0 = row 1 = col
            if (!checkBounds(r, c)) {
                continue;
            }
            if (isMoveInCheck(row, col, r, c) == safe) {
                return false;
            }
        }
        return true;
    }
}