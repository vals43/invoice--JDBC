

import PROG3.model.InvoiceTaxSummary;
import PROG3.model.InvoiceTotal;
import PROG3.model.StatusTotals;
import PROG3.service.DataRetriever;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataRetrieverTest {

    private DataRetriever retriever;

    @BeforeEach
    void setUp() {
        retriever = new DataRetriever();
    }

    @Test
    @DisplayName("Q1 : Total HT par facture")
    void testFindInvoiceTotals() throws SQLException {
        List<InvoiceTotal> totals = retriever.findInvoiceTotals();

        assertEquals(3, totals.size());

        // Alice (100*2 + 50*1)
        assertEquals(250.0, totals.get(0).total());
        // Bob (100*5 + 200*1)
        assertEquals(700.0, totals.get(1).total());
        // Charlie (50*3)
        assertEquals(150.0, totals.get(2).total());
    }

    @Test
    @DisplayName("Q3 : Cumul des totaux par statut")
    void testComputeStatusTotals() throws SQLException {
        StatusTotals statusTotals = retriever.computeStatusTotals();

        assertNotNull(statusTotals);
        assertEquals(700.0, statusTotals.getTotalPaid());
        assertEquals(250.0, statusTotals.getTotalConfirmed());
        assertEquals(150.0, statusTotals.getTotalDraft());
    }

    @Test
    @DisplayName("Q4 : Chiffre d'affaires pondéré HT")
    void testComputeWeightedTurnover() throws SQLException {
        Double result = retriever.computeWeightedTurnover();
        assertEquals(825.0, result);
    }

    @Test
    @DisplayName("Q5-A : Détails HT, TVA (20%) et TTC")
    void testFindInvoiceTaxSummaries() throws SQLException {
        List<InvoiceTaxSummary> summaries = retriever.findInvoiceTaxSummaries();

        InvoiceTaxSummary alice = summaries.get(0);
        assertEquals(250.0, alice.getTotalHt());
        assertEquals(50.0, alice.getTotalTva());
        assertEquals(300.0, alice.getTotalTtc());

        InvoiceTaxSummary bob = summaries.get(1);
        assertEquals(700.0, bob.getTotalHt());
        assertEquals(140.0, bob.getTotalTva());
        assertEquals(840.0, bob.getTotalTtc());
    }

    @Test
    @DisplayName("Q5-B : Chiffre d'affaires TTC pondéré")
    void testComputeWeightedTurnoverTtc() throws SQLException {

        double result = retriever.computeWeightedTurnoverTtc();
        assertEquals(990.0, result);
    }
}