import java.util.Scanner;

public class LoanCalculator {

    // Compute monthly payment using amortization formula: M = P[r(1+r)^n] / [(1+r)^n - 1]
    public static double computeMonthlyPayment(double principal, double annualRate, int months) {
        if (annualRate == 0) return principal / months;
        double r = annualRate / 100.0 / 12.0;
        double pow = Math.pow(1 + r, months);
        return principal * (r * pow) / (pow - 1);
    }

    public static double computeTotalPayment(double monthly, int months) {
        return monthly * months;
    }

    public static double computeTotalInterest(double totalPayment, double principal) {
        return totalPayment - principal;
    }

    public static String getLoanType(int months) {
        if (months <= 12)  return "Short-Term (≤1 year)";
        if (months <= 36)  return "Medium-Term (1–3 years)";
        if (months <= 60)  return "Long-Term (3–5 years)";
        return "Extended-Term (>5 years)";
    }

    public static boolean validatePrincipal(double p) { return p > 0; }
    public static boolean validateRate(double r)      { return r >= 0 && r <= 100; }
    public static boolean validateMonths(int m)       { return m >= 1 && m <= 360; }

    public static void displayAmortizationSchedule(double principal, double annualRate, int months) {
        double r       = annualRate / 100.0 / 12.0;
        double monthly = computeMonthlyPayment(principal, annualRate, months);
        double balance = principal;

        System.out.println("\n  ╔══════════════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                     AMORTIZATION SCHEDULE                           ║");
        System.out.println("  ╠══════╦═══════════════╦═══════════════╦═══════════════╦══════════════╣");
        System.out.println("  ║ Mo.  ║    Payment    ║   Principal   ║   Interest    ║    Balance   ║");
        System.out.println("  ╠══════╬═══════════════╬═══════════════╬═══════════════╬══════════════╣");

        int displayRows = Math.min(months, 24); // show up to 24 rows
        for (int i = 1; i <= displayRows; i++) {
            double interest  = balance * r;
            double principal_ = monthly - interest;
            balance -= principal_;
            if (balance < 0) balance = 0;
            System.out.printf("  ║ %-4d ║  ₱%,10.2f ║  ₱%,10.2f ║  ₱%,10.2f ║  ₱%,9.2f ║%n",
                    i, monthly, principal_, interest, balance);
        }
        if (months > 24) {
            System.out.printf("  ║  ... ║ (showing first 24 of %d months)%25s║%n", months, "");
        }
        System.out.println("  ╚══════╩═══════════════╩═══════════════╩═══════════════╩══════════════╝");
    }

    public static void displayLoanSummary(double principal, double annualRate, int months) {
        double monthly      = computeMonthlyPayment(principal, annualRate, months);
        double totalPayment = computeTotalPayment(monthly, months);
        double totalInterest= computeTotalInterest(totalPayment, principal);
        double interestPct  = (totalInterest / principal) * 100;

        System.out.println("\n  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║               💳 LOAN SUMMARY                       ║");
        System.out.println("  ╠══════════════════════════════════════════════════════╣");
        System.out.printf("  ║  Loan Amount      : ₱%,30.2f  ║%n", principal);
        System.out.printf("  ║  Annual Rate      : %29.2f%%  ║%n", annualRate);
        System.out.printf("  ║  Monthly Rate     : %29.4f%%  ║%n", annualRate / 12.0);
        System.out.printf("  ║  Duration         : %-12s (%d months)%6s║%n",
                getLoanType(months), months, "");
        System.out.println("  ╠══════════════════════════════════════════════════════╣");
        System.out.printf("  ║  Monthly Payment  : ₱%,30.2f  ║%n", monthly);
        System.out.printf("  ║  Total Payment    : ₱%,30.2f  ║%n", totalPayment);
        System.out.printf("  ║  Total Interest   : ₱%,30.2f  ║%n", totalInterest);
        System.out.printf("  ║  Interest Ratio   : %29.2f%%  ║%n", interestPct);
        System.out.println("  ╠══════════════════════════════════════════════════════╣");

        // Affordability advice
        if (monthly > principal * 0.3) {
            System.out.println("  ║  ⚠️  HIGH monthly payment relative to loan amount.  ║");
        } else if (annualRate > 15) {
            System.out.println("  ║  ⚠️  Interest rate is above 15%. Consider options.  ║");
        } else {
            System.out.println("  ║  ✅  Loan terms appear manageable.                  ║");
        }
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║         💰 SIMPLE LOAN CALCULATOR             ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.println("║  Formula: M = P[r(1+r)^n] / [(1+r)^n - 1]  ║");
        System.out.println("╚══════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            System.out.println("\n  ── Enter Loan Details ──");

            // Principal
            double principal = 0;
            while (true) {
                System.out.print("  Loan Amount (₱): ");
                try {
                    principal = Double.parseDouble(scanner.nextLine().trim());
                    if (!validatePrincipal(principal)) { System.out.println("  ❌ Amount must be > 0."); continue; }
                    break;
                } catch (NumberFormatException e) { System.out.println("  ❌ Invalid input."); }
            }

            // Annual interest rate
            double rate = 0;
            while (true) {
                System.out.print("  Annual Interest Rate (%): ");
                try {
                    rate = Double.parseDouble(scanner.nextLine().trim());
                    if (!validateRate(rate)) { System.out.println("  ❌ Rate must be 0–100."); continue; }
                    break;
                } catch (NumberFormatException e) { System.out.println("  ❌ Invalid input."); }
            }

            // Duration
            int months = 0;
            while (true) {
                System.out.print("  Loan Duration (months, 1–360): ");
                try {
                    months = Integer.parseInt(scanner.nextLine().trim());
                    if (!validateMonths(months)) { System.out.println("  ❌ Must be 1–360 months."); continue; }
                    break;
                } catch (NumberFormatException e) { System.out.println("  ❌ Invalid input."); }
            }

            displayLoanSummary(principal, rate, months);

            System.out.print("\n  View amortization schedule? (yes/no): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("yes")) {
                displayAmortizationSchedule(principal, rate, months);
            }

            System.out.print("\n  Calculate another loan? (yes/no): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("no")) {
                running = false;
                System.out.println("\n  Borrow wisely! 💡");
            }
        }
        scanner.close();
    }
}