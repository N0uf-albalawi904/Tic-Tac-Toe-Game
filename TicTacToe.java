import java.util.*;

public class TicTacToe {
    static class State {
        char[][] board;
        char player; // من يلعب الآن ('X' اللاعب، 'O' الكمبيوتر)
        String moves; // سلسلة الحركات للوصول لهذه الحالة
        State(char[][] board, char player, String moves) {
            this.board = board;
            this.player = player;
            this.moves = moves;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        char[][] board = {
            {' ', ' ', ' '},
            {' ', ' ', ' '},
            {' ', ' ', ' '}
        };

        char currentPlayer = 'X'; // اللاعب يبدأ
        boolean gameEnded = false;

        while(!gameEnded){
            printBoard(board);
            if(currentPlayer == 'X'){
                System.out.print("Enter row (1-3): ");
                int row = scanner.nextInt() - 1;
                System.out.print("Enter column (1-3): ");
                int col = scanner.nextInt() - 1;
                if(row < 0 || row >= 3 || col < 0 || col >= 3 || board[row][col] != ' '){
                    System.out.println("Invalid move! Try again.");
                    continue;
                }
                board[row][col] = 'X';
            } else {
                System.out.println("Computer is thinking...");
                int[] move = getBestMove(board, 'O', 'X'); // استخدام البحث العام
                board[move[0]][move[1]] = 'O';
                System.out.println("Computer played at: " + (move[0]+1) + ", " + (move[1]+1));
            }

            if(hasWon(board, currentPlayer)){
                printBoard(board);
                System.out.println(currentPlayer + " wins!");
                gameEnded = true;
            } else if(isDraw(board)){
                printBoard(board);
                System.out.println("It's a draw!");
                gameEnded = true;
            } else {
                currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
            }
        }
        scanner.close();
    }

    static void printBoard(char[][] board){
        System.out.println("  1 2 3");
        for(int i=0;i<3;i++){
            System.out.print((i+1)+" ");
            for(int j=0;j<3;j++){
                System.out.print(board[i][j]);
                if(j<2) System.out.print("|");
            }
            System.out.println();
            if(i<2) System.out.println("  -----");
        }
    }

    static boolean hasWon(char[][] board, char player){
        for(int i=0;i<3;i++){
            if(board[i][0]==player && board[i][1]==player && board[i][2]==player) return true;
            if(board[0][i]==player && board[1][i]==player && board[2][i]==player) return true;
        }
        if(board[0][0]==player && board[1][1]==player && board[2][2]==player) return true;
        if(board[0][2]==player && board[1][1]==player && board[2][0]==player) return true;
        return false;
    }

    static boolean isDraw(char[][] board){
        for(int i=0;i<3;i++)
            for(int j=0;j<3;j++)
                if(board[i][j]==' ') return false;
        return true;
    }

    // استخدام General Search لاختيار أفضل حركة للكمبيوتر
    static int[] getBestMove(char[][] board, char computer, char player){
        class Node {
            char[][] state;
            int[] move; // الحركة التي أدت للوصول لهذه الحالة
            char turn;
            Node(char[][] state, int[] move, char turn){
                this.state = state;
                this.move = move;
                this.turn = turn;
            }
        }

        Queue<Node> open = new LinkedList<>();
        Set<String> closed = new HashSet<>();
        int[] bestMove = null;

        // توليد الخلفاء من جميع الخانات الفارغة
        for(int i=0;i<3;i++){
            for(int j=0;j<3;j++){
                if(board[i][j]==' '){
                    char[][] newBoard = copyBoard(board);
                    newBoard[i][j] = computer;
                    open.add(new Node(newBoard, new int[]{i,j}, player));
                }
            }
        }

        while(!open.isEmpty()){
            Node current = open.poll();
            String key = boardToString(current.state);
            if(closed.contains(key)) continue;
            closed.add(key);

            if(hasWon(current.state, computer)){
                bestMove = current.move;
                break;
            } else if(hasWon(current.state, player)){
                // تجاهل هذه الحركة (ستخسر اللاعب)
                continue;
            } else {
                // توليد الخلفاء للحركة التالية
                char nextTurn = (current.turn == computer) ? player : computer;
                for(int i=0;i<3;i++){
                    for(int j=0;j<3;j++){
                        if(current.state[i][j]==' '){
                            char[][] newBoard = copyBoard(current.state);
                            newBoard[i][j] = current.turn;
                            open.add(new Node(newBoard, current.move, nextTurn));
                        }
                    }
                }
            }
        }

        if(bestMove == null){
            // إذا لم نجد حركة فائزة، اختر أول خانة فارغة
            outer: for(int i=0;i<3;i++){
                for(int j=0;j<3;j++){
                    if(board[i][j]==' '){
                        bestMove = new int[]{i,j};
                        break outer;
                    }
                }
            }
        }

        return bestMove;
    }

    static char[][] copyBoard(char[][] board){
        char[][] newBoard = new char[3][3];
        for(int i=0;i<3;i++) newBoard[i] = board[i].clone();
        return newBoard;
    }

    static String boardToString(char[][] board){
        StringBuilder sb = new StringBuilder();
        for(int i=0;i<3;i++)
            for(int j=0;j<3;j++)
                sb.append(board[i][j]);
        return sb.toString();
    }
}
