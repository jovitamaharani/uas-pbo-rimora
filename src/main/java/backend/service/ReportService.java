/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.service;

/**
 *
 * @author Dapaa
 */
import backend.repository.ReportRepository;
import java.sql.SQLException;
import java.time.YearMonth;

public class ReportService {

    private final ReportRepository reportRepository;

    public ReportService() {
        this.reportRepository = new ReportRepository();
    }

    // Menampung hasil ringkasan booking bulanan
    public static class MonthlySummary {

        private final YearMonth previousMonth;
        private final YearMonth currentMonth;
        private final YearMonth nextMonth;

        private final int previousTotal;
        private final int currentTotal;
        private final int nextTotal;

        private final String currentStatus;
        private final String nextStatus;

        public MonthlySummary(
                YearMonth previousMonth,
                YearMonth currentMonth,
                YearMonth nextMonth,
                int previousTotal,
                int currentTotal,
                int nextTotal,
                String currentStatus,
                String nextStatus) {

            this.previousMonth = previousMonth;
            this.currentMonth = currentMonth;
            this.nextMonth = nextMonth;
            this.previousTotal = previousTotal;
            this.currentTotal = currentTotal;
            this.nextTotal = nextTotal;
            this.currentStatus = currentStatus;
            this.nextStatus = nextStatus;
        }

        public YearMonth getPreviousMonth() {
            return previousMonth;
        }

        public YearMonth getCurrentMonth() {
            return currentMonth;
        }

        public YearMonth getNextMonth() {
            return nextMonth;
        }

        public int getPreviousTotal() {
            return previousTotal;
        }

        public int getCurrentTotal() {
            return currentTotal;
        }

        public int getNextTotal() {
            return nextTotal;
        }

        public String getCurrentStatus() {
            return currentStatus;
        }

        public String getNextStatus() {
            return nextStatus;
        }
    }

    // Mengambil ringkasan tiga bulan
    public MonthlySummary getMonthlySummary()
            throws SQLException {

        YearMonth current = YearMonth.now();

        YearMonth previous = current.minusMonths(1);
        YearMonth next = current.plusMonths(1);

        int previousTotal =
                reportRepository.countBookingsByMonth(previous);

        int currentTotal =
                reportRepository.countBookingsByMonth(current);

        int nextTotal =
                reportRepository.countBookingsByMonth(next);

        String currentStatus =
                determineStatus(currentTotal, previousTotal);

        String nextStatus =
                determineStatus(nextTotal, currentTotal);

        return new MonthlySummary(
                previous,
                current,
                next,
                previousTotal,
                currentTotal,
                nextTotal,
                currentStatus,
                nextStatus
        );
    }

    // Menentukan status perbandingan jumlah booking
    private String determineStatus(int current, int previous) {

        if (current > previous) {
            return "NAIK";
        }

        if (current < previous) {
            return "TURUN";
        }

        return "STABIL";
    }
}