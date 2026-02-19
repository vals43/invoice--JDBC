package PROG3.model;

public class InvoiceTotal {
    private  Integer id;
    private  String customerName;
    private  String status;
    private  Double total;

    public InvoiceTotal() {
    }

    public Integer id() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String customerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String status() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double total() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    @Override
    public String toString() {
        return '{'+
                "id=" + id +
                ",Name='" + customerName + '\'' +
                (status != null ? ", status='" + status + "'" : "") + // Ajoute le texte ou une chaîne vide
                ", total=" + total +
                '}';
    }
}
