package PROG3.service;

import PROG3.DB.DBConnection;
import PROG3.model.InvoiceTaxSummary;
import PROG3.model.InvoiceTotal;
import PROG3.model.StatusTotals;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

    private final DBConnection dbConnection = new DBConnection();


        // ==============================
        // Q1 - Total par facture
        // ==============================
        public List<InvoiceTotal> findInvoiceTotals() throws SQLException {
            List<InvoiceTotal> list = new ArrayList<>();

            String sql = """
            SELECT i.id, i.customer_name,
                   SUM(il.quantity * il.unit_price) AS total
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
            GROUP BY i.id, i.customer_name
            ORDER BY i.id
        """;

            try (Connection conn = dbConnection.getDBConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    InvoiceTotal invoice = new InvoiceTotal();

                    invoice.setId(rs.getInt("id"));
                    invoice.setCustomerName(rs.getString("customer_name"));
                    invoice.setTotal(rs.getDouble("total"));

                    list.add(invoice);
                }
            }

            return list;
        }

        // ==============================
        // Q2 - Confirmed & Paid
        // ==============================
        public List<InvoiceTotal> findConfirmedAndPaidInvoiceTotals() throws SQLException {
            List<InvoiceTotal> list = new ArrayList<>();

            String sql = """
            SELECT i.id, i.customer_name,i.status,
                   SUM(il.quantity * il.unit_price) AS total
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
            WHERE i.status IN ('CONFIRMED','PAID')
            GROUP BY i.id, i.customer_name
            ORDER BY i.id;
        """;

            try (Connection conn = dbConnection.getDBConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    InvoiceTotal invoice = new InvoiceTotal();

                    invoice.setId(rs.getInt("id"));
                    invoice.setCustomerName(rs.getString("customer_name"));
                    invoice.setStatus(rs.getString("status"));
                    invoice.setTotal(rs.getDouble("total"));

                    list.add(invoice);
                }
            }

            return list;
        }

        // ==============================
        // Q3 - Totaux par statut
        // ==============================
        public StatusTotals computeStatusTotals() throws SQLException {

            String sql = """
            SELECT
                SUM(CASE WHEN i.status = 'PAID'
                    THEN il.quantity * il.unit_price ELSE 0 END) AS PAID,

                SUM(CASE WHEN i.status = 'CONFIRMED'
                    THEN il.quantity * il.unit_price ELSE 0 END) AS CONFIRMED,

                SUM(CASE WHEN i.status = 'DRAFT'
                    THEN il.quantity * il.unit_price ELSE 0 END) AS DRAFT
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
        """;

            try (Connection conn = dbConnection.getDBConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new StatusTotals(
                            rs.getDouble("PAID"),
                            rs.getDouble("CONFIRMED"),
                            rs.getDouble("DRAFT")
                    );
                }
            }

            return null;
        }

        // ==============================
        // Q4 - Chiffre d'affaires pondéré
        // ==============================
        public Double computeWeightedTurnover() throws SQLException {

            String sql = """
            SELECT SUM(
                CASE
                    WHEN i.status = 'PAID'
                        THEN il.quantity * il.unit_price
                    WHEN i.status = 'CONFIRMED'
                        THEN il.quantity * il.unit_price * 0.5
                    ELSE 0
                END
            ) AS weighted_turnover
            FROM invoice i
            JOIN invoice_line il ON i.id = il.invoice_id
        """;

            try (Connection conn = dbConnection.getDBConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("weighted_turnover");
                }
            }

            return 0.0;
        }

    // ==========================================
    // Q5-A - Totaux HT, TVA et TTC par facture
    // ==========================================
    public List<InvoiceTaxSummary> findInvoiceTaxSummaries() throws SQLException {
        List<InvoiceTaxSummary> list = new ArrayList<>();

        String sql = """
        SELECT 
            i.id, 
            SUM(il.quantity * il.unit_price) AS total_ht,
            (SUM(il.quantity * il.unit_price) * tc.rate / 100) AS total_tva,
            (SUM(il.quantity * il.unit_price) * (1 + tc.rate / 100)) AS total_ttc
        FROM invoice i
        JOIN invoice_line il ON i.id = il.invoice_id
        CROSS JOIN tax_config tc 
        WHERE tc.label = 'TVA STANDARD'
        GROUP BY i.id, tc.rate
        ORDER BY i.id
    """;

        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                InvoiceTaxSummary summary = new InvoiceTaxSummary();
                summary.setId(rs.getInt("id"));
                summary.setTotalHt(rs.getDouble("total_ht"));
                summary.setTotalTva(rs.getDouble("total_tva"));
                summary.setTotalTtc(rs.getDouble("total_ttc"));
                list.add(summary);
            }
        }
        return list;
    }

    // ==========================================
    // Q5-B - Chiffre d'affaires TTC pondéré
    // ==========================================
    public double computeWeightedTurnoverTtc() throws SQLException {
        String sql = """
        SELECT SUM(
            CASE 
                WHEN i.status = 'PAID' 
                    THEN (il.quantity * il.unit_price * (1 + tc.rate / 100)) * 1.0
                WHEN i.status = 'CONFIRMED' 
                    THEN (il.quantity * il.unit_price * (1 + tc.rate / 100)) * 0.5
                ELSE 0 
            END
        ) AS weighted_ttc
        FROM invoice i
        JOIN invoice_line il ON i.id = il.invoice_id
        CROSS JOIN tax_config tc
        WHERE tc.label = 'TVA STANDARD'
    """;

        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("weighted_ttc");
            }
        }
        return 0.0;
    }
}
