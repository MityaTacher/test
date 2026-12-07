import java.util.Objects;

public abstract class Tariff {
    private String name;
    private double price;
    private int subs;
    private int internetGb;
    private int minutes;

    public Tariff(String name, double price, int subs, int internetGb, int minutes) {
        this.name = name;
        this.price = price;
        this.subs = subs;
        this.internetGb = internetGb;
        this.minutes = minutes;
    }

    @Override
    public String toString() {
        return "%s: (%dGb, %dmin) / %.2frub. [ %dsubs ] ".formatted(name, internetGb, minutes, price, subs);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Tariff tariff = (Tariff) o;
        return Double.compare(price, tariff.price) == 0 &&
                subs == tariff.subs &&
                internetGb == tariff.internetGb &&
                minutes == tariff.minutes &&
                Objects.equals(name, tariff.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, price, subs, internetGb, minutes);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getSubs() {
        return subs;
    }

    public void setSubs(int subs) {
        this.subs = subs;
    }

    public int getInternetGb() {
        return internetGb;
    }

    public void setInternetGb(int internetGb) {
        this.internetGb = internetGb;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }
}
