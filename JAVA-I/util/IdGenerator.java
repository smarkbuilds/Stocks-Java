package util;

public class IdGenerator {
    private static int investorCount = 100;
    private static int orderCount = 500;
    private static int tradeCount = 1000;
    private static int txnCount = 5000;

    public static synchronized String nextInvestorId() {
        investorCount++;
        return "INV" + investorCount;
    }

    public static synchronized String nextOrderId() {
        orderCount++;
        return "ORD" + orderCount;
    }

    public static synchronized String nextTradeId() {
        tradeCount++;
        return "TRD" + tradeCount;
    }

    public static synchronized String nextTransactionId() {
        txnCount++;
        return "TXN" + txnCount;
    }
}
