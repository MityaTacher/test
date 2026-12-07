package lab7.model;

/**
 * Валюта: сущность предметной области (таблица currency).
 */
public class Currency {

    private int id;
    private String code;   // трёхбуквенный код, например USD
    private String name;   // название, например "Доллар США"

    public Currency() {
    }

    public Currency(int id, String code, String name) {
        this.id = id;
        this.code = code;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Currency [id=" + id + ", code=" + code + ", name=" + name + "]";
    }
}
