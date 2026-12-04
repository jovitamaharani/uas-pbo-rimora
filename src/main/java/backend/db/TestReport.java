/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.db;

/**
 *
 * @author Dapaa
 */
import backend.repository.ReportRepository;
import backend.model.Report;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class TestReport {

    public static void main(String[] args) {
        String sql = """
            SELECT id, name, email, role_id
            FROM public.users
            WHERE email = ?
        """;

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "admin@gmail.com");

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("DATA PENGGUNA ADMIN");
                    System.out.println("----------------------------");
                    System.out.println("ID      : " + rs.getString("id"));
                    System.out.println("Nama    : " + rs.getString("name"));
                    System.out.println("Email   : " + rs.getString("email"));
                    System.out.println("Role ID : " + rs.getString("role_id"));
                } else {
                    System.out.println("Akun admin tidak ditemukan!");
                }
            }

        } catch (SQLException e) {
            System.out.println("GAGAL MENGAMBIL DATA USER!");
            e.printStackTrace();
        }
    }
}