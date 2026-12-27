package Models;

public class Accessory {
    private final int id;
    private String name;
    private int price;
    private boolean exclusive; // true = khusus member yang ikut sesi PT

    public Accessory(int id, String name, int price, boolean exclusive) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.exclusive = exclusive;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public boolean isExclusive() {
        return exclusive;
    }

    public void setExclusive(boolean exclusive) {
        this.exclusive = exclusive;
    }

    @Override
    public String toString() {
        String type = "Biasa";
        if (exclusive) {
            type = "Eksklusif";
        }
        return name + " - " + price + " poin (" + type + ")";
    }
}
