public class GamingTariff extends Tariff implements Support{
    private boolean psPlusSub;
    public GamingTariff(String name, double price, int subs, int internetGb, int minutes, boolean psPlusSub) {
        super(name, price, subs, internetGb, minutes);
        this.psPlusSub = psPlusSub;
    }

    @Override
    public void getSupport() {
        System.out.println("bip bip");
    }

    public boolean isPsPlusSub() {
        return psPlusSub;
    }

    public void setPsPlusSub(boolean psPlusSub) {
        this.psPlusSub = psPlusSub;
    }

    @Override
    public String toString() {
        return super.toString() + "| psPlusSub: " + (psPlusSub ? "yes" : "no");
    }
}
