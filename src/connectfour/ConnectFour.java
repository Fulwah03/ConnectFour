package connectfour;
import java.util.Scanner;
import java.util.InputMismatchException;
public class ConnectFour {
public static void main(String[] args) {
   Scanner in = new Scanner(System.in);
   System.out.println("Welcome to the Connect Four game!");
   System.out.println();
   System.out.println("1- Human vs AI");
   System.out.println("2- AI vs AI");

   while(true){
    System.out.print("Choose a game mode 1 or 2: ");
    try{
        int choice = in.nextInt();

        if(choice == 1){
            humanVsAI(in);
            break;
        }else if(choice == 2){
            aiVSai(in);
            break;
        }
    }catch(InputMismatchException e){
        in.next(); 
    }
    System.out.println("Invalid choice! Please enter 1 or 2. ");
   }
   in.close();
}
    
    public static void humanVsAI(Scanner in) {
     System.out.println("Welcome to Human vs AI mode! "); 
        int [][] board = GameEngine.initializeBoard();
        AlphaBetaAgent aiPlayer = new AlphaBetaAgent(2, GameEngine.RED);
        int player = GameEngine.YELLOW;

            System.out.println("You are Yellow (Y), the AI player is Red (R).");
            displayBoard(board);

            while(true){
                int column;
                if(player == GameEngine.YELLOW){
                    System.out.print("Choose a column from 1 to 7: ");
               try {
                column = in.nextInt() - 1;
               }catch (InputMismatchException e){
                in.next();
                System.out.println("Error! Please enter an integer. ");
                continue;
               }
                }else {
                    column = aiPlayer.getBestMove(board);
                }
                boolean movePlay = GameEngine.dropPiece(board,column,player);
                if(movePlay == false){
                    if(player == GameEngine.RED){
                        System.out.println("The AI returned an invalid move. ");
                        break;
                    }
                    System.out.println("The column is full or outside the range of 1 to 7. Try again!");
                    continue;
                }
                System.out.println("-------------------------");
                displayBoard(board);
                if(GameEngine.checkWin(board, player)){
                    if(player == GameEngine.YELLOW) {
                        System.out.println("You win!");
                    } else{
                        System.out.println("You lose :(");
                        System.out.println("AI wins!");
                    }
                    break;
                }
                if(GameEngine.isDraw(board)){
                    System.out.println("Draw!");
                    break;
                }
                if(player == GameEngine.YELLOW){
                    player = GameEngine.RED;
                } else{
                    player = GameEngine.YELLOW;
                }  
            } 
         }

        public static void displayBoard(int[][] board){
        for(int row = 0; row < GameEngine.ROWS; row++){
            for(int col = 0; col < GameEngine.COLS; col++){
                if(board[row][col] == GameEngine.YELLOW){
                    System.out.print("Y ");
                }else if(board[row][col] == GameEngine.RED){
                    System.out.print("R ");
                }else{
                    System.out.print("0 ");
                }
            }
            System.out.println();
        }
    }

        public static void aiVSai(Scanner in) {
            System.out.println("Welcome to AI vs AI mode! ");
            System.out.println();
            System.out.println("1- Alpha-Beta");
            System.out.println("2- MCTS");
            int[] choices = new int[2];
            int[] settings = new int[2];
            String[] names = {"Yellow", "Red"};

            for(int i = 0; i < 2; i++){
                while(true){
                    try{
                        System.out.print("Choose an algorithm for " + names[i] + " 1 or 2: ");
                        choices[i] = in.nextInt();

                        if(choices[i] == 1 || choices[i] == 2){
                            break;
                        }
                    }catch(InputMismatchException e){
                        in.next();
                    }
                    System.out.println("Invalid choice! Enter 1 or 2. ");
                }
                while(true){
                    try{
                        if(choices[i] == 1){
                            System.out.print("Enter depth: ");
                        }else{
                            System.out.print("Enter number of simulations: ");
                        }
                        settings[i] = in.nextInt();

                        if(settings[i] > 0){
                            break;
                        }
                    }catch(InputMismatchException e){
                        in.next();
                    }
                    System.out.println("Please enter an integer greater than 0. ");
                }
            }
            AlphaBetaAgent[] alphaBeta = new AlphaBetaAgent[2];
            MCTSAgent[] mcts = new MCTSAgent[2];

             for(int i = 0; i < 2; i++){

                if(choices[i] == 1){
                    alphaBeta[i] = new AlphaBetaAgent(settings[i], i + 1);
                }else{
                    mcts[i] = new MCTSAgent(i + 1);
                }
             }
             int board [][] = GameEngine.initializeBoard();
             int player = GameEngine.YELLOW;
             displayBoard(board);
             int moves = 0;
             long startTime = System.nanoTime();
             while(true){
                int col;
                int index = player - 1;

                if(choices[index] == 1){
                    col = alphaBeta[index].getBestMove(board);
                }else{
                    col = mcts[index].getBestMove(board, settings[index]);
                }
                boolean movePlay = GameEngine.dropPiece(board, col, player);
                if(movePlay == false){
                    System.out.println("Invalid AI move! ");
                    break;
                }
                moves++;
   
             System.out.println("-------------------------");
             System.out.println(names[index] + " chose column " + (col + 1));
             displayBoard(board);

             if(GameEngine.checkWin(board, player)){
                System.out.println(names[index] + " wins! ");
                break;
             }

             if(GameEngine.isDraw(board)){
                System.out.println("Draw!");
                break;
             }

             if(player == GameEngine.YELLOW){
                player = GameEngine.RED;
             }else{
                player = GameEngine.YELLOW;
             }
        }
        long endTime = System.nanoTime();
        double totalTime = (endTime - startTime) / 1000000000.0;
        System.out.println("Execution time: " + totalTime + " seconds ");
        System.out.println("Number of moves: " + moves);
       
    }
}

    
