import java.util.Scanner;

public class Array {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int[] arr_length = {4, 3, 4, 5};
        for (int l : arr_length) {
            int[] arr = input_array(scanner, l);
            int min = find_min(arr);
            int max = find_max(arr);
            System.out.println("min: " + min + "; max: " + max + "\nOld array: ");
            print_array(arr);
            System.out.print("\nNew array: ");
            int[] new_arr = swap_elements(arr, min, max);
            print_array(new_arr);
            System.out.print("\n\n");
        }
    }


    static void print_array(int[] arr) {
        for (int i : arr) {
            System.out.print(i + " ");
        }
    }


    static int[] swap_elements(int[] arr, int ind_1, int ind_2){
        int[] res = arr.clone();
        int tmp = res[ind_1];
        res[ind_1] = res[ind_2];
        res[ind_2] = tmp;
        return res;
    }


    static int find_min(int[] arr) {
        int res = 0;
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < arr[res]) {
                res = i;
            }
        }
        return res;
    }

    static int find_max(int[] arr) {
        int res = 0;
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > arr[res]) {
                res = i;
            }
        }
        return res;
    }


    static int[] input_array(Scanner scanner, int length) {
        int[] arr = new int[length];
        for (int i = 0; i < length; i++) {
            arr[i] = scanner.nextInt();
        }
        return arr;
    }
}
