package PROG3.model;

public class InvoiceTaxSummary {
    private int id;
    private Double totalHt;
    private Double totalTva;
    private Double totalTtc;

    public InvoiceTaxSummary() {}

    public void setId(int id) { this.id = id; }
    public void setTotalHt(Double totalHt) { this.totalHt = totalHt; }
    public void setTotalTva(Double totalTva) { this.totalTva = totalTva; }
    public void setTotalTtc(Double totalTtc) { this.totalTtc = totalTtc; }

    public int id() {
        return id;
    }

    public Double getTotalHt() {
        return totalHt;
    }

    public Double getTotalTva() {
        return totalTva;
    }

    public Double getTotalTtc() {
        return totalTtc;
    }

    @Override
    public String toString() {
        return id + " | HT " + totalHt + " | TVA " + totalTva + " | TTC " + totalTtc;
    }
}