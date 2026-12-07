import java.util.ArrayList;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Main main = new Main();

        ArrayList<Integer> arr1 = main.inputArray(scanner);
        ArrayList<Integer> arr2 = main.inputArray(scanner);

        ArrayList<Integer> res = main.multiplyPolynoms(arr1, arr2);

        main.printRes(res);
    }

    public void printRes(ArrayList<Integer> arr){
        System.out.print("Answer: ");
        for (int i = 0; i < arr.size(); i++){
            if (i == 0) {
                System.out.printf("%d ", arr.getFirst());
            } else if (i == 1) {
                System.out.printf("%+dx ", arr.get(i));
            } else {
                System.out.printf("%+dx**%d ", arr.get(i), i);
            }
        }
    }

    public ArrayList<Integer> inputArray(Scanner scanner){
        System.out.print("Enter array dimensionality: ");
        int n = scanner.nextInt();
        ArrayList<Integer> arr = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            arr.add(scanner.nextInt());
        }
        return arr;
    }

    public ArrayList<Integer> multiplyPolynoms(ArrayList<Integer> arr1, ArrayList<Integer> arr2){
        int n1 = arr1.size();
        int n2 = arr2.size();
        int n = n1 + n2 - 1;

        ArrayList<Integer> res = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            res.add(0);
        }
        for (int i = 0; i < n1; i++){
            for (int j = 0; j < n2; j++){
                int index = i + j;
                int currentValue = res.get(index);
                int addedValue = arr1.get(i) * arr2.get(j);
                res.set(index, currentValue + addedValue);
            }
        }
        return res;
    }
}
