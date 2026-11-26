package services;

import exception.UserNotFoundException;
import model.Investor;
import util.IdGenerator;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class UserService {
    private final Map<String, Investor> investors = new HashMap<>();

    public synchronized Investor registerInvestor(String name, String email) {
        String id = IdGenerator.nextInvestorId();
        Investor investor = new Investor(id, name, email);
        investors.put(id.toUpperCase(), investor);
        return investor;
    }

    public synchronized Investor getInvestor(String investorId) {
        if (investorId == null) {
            throw new UserNotFoundException("Investor ID cannot be null.");
        }
        Investor investor = investors.get(investorId.trim().toUpperCase());
        if (investor == null) {
            throw new UserNotFoundException("Investor with ID '" + investorId + "' was not found.");
        }
        return investor;
    }

    public synchronized Collection<Investor> getAllInvestors() {
        return Collections.unmodifiableCollection(investors.values());
    }

    public synchronized boolean exists(String investorId) {
        return investorId != null && investors.containsKey(investorId.trim().toUpperCase());
    }
}
