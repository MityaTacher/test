import java.io.IOException;
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 5000)){

            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            Client client = new Client();
            String[] matrix = client.inputMatrix();

            writer.println(matrix.length);
            for (String s : matrix) {
                writer.println(s);
            }
            String answer = reader.readLine();
            System.out.println(answer);


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String[] inputMatrix(){
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        String[] matrix = new String[n];

        for (int i = 0; i < n; i++) {
            String string = "";
            for (int j = 0; j < n; j++) {
                string += scanner.nextInt() + " ";
            }
            matrix[i] = string;
        }

        return matrix;
    }
}
