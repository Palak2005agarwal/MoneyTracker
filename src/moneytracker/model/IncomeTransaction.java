package moneytracker.model;

import java.util.Date;

public class IncomeTransaction extends Transaction {
    public IncomeTransaction(int id, int userId, double amount, String category, String description, Date date) {
        super(id, userId, amount, category, description, date);
    }

    @Override
    public String getType() {
        return "INCOME";
    }
}
