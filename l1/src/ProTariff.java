public class ProTariff extends Tariff implements Support{
    private boolean cloudIncluded;
    public ProTariff(String name, double price, int subs, int internetGb, int minutes, boolean cloudIncluded) {
        super(name, price, subs, internetGb, minutes);
        this.cloudIncluded = cloudIncluded;
    }

    @Override
    public void getSupport() {
        System.out.println("Hello, pls support");
    }

    @Override
    public String toString() {
        return super.toString() + "| Cloud: " + (cloudIncluded ? "yes" : "no");
    }

    public boolean isCloudIncluded() {
        return cloudIncluded;
    }

    public void setCloudIncluded(boolean cloudIncluded) {
        this.cloudIncluded = cloudIncluded;
    }
}
