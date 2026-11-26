package services;

import model.Holding;
import model.Investor;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class PortfolioService {

    public void displayPortfolio(Investor investor) {
        Collection<Holding> holdings = investor.getPortfolio().getAllHoldings();

        System.out.println("\n==================================================================================================");
        System.out.println("                            INVESTOR PORTFOLIO & HOLDINGS");
        System.out.println(" Investor: " + investor.getName() + " (" + investor.getUserId() + ")");
        System.out.println(" Available Cash: ₹" + investor.getWallet().getBalance());
        System.out.println("==================================================================================================");
        System.out.printf("%-12s %-8s %-14s %-14s %-15s %-15s %-12s\n",
                "Symbol", "Qty", "Avg Buy Price", "Current Price", "Invested Val", "Current Val", "P&L (Unrealized)");
        System.out.println("--------------------------------------------------------------------------------------------------");

        if (holdings.isEmpty()) {
            System.out.println("  Portfolio is currently empty. Place buy orders to accumulate stocks!");
        } else {
            // Lecture 20-22: Iterator traversal
            Iterator<Holding> iterator = holdings.iterator();
            while (iterator.hasNext()) {
                Holding h = iterator.next();
                System.out.printf("%-12s %-8d ₹%-13.2f ₹%-13.2f ₹%-14.2f ₹%-14.2f ₹%+.2f (%+.2f%%)\n",
                        h.getStock().getSymbol(),
                        h.getQuantity(),
                        h.getAveragePrice(),
                        h.getStock().getPrice(),
                        h.getInvestedValue(),
                        h.getCurrentValue(),
                        h.getProfitLoss(),
                        h.getProfitLossPercentage());
            }
        }
        System.out.println("--------------------------------------------------------------------------------------------------");

        BigDecimal totalInvested = investor.getPortfolio().getTotalInvestedValue();
        BigDecimal totalCurrent = investor.getPortfolio().getTotalCurrentValue();
        BigDecimal totalPl = investor.getPortfolio().getTotalProfitLoss();
        BigDecimal netWorth = investor.getWallet().getBalance().add(totalCurrent);

        System.out.printf(" Total Invested   : ₹%.2f\n", totalInvested);
        System.out.printf(" Current Valuation: ₹%.2f\n", totalCurrent);
        System.out.printf(" Total P&L        : ₹%+.2f\n", totalPl);
        System.out.printf(" Total Net Worth  : ₹%.2f (Cash + Stock Value)\n", netWorth);
        System.out.println("==================================================================================================\n");
    }

    public void displayAnalytics(Investor investor) {
        Collection<Holding> holdingsCollection = investor.getPortfolio().getAllHoldings();

        System.out.println("\n==================================================================================================");
        System.out.println("                               PORTFOLIO PERFORMANCE ANALYTICS");
        System.out.println(" Investor: " + investor.getName() + " (" + investor.getUserId() + ")");
        System.out.println("==================================================================================================");

        if (holdingsCollection.isEmpty()) {
            System.out.println("No holdings available for analytics.");
            return;
        }

        // Lecture 16-19: ArrayList
        List<Holding> list = new ArrayList<Holding>(holdingsCollection);

        // Lecture 23-25: Comparator implementations
        int profitableCount = 0;
        int lossCount = 0;
        int breakEvenCount = 0;

        Holding bestPerformer = null;
        Holding worstPerformer = null;
        Holding largestHolding = null;

        for (int i = 0; i < list.size(); i++) {
            Holding h = list.get(i);
            BigDecimal pl = h.getProfitLoss();

            if (pl.compareTo(BigDecimal.ZERO) > 0) {
                profitableCount++;
            } else if (pl.compareTo(BigDecimal.ZERO) < 0) {
                lossCount++;
            } else {
                breakEvenCount++;
            }

            // Find best performer
            if (bestPerformer == null || pl.compareTo(bestPerformer.getProfitLoss()) > 0) {
                bestPerformer = h;
            }

            // Find worst performer
            if (worstPerformer == null || pl.compareTo(worstPerformer.getProfitLoss()) < 0) {
                worstPerformer = h;
            }

            // Find largest position by current value
            if (largestHolding == null || h.getCurrentValue().compareTo(largestHolding.getCurrentValue()) > 0) {
                largestHolding = h;
            }
        }

        BigDecimal totalVal = investor.getPortfolio().getTotalCurrentValue();

        System.out.println("1. Position Breakdown:");
        System.out.println("   - Profitable Positions : " + profitableCount);
        System.out.println("   - In-the-Red Positions : " + lossCount);
        System.out.println("   - Break-Even Positions : " + breakEvenCount);

        if (bestPerformer != null) {
            System.out.printf("2. Top Performer      : %s (+₹%.2f / +%.2f%%)\n",
                    bestPerformer.getStock().getSymbol(), bestPerformer.getProfitLoss(), bestPerformer.getProfitLossPercentage());
        }

        if (worstPerformer != null) {
            System.out.printf("3. Weakest Performer   : %s (₹%.2f / %.2f%%)\n",
                    worstPerformer.getStock().getSymbol(), worstPerformer.getProfitLoss(), worstPerformer.getProfitLossPercentage());
        }

        if (largestHolding != null) {
            System.out.printf("4. Largest Allocation  : %s (Value: ₹%.2f)\n",
                    largestHolding.getStock().getSymbol(), largestHolding.getCurrentValue());
        }

        System.out.println("\n5. Asset Allocation Weights (Sorted by Value using Collections.sort & Comparator):");
        if (totalVal.compareTo(BigDecimal.ZERO) > 0) {
            // Lecture 23-25: Collections.sort with custom Comparator
            Collections.sort(list, new Comparator<Holding>() {
                @Override
                public int compare(Holding h1, Holding h2) {
                    return h2.getCurrentValue().compareTo(h1.getCurrentValue());
                }
            });

            for (Holding h : list) {
                BigDecimal weight = h.getCurrentValue()
                        .divide(totalVal, 4, RoundingMode.HALF_UP)
                        .multiply(new BigDecimal("100"))
                        .setScale(2, RoundingMode.HALF_UP);
                System.out.printf("   - %-12s: %6.2f%% of equity portfolio (₹%.2f)\n",
                        h.getStock().getSymbol(), weight, h.getCurrentValue());
            }
        }
        System.out.println("==================================================================================================\n");
    }
}
