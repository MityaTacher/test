import java.util.LinkedList;
import java.util.Scanner;

public class Linked_List {
    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        int[] arr_length = {4, 3, 4, 5};
        for (int length : arr_length) {
            LinkedList<Integer> arr = input_arr(length, scanner);
            int min = find_min(arr);
            int max = find_max(arr);
            System.out.println("min: " + min + "; max: " + max + "\nOld array: ");
            print_array(arr);
            System.out.print("\nNew array: ");
            LinkedList<Integer> new_arr = swap_elements(arr, min, max);
            print_array(new_arr);
            System.out.print("\n\n");
        }

    }

    static LinkedList<Integer> swap_elements(LinkedList<Integer> arr, int ind_1, int ind_2) {
        LinkedList<Integer> res = new LinkedList<>(arr);
        int tmp = res.get(ind_1);
        res.set(ind_1, res.get(ind_2));
        res.set(ind_2, tmp);
        return res;
    }


    static int find_max(LinkedList<Integer> arr) {
        int max = 0;
        for (int i = 1; i < arr.size(); i++) {
            if (arr.get(i) > arr.get(max)) {
                max = i;
            }
        }
        return max;
    }


    static int find_min(LinkedList<Integer> arr) {
        int min = 0;
        for (int i = 1; i < arr.size(); i++) {
            if (arr.get(i) < arr.get(min)) {
                min = i;
            }
        }
        return min;
    }


    static LinkedList<Integer> input_arr(int l, Scanner scanner) {
        LinkedList<Integer> arr = new LinkedList<>();
        for (int i = 0; i < l; i++) {
            arr.add(scanner.nextInt());
        }
        return arr;
    }


    static void print_array(LinkedList<Integer> arr) {
        for (int i : arr) {
            System.out.print(i + " ");
        }

    }

}
