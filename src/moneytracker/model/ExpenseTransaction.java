package moneytracker.model;

import java.util.Date;

public class ExpenseTransaction extends Transaction {
    public ExpenseTransaction(int id, int userId, double amount, String category, String description, Date date) {
        super(id, userId, amount, category, description, date);
    }

    @Override
    public String getType() {
        return "EXPENSE";
    }
}
