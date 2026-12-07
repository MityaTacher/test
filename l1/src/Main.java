import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        List<Tariff> tariffs = new ArrayList<>();
        tariffs.add(new GamingTariff("gaming lite", 2099.99, 650, 96, 3, false));
        tariffs.add(new GamingTariff("gaming pro", 6999.99, 12, 92, 4, true));
        tariffs.add(new ProTariff("mega pro", 999.99, 2_127, 12, 120, false));
        tariffs.add(new EcoTariff("ultra econom", 299.99, 20_000, 3, 60));
        tariffs.add(new ProTariff("ultra mega pro", 1599.99, 918, 15, 125, true));

        tariffs.sort(Comparator.comparingDouble(Tariff::getPrice));
        System.out.println("Sorted tariffs: ");
        int totalSubs = 0;
        for (Tariff tariff : tariffs){
            System.out.println("\t" + tariff);
            totalSubs += tariff.getSubs();
        }
        System.out.printf("Total subs: %d\n", totalSubs);

        double minPrice = 1500.0;
        int minInternet = 55;
        int minSubs = 150;
        boolean isFound = false;
        for (Tariff tariff : tariffs) {
            if (tariff.getPrice() >= minPrice &&
            tariff.getInternetGb() >= minInternet &&
            tariff.getSubs() >= minSubs) {
                System.out.println("Found tariff: " + tariff.getName());
                isFound = true;
            }
        }
        if (!isFound) System.out.println("Nothing found");

    }
}


