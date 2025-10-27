package com.library.core;

import com.library.model.Book;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.Calendar;

//main
public class FineCalculator {

    // 
    private static final int LOAN_DAYS = 7;
    private static final double TIER_1_FINE = 10.00; // Rs. 10 for first week overdue (days 1-7)
    private static final double TIER_2_FINE = 20.00; // Rs. 20 for subsequent weeks (days 8+)
    private static final double LOST_FEE_FLAT = 100.00; // Rs. 100 additional fee
    private static final double LOST_FEE_PERCENT = 0.6667; // 2/3 of the book's price
    
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

 //inner
    public static class FineResult {
        private final String dueDate;
        private final long daysOverdue;
        private final long weeksOverdue;
        private final double overdueFine;
        private final double bookLostFee;
        private final double totalFine;
        private final boolean isBookLost;
        private final String message;

        public FineResult(String dueDate, long daysOverdue, long weeksOverdue, 
                          double overdueFine, double bookLostFee, double totalFine, boolean isBookLost, String message) {
            this.dueDate = dueDate;
            this.daysOverdue = daysOverdue;
            this.weeksOverdue = weeksOverdue;
            this.overdueFine = overdueFine;
            this.bookLostFee = bookLostFee;
            this.totalFine = totalFine;
            this.isBookLost = isBookLost;
            this.message = message;
        }

        // 
        public String getDueDate() { return dueDate; }
        public long getDaysOverdue() { return daysOverdue; }
        public long getWeeksOverdue() { return weeksOverdue; }
        public double getOverdueFine() { return overdueFine; }
        public double getBookLostFee() { return bookLostFee; }
        public double getTotalFine() { return totalFine; }
        public boolean isBookLost() { return isBookLost; }
        public String getMessage() { return message; }
    }

   //
    public FineResult calculate(String issueDateStr, String returnDateStr, boolean isLost, Book book) throws ParseException {
        
        Date issueDate = dateFormat.parse(issueDateStr);
        Date returnDate = dateFormat.parse(returnDateStr);

        // cal due date
        Calendar cal = Calendar.getInstance();
        cal.setTime(issueDate);
        cal.add(Calendar.DAY_OF_YEAR, LOAN_DAYS);
        Date dueDate = cal.getTime();
        String dueDateStr = dateFormat.format(dueDate);

        //
        long timeDiff = returnDate.getTime() - dueDate.getTime();
        
        long daysOver = 0;
        long weeksOver = 0;
        
        if (timeDiff > 0) {
            
            daysOver = (long) Math.ceil((double) timeDiff / (1000 * 60 * 60 * 24));
            
            //  Calculate Weeks  
            weeksOver = (daysOver + 6) / 7;
        }

        // fine result
        double fine = 0;
        if (weeksOver == 1) {
            fine = TIER_1_FINE; // Rs. 10
        } else if (weeksOver > 1) {
            fine = TIER_1_FINE; // Rs. 10 for first week
            fine += (weeksOver - 1) * TIER_2_FINE; // + Rs. 20 for each extra week
        }

        // lost book fee
        double lostFee = 0;
        if (isLost) {
            lostFee = (book.getPrice() * LOST_FEE_PERCENT) + LOST_FEE_FLAT;
        }
        
        // 
        double totalFine = fine + lostFee;

        // 
        String msg;
        String fineSummary; 

        if (weeksOver == 0) {
            fineSummary = "Book is not overdue.%n  Overdue Fine: Rs.0.00%n";
        } else if (weeksOver == 1) {
            fineSummary = String.format("Overdue: %d days (First week overdue)%n"
                                         + "  Fine (Week 1): Rs.%.2f%n"
                                         + "  Total Overdue Fine: Rs.%.2f%n",
                                         daysOver, TIER_1_FINE, fine);
        } else {
            long subWeeks = weeksOver - 1;
            double subFine = subWeeks * TIER_2_FINE;
            fineSummary = String.format("Overdue: %d days (%d weeks)%n"
                                         + "  Fine (Week 1): Rs.%.2f%n"
                                         + "  Fine (Subsequent %d weeks): %d x Rs.%.2f = Rs.%.2f%n"
                                         + "  Total Overdue Fine: Rs.%.2f%n",
                                         daysOver, weeksOver,
                                         TIER_1_FINE,
                                         subWeeks, subWeeks, TIER_2_FINE, subFine,
                                         fine);
        }

        if (isLost) {
            msg = String.format("%s%n" // fineSummary
                              + "Book Lost Fee Applied:%n"
                              + "  Book Price: Rs.%.2f%n"
                              + "  Lost Fee (2/3 Price + Rs.100): Rs.%.2f%n%n"
                              + "GRAND TOTAL: Rs.%.2f",
                              fineSummary, book.getPrice(), lostFee, totalFine);
        } else {
            msg = fineSummary;
            if (daysOver == 0) {
                msg = "Book returned on or before the due date. No fine.";
            }
        }

        return new FineResult(dueDateStr, daysOver, weeksOver, fine, lostFee, totalFine, isLost, msg);
    }
}