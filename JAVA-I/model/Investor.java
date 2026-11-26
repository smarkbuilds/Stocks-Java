package model;

import enums.UserType;

public class Investor extends User {
    private final Wallet wallet;
    private final Portfolio portfolio;

    public Investor(String userId, String name, String email) {
        super(userId, name, email, UserType.INVESTOR);
        this.wallet = new Wallet();
        this.portfolio = new Portfolio();
    }

    public Wallet getWallet() {
        return wallet;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    @Override
    public void displayProfile() {
        System.out.println("==============================================");
        System.out.println("INVESTOR PROFILE");
        System.out.println("Investor ID    : " + userId);
        System.out.println("Name           : " + name);
        System.out.println("Email          : " + email);
        System.out.println("Wallet Balance : ₹" + wallet.getBalance());
        System.out.println("Total Holdings : " + portfolio.getAllHoldings().size() + " stocks");
        System.out.println("==============================================");
    }
}
