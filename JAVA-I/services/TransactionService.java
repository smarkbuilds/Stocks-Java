package services;

import enums.TransactionType;
import model.Transaction;
import util.DateUtil;
import util.IdGenerator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class TransactionService {
    // Lecture 16-19: ArrayList
    private List<Transaction> transactions;

    public TransactionService() {
        this.transactions = new ArrayList<Transaction>();
    }

    public synchronized Transaction recordTransaction(String investorId, TransactionType type, String stockSymbol, int quantity, BigDecimal amount) {
        String txnId = IdGenerator.nextTransactionId();
        Transaction txn = new Transaction(txnId, investorId, type, stockSymbol, quantity, amount);
        transactions.add(txn);
        return txn;
    }

    public synchronized List<Transaction> getTransactionsByInvestor(String investorId) {
        List<Transaction> result = new ArrayList<Transaction>();
        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            if (t.getInvestorId().equalsIgnoreCase(investorId)) {
                result.add(t);
            }
        }
        return result;
    }

    public synchronized List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public void displayInvestorTransactions(String investorId) {
        List<Transaction> list = getTransactionsByInvestor(investorId);
        System.out.println("\n=========================================================================================");
        System.out.println("                         TRANSACTION AUDIT LOG: " + investorId);
        System.out.println("=========================================================================================");
        System.out.printf("%-10s %-12s %-12s %-8s %-15s %-20s\n", "TXN ID", "TYPE", "SYMBOL", "QTY", "AMOUNT", "TIMESTAMP");
        System.out.println("-----------------------------------------------------------------------------------------");

        if (list.isEmpty()) {
            System.out.println("No transactions found for this investor.");
        } else {
            // Lecture 20-22: Iterator traversal
            Iterator<Transaction> it = list.iterator();
            while (it.hasNext()) {
                Transaction t = it.next();
                System.out.printf("%-10s %-12s %-12s %-8d ₹%-14.2f %-20s\n",
                        t.getTransactionId(),
                        t.getType(),
                        t.getStockSymbol(),
                        t.getQuantity(),
                        t.getAmount(),
                        DateUtil.format(t.getTimestamp()));
            }
        }
        System.out.println("=========================================================================================\n");
    }
}
