package util;

import model.Holding;
import model.Investor;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Iterator;

public class FileManager {
    public static void exportPortfolioReport(Collection<Investor> investors, String filePath) throws IOException {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(filePath));
            
            // StringBuilder demonstration (Lecture 6-9)
            StringBuilder sb = new StringBuilder();
            sb.append("=========================================================================================\n");
            sb.append("               STOCK MARKET PAPER TRADING - PORTFOLIO & AUDIT REPORT\n");
            sb.append("               Generated on: ").append(DateUtil.format(LocalDateTime.now())).append("\n");
            sb.append("=========================================================================================\n\n");
            writer.write(sb.toString());

            Iterator<Investor> invIterator = investors.iterator();
            while (invIterator.hasNext()) {
                Investor inv = invIterator.next();
                writer.write("Investor ID    : " + inv.getUserId() + "\n");
                writer.write("Name           : " + inv.getName() + " (" + inv.getEmail() + ")\n");
                writer.write("Cash Balance   : ₹" + inv.getWallet().getBalance() + "\n");
                writer.write("Stock Holdings :\n");
                writer.write(String.format("  %-12s %-8s %-12s %-14s %-14s %-12s\n",
                        "Symbol", "Qty", "Avg Price", "Invested Val", "Current Val", "P&L"));
                writer.write("  -----------------------------------------------------------------------------------\n");

                Collection<Holding> holdings = inv.getPortfolio().getAllHoldings();
                if (holdings.isEmpty()) {
                    writer.write("  (No active holdings)\n");
                } else {
                    Iterator<Holding> hIt = holdings.iterator();
                    while (hIt.hasNext()) {
                        Holding h = hIt.next();
                        writer.write(String.format("  %-12s %-8d ₹%-11.2f ₹%-13.2f ₹%-13.2f ₹%+.2f (%+.2f%%)\n",
                                h.getStock().getSymbol(),
                                h.getQuantity(),
                                h.getAveragePrice(),
                                h.getInvestedValue(),
                                h.getCurrentValue(),
                                h.getProfitLoss(),
                                h.getProfitLossPercentage()));
                    }
                }

                BigDecimal totalInvested = inv.getPortfolio().getTotalInvestedValue();
                BigDecimal totalCurrent = inv.getPortfolio().getTotalCurrentValue();
                BigDecimal totalPl = inv.getPortfolio().getTotalProfitLoss();
                BigDecimal totalNetWorth = inv.getWallet().getBalance().add(totalCurrent);

                writer.write(String.format("  Total Invested: ₹%.2f | Current Holding Val: ₹%.2f | Unrealized P&L: ₹%+.2f\n",
                        totalInvested, totalCurrent, totalPl));
                writer.write(String.format("  Total Net Worth (Cash + Stocks): ₹%.2f\n\n", totalNetWorth));
                writer.write("-----------------------------------------------------------------------------------------\n\n");
            }
        } finally {
            // Lecture 10-12: try-finally resource cleanup
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.out.println("Error closing file writer: " + e.getMessage());
                }
            }
        }
    }
}
