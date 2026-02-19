package PROG3;

import PROG3.service.DataRetriever;

public class Main {
    public static void main(String[] args) {
        DataRetriever data = new DataRetriever();

        try {
            //System.out.println(data.findInvoiceTotals());
            //System.out.println(data.findConfirmedAndPaidInvoiceTotals());
            //System.out.println(data.computeStatusTotals());
            System.out.println(data.computeWeightedTurnoverTtc());


        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
