package moneytracker.ui;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import moneytracker.db.DatabaseConnection;
import moneytracker.model.User;
import moneytracker.model.Transaction;

public class DashboardFrame extends javax.swing.JFrame {

    private final User user;
    private int currentPage = 1;
    private final int pageSize = 5;
    private int totalPages = 1;
    private volatile boolean clockRunning = true;

    public DashboardFrame(User user) {
        this.user = user;
        initComponents();
        customizeUI();
        startClock();
        refreshData();
    }

    private void customizeUI() {
        setLocationRelativeTo(null);
        getContentPane().setBackground(new java.awt.Color(245, 247, 250));

        lblWelcome.setText("Welcome, " + user.getFullName());

        // Button Stylings
        btnLogout.setBackground(new java.awt.Color(220, 53, 69));
        btnLogout.setForeground(java.awt.Color.WHITE);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setOpaque(true);
        btnLogout.setFocusPainted(false);

        btnAddIncome.setBackground(new java.awt.Color(46, 117, 89));
        btnAddIncome.setForeground(java.awt.Color.WHITE);
        btnAddIncome.setContentAreaFilled(false);
        btnAddIncome.setOpaque(true);
        btnAddIncome.setFocusPainted(false);

        btnAddExpense.setBackground(new java.awt.Color(200, 70, 70));
        btnAddExpense.setForeground(java.awt.Color.WHITE);
        btnAddExpense.setContentAreaFilled(false);
        btnAddExpense.setOpaque(true);
        btnAddExpense.setFocusPainted(false);

        btnStats.setBackground(new java.awt.Color(255, 255, 255));
        btnStats.setForeground(new java.awt.Color(46, 117, 89));
        btnStats.setContentAreaFilled(false);
        btnStats.setOpaque(true);
        btnStats.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(46, 117, 89), 1));
        btnStats.setFocusPainted(false);

        btnPrev.setBackground(java.awt.Color.WHITE);
        btnPrev.setContentAreaFilled(false);
        btnPrev.setOpaque(true);
        btnPrev.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(218, 224, 233), 1));
        btnPrev.setFocusPainted(false);

        btnNext.setBackground(java.awt.Color.WHITE);
        btnNext.setContentAreaFilled(false);
        btnNext.setOpaque(true);
        btnNext.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(218, 224, 233), 1));
        btnNext.setFocusPainted(false);

        // Header Labels Styling (to look like a table header)
        java.awt.Color headerBg = new java.awt.Color(44, 62, 80);
        java.awt.Color headerFg = java.awt.Color.WHITE;
        java.awt.Font headerFont = new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12);

        lblHdrDate.setOpaque(true);
        lblHdrDate.setBackground(headerBg);
        lblHdrDate.setForeground(headerFg);
        lblHdrDate.setFont(headerFont);
        lblHdrDate.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblHdrType.setOpaque(true);
        lblHdrType.setBackground(headerBg);
        lblHdrType.setForeground(headerFg);
        lblHdrType.setFont(headerFont);
        lblHdrType.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblHdrCategory.setOpaque(true);
        lblHdrCategory.setBackground(headerBg);
        lblHdrCategory.setForeground(headerFg);
        lblHdrCategory.setFont(headerFont);
        lblHdrCategory.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblHdrAmount.setOpaque(true);
        lblHdrAmount.setBackground(headerBg);
        lblHdrAmount.setForeground(headerFg);
        lblHdrAmount.setFont(headerFont);
        lblHdrAmount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblHdrDescription.setOpaque(true);
        lblHdrDescription.setBackground(headerBg);
        lblHdrDescription.setForeground(headerFg);
        lblHdrDescription.setFont(headerFont);
        lblHdrDescription.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        // Configure table grid line visual manually since it's directly on the frame
        tblTransactions.setShowGrid(true);
        tblTransactions.setGridColor(new java.awt.Color(230, 235, 240));
        tblTransactions.setEnabled(false); // Make it read-only
    }

    private void startClock() {
        Thread clockThread = new Thread(new Runnable() {
            @Override
            public void run() {
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a");
                while (clockRunning) {
                    final String timeStr = sdf.format(new Date());
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            lblClock.setText("Time: " + timeStr);
                        }
                    });
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
        });
        clockThread.setDaemon(true); // Stop thread when JVM stops
        clockThread.start();
    }

    public void refreshData() {
        // Run Database Fetching asynchronously in a thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Fetch balance summary
                    final double[] summary = DatabaseConnection.getBalanceSummary(user.getId());
                    final double balance = summary[0];
                    final double income = summary[1];
                    final double expense = summary[2];

                    // Fetch total transactions for pagination calculations
                    final int count = DatabaseConnection.getTransactionCount(user.getId());
                    totalPages = (int) Math.ceil((double) count / pageSize);
                    if (totalPages == 0) totalPages = 1;
                    if (currentPage > totalPages) currentPage = totalPages;

                    // Fetch paginated list
                    int offset = (currentPage - 1) * pageSize;
                    final List<Transaction> transactions = DatabaseConnection.getTransactions(user.getId(), pageSize, offset);

                    // Update UI components back in EDT (Event Dispatch Thread)
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            // Update KPI Cards
                            lblBalanceVal.setText(String.format("$%,.2f", balance));
                            lblIncomeVal.setText(String.format("$%,.2f", income));
                            lblExpenseVal.setText(String.format("$%,.2f", expense));

                            // Balance threshold check
                            if (balance < 0) {
                                lblAlert.setForeground(new java.awt.Color(220, 53, 69));
                                lblAlert.setText("Status: Low Balance Alert! Overdrawn.");
                            } else if (balance < 100) {
                                lblAlert.setForeground(new java.awt.Color(255, 140, 0));
                                lblAlert.setText("Status: Warning! Low Balance (< $100).");
                            } else {
                                lblAlert.setForeground(new java.awt.Color(46, 117, 89));
                                lblAlert.setText("Status: OK (Balance Healthy)");
                            }

                            // Update Pagination label and buttons
                            lblPage.setText("Page " + currentPage + " of " + totalPages);
                            btnPrev.setEnabled(currentPage > 1);
                            btnNext.setEnabled(currentPage < totalPages);

                            // Populate Table Data (direct DefaultTableModel update)
                            String[] colNames = {"Date", "Type", "Category", "Amount", "Description"};
                            DefaultTableModel model = new DefaultTableModel(colNames, 0);
                            
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                            for (Transaction t : transactions) {
                                model.addRow(new Object[]{
                                    sdf.format(t.getDate()),
                                    t.getType(),
                                    t.getCategory(),
                                    String.format("$%,.2f", t.getAmount()),
                                    t.getDescription()
                                });
                            }

                            // Pad the table with empty rows if fewer than pageSize, to maintain fixed height
                            while (model.getRowCount() < pageSize) {
                                model.addRow(new Object[]{"", "", "", "", ""});
                            }

                            tblTransactions.setModel(model);
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblWelcome = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        lblBalanceLbl = new javax.swing.JLabel();
        lblBalanceVal = new javax.swing.JLabel();
        lblIncomeLbl = new javax.swing.JLabel();
        lblIncomeVal = new javax.swing.JLabel();
        lblExpenseLbl = new javax.swing.JLabel();
        lblExpenseVal = new javax.swing.JLabel();
        btnAddIncome = new javax.swing.JButton();
        btnAddExpense = new javax.swing.JButton();
        btnStats = new javax.swing.JButton();
        lblTableTitle = new javax.swing.JLabel();
        lblHdrDate = new javax.swing.JLabel();
        lblHdrType = new javax.swing.JLabel();
        lblHdrCategory = new javax.swing.JLabel();
        lblHdrAmount = new javax.swing.JLabel();
        lblHdrDescription = new javax.swing.JLabel();
        tblTransactions = new javax.swing.JTable();
        btnPrev = new javax.swing.JButton();
        lblPage = new javax.swing.JLabel();
        btnNext = new javax.swing.JButton();
        lblClock = new javax.swing.JLabel();
        lblAlert = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Money Tracker - Dashboard");
        setResizable(false);

        lblWelcome.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblWelcome.setForeground(new java.awt.Color(44, 62, 80));
        lblWelcome.setText("Welcome, User");

        btnLogout.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnLogout.setText("Logout");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        lblBalanceLbl.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblBalanceLbl.setForeground(new java.awt.Color(112, 112, 112));
        lblBalanceLbl.setText("TOTAL BALANCE");

        lblBalanceVal.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblBalanceVal.setForeground(new java.awt.Color(26, 31, 43));
        lblBalanceVal.setText("$0.00");

        lblIncomeLbl.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblIncomeLbl.setForeground(new java.awt.Color(112, 112, 112));
        lblIncomeLbl.setText("TOTAL INCOME");

        lblIncomeVal.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblIncomeVal.setForeground(new java.awt.Color(46, 117, 89));
        lblIncomeVal.setText("$0.00");

        lblExpenseLbl.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblExpenseLbl.setForeground(new java.awt.Color(112, 112, 112));
        lblExpenseLbl.setText("TOTAL EXPENSE");

        lblExpenseVal.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        lblExpenseVal.setForeground(new java.awt.Color(192, 43, 44));
        lblExpenseVal.setText("$0.00");

        btnAddIncome.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAddIncome.setText("Add Income");
        btnAddIncome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddIncomeActionPerformed(evt);
            }
        });

        btnAddExpense.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAddExpense.setText("Add Expense");
        btnAddExpense.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddExpenseActionPerformed(evt);
            }
        });

        btnStats.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnStats.setText("View Breakdown");
        btnStats.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStatsActionPerformed(evt);
            }
        });

        lblTableTitle.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTableTitle.setText("Recent Transactions");

        lblHdrDate.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblHdrDate.setText("Date");

        lblHdrType.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblHdrType.setText("Type");

        lblHdrCategory.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblHdrCategory.setText("Category");

        lblHdrAmount.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblHdrAmount.setText("Amount");

        lblHdrDescription.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblHdrDescription.setText("Description");

        tblTransactions.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        tblTransactions.setRowHeight(30);

        btnPrev.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnPrev.setText("Previous");
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });

        lblPage.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblPage.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPage.setText("Page 1 of 1");

        btnNext.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnNext.setText("Next");
        btnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNextActionPerformed(evt);
            }
        });

        lblClock.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblClock.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblClock.setText("Time: 00:00:00");

        lblAlert.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblAlert.setForeground(new java.awt.Color(38, 114, 62));
        lblAlert.setText("Status: OK");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 330, Short.MAX_VALUE)
                        .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblBalanceLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblBalanceVal, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblIncomeLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblIncomeVal, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblExpenseLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblExpenseVal, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAddIncome, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnAddExpense, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnStats, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblTableTitle)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblHdrDate, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHdrType, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHdrCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHdrAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHdrDescription, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE))
                    .addComponent(tblTransactions, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnPrev, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblPage, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblAlert, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblClock, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(30, 30, 30))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblWelcome)
                    .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblBalanceLbl)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblBalanceVal, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblIncomeLbl)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblIncomeVal, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblExpenseLbl)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblExpenseVal, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddIncome, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAddExpense, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStats, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, Short.MAX_VALUE)
                .addComponent(lblTableTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblHdrDate, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHdrType, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHdrCategory, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHdrAmount, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblHdrDescription, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(2, 2, 2)
                .addComponent(tblTransactions, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrev, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPage, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblClock, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAlert, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        clockRunning = false;
        new LoginFrame().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnAddIncomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddIncomeActionPerformed
        new AddTransactionFrame(user, "INCOME", this).setVisible(true);
    }//GEN-LAST:event_btnAddIncomeActionPerformed

    private void btnAddExpenseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddExpenseActionPerformed
        new AddTransactionFrame(user, "EXPENSE", this).setVisible(true);
    }//GEN-LAST:event_btnAddExpenseActionPerformed

    private void btnStatsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStatsActionPerformed
        new StatisticsFrame(user).setVisible(true);
    }//GEN-LAST:event_btnStatsActionPerformed

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevActionPerformed
        if (currentPage > 1) {
            currentPage--;
            refreshData();
        }
    }//GEN-LAST:event_btnPrevActionPerformed

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        if (currentPage < totalPages) {
            currentPage++;
            refreshData();
        }
    }//GEN-LAST:event_btnNextActionPerformed

    public static void main(String args[]) {
        // For NetBeans IDE main entry compat
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddExpense;
    private javax.swing.JButton btnAddIncome;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JButton btnStats;
    private javax.swing.JLabel lblAlert;
    private javax.swing.JLabel lblBalanceLbl;
    private javax.swing.JLabel lblBalanceVal;
    private javax.swing.JLabel lblClock;
    private javax.swing.JLabel lblExpenseLbl;
    private javax.swing.JLabel lblExpenseVal;
    private javax.swing.JLabel lblHdrAmount;
    private javax.swing.JLabel lblHdrCategory;
    private javax.swing.JLabel lblHdrDate;
    private javax.swing.JLabel lblHdrDescription;
    private javax.swing.JLabel lblHdrType;
    private javax.swing.JLabel lblIncomeLbl;
    private javax.swing.JLabel lblIncomeVal;
    private javax.swing.JLabel lblPage;
    private javax.swing.JLabel lblTableTitle;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JTable tblTransactions;
    // End of variables declaration//GEN-END:variables
}
