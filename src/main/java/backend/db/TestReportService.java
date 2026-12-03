/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.db;

/**
 *
 * @author Dapaa
 */
import backend.service.ReportService;
import backend.service.ReportService.MonthlySummary;
import java.sql.SQLException;

public class TestReportService {

    public static void main(String[] args) {

        ReportService service = new ReportService();

        try {
            MonthlySummary summary = service.getMonthlySummary();

            System.out.println("===== RINGKASAN BOOKING BULANAN =====");

            System.out.println(
                    "Bulan Sebelumnya : " + summary.getPreviousMonth()
                    + " | Total: " + summary.getPreviousTotal()
            );

            System.out.println(
                    "Bulan Sekarang   : " + summary.getCurrentMonth()
                    + " | Total: " + summary.getCurrentTotal()
            );

            System.out.println(
                    "Bulan Berikutnya : " + summary.getNextMonth()
                    + " | Total: " + summary.getNextTotal()
            );

            System.out.println("-------------------------------------");
            System.out.println("Status Bulan Sekarang : "
                    + summary.getCurrentStatus());

            System.out.println("Status Bulan Berikutnya: "
                    + summary.getNextStatus());

        } catch (SQLException e) {
            System.out.println("GAGAL MENGAMBIL RINGKASAN BOOKING!");
            e.printStackTrace();
        }
    }
}