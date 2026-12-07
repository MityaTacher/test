import java.io.*;
import java.io.IOException;
import java.net.*;

public class Server {
    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(5000);
             Socket socket = serverSocket.accept()) {

            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);

            Server server = new Server();

            int[][] matrix = server.readMatrix(socket);
            String answer = server.processMatrix(matrix);

            writer.println(answer);

        } catch (IOException e) {
            System.out.println("exc: " + e.getMessage());
        }
    }


    public String processMatrix(int[][] matrix){
        int min_row = 0;
        int min = Integer.MAX_VALUE;

        int max_col = 0;
        int max = Integer.MIN_VALUE;

        int n = matrix.length;

        for (int i = 0; i < n; i++){
            for (int j = 0; j < n; j++){
                int el = matrix[i][j];
                if (el < min) {
                    min = el;
                    min_row = i;
                }
                if (el > max) {
                    max = el;
                    max_col = j;
                }
            }
        }
        return "min_row: " + min_row + "; max_col: " + max_col;
    }

    public int[][] readMatrix(Socket socket) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        int n = Integer.parseInt(reader.readLine());

        int[][] matrix = new int[n][n];

        for (int i = 0; i < n; i++){
            String[] string = reader.readLine().split(" ");
            for (int j = 0; j < n; j++) {
                matrix[i][j] = Integer.parseInt(string[j]);
            }
        }
        return matrix;

    }
}
