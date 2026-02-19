package PROG3.model;

public class StatusTotals {
    private final Double totalPaid;
    private final Double totalConfirmed;
    private final Double totalDraft;

    public StatusTotals(Double totalPaid, Double totalConfirmed, Double totalDraft) {
        this.totalPaid = totalPaid;
        this.totalConfirmed = totalConfirmed;
        this.totalDraft = totalDraft;
    }

    public Double getTotalPaid() {
        return totalPaid;
    }

    public Double getTotalConfirmed() {
        return totalConfirmed;
    }

    public Double getTotalDraft() {
        return totalDraft;
    }

    @Override
    public String toString() {
        return "total_paid = " + totalPaid +
                "\ntotal_confirmed = " + totalConfirmed +
                "\ntotal_draft = " + totalDraft;
    }
}
