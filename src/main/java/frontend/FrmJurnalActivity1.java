/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package frontend;

/**
 *
 * @author Dapaa
 */
import backend.repository.ReportRepository;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import backend.model.ScheduleOption;
import backend.model.Report;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

  

    public class FrmJurnalActivity1 extends javax.swing.JPanel {

        private List<ScheduleOption> daftarJadwal = new ArrayList<>();
        private List<Report> daftarReportTampil = new ArrayList<>();

        /**
         * Creates new form FrmJurnalActivity1
         */
        public FrmJurnalActivity1() {
            initComponents();

            btnTambahBaru.addActionListener(e -> tambahBaru());
            btnHapus.addActionListener(e -> hapusJurnal());
            btnCari.addActionListener(e -> cariJurnal());

            aturComboBox();
            loadJenisAktivitas();
            loadJadwal();
            loadDataJurnal();
        }

        private void aturComboBox() {
            cmbMode.removeAllItems();
            cmbMode.addItem("offline");
            cmbMode.addItem("online");
            cmbMode.addItem("hybrid");

            cmbKehadiranDosen.removeAllItems();
            cmbKehadiranDosen.addItem("hadir");
            cmbKehadiranDosen.addItem("izin");
            cmbKehadiranDosen.addItem("tidak hadir");
        }

        private void loadJenisAktivitas() {
            ReportRepository repository = new ReportRepository();

            try {
                cmbJenisAktivitas.removeAllItems();

                for (String jenis : repository.findAllActivityTypes()) {
                    cmbJenisAktivitas.addItem(jenis);
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal mengambil jenis aktivitas: " + e.getMessage(),
                        "Kesalahan Database",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }

        private void tambahBaru() {
            txtTanggalLaporan.setText("");
            txtDeskripsi.setText("");
            txtDosenMasuk.setText("");
            txtDosenKeluar.setText("");
            txtMahasiswaKeluar.setText("");
            txtJumlahMahasiswa.setText("");

            if (cmbJadwal.getItemCount() > 0) {
                cmbJadwal.setSelectedIndex(0);
            }

            if (cmbJenisAktivitas.getItemCount() > 0) {
                cmbJenisAktivitas.setSelectedIndex(0);
            }

            cmbMode.setSelectedIndex(0);
            cmbKehadiranDosen.setSelectedIndex(0);

            txtTanggalLaporan.requestFocus();

            JOptionPane.showMessageDialog(
                    this,
                    "Form berhasil dikosongkan. Silakan isi jurnal baru."
            );
        }

        private void hapusJurnal() {
            int selectedRow = jTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Pilih jurnal yang ingin dihapus terlebih dahulu.");
                return;
            }

            int modelRow = jTable.convertRowIndexToModel(selectedRow);

            Report report = daftarReportTampil.get(modelRow);

            int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Yakin ingin menghapus jurnal "
                    + report.getCourse() + " tanggal "
                    + report.getReportDate() + "?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            try {
                ReportRepository repository = new ReportRepository();

                boolean berhasil = repository.deleteReport(report.getId());

                if (berhasil) {
                    JOptionPane.showMessageDialog(this,
                            "Jurnal berhasil dihapus!");

                    txtCari.setText("");
                    loadDataJurnal();

                } else {
                    JOptionPane.showMessageDialog(this,
                            "Data jurnal tidak ditemukan.");
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus jurnal: " + e.getMessage(),
                        "Kesalahan Database",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        private void loadJadwal() {
            ReportRepository repository = new ReportRepository();

            try {
                daftarJadwal = repository.findAllSchedules();

                cmbJadwal.removeAllItems();

                for (ScheduleOption jadwal : daftarJadwal) {
                    cmbJadwal.addItem(jadwal.toString());
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal mengambil data jadwal: " + e.getMessage(),
                        "Kesalahan Database",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        private void loadDataJurnal() {
            ReportRepository repository = new ReportRepository();

            try {
                daftarReportTampil = repository.findAllReports();
                tampilkanDataJurnal();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal mengambil data jurnal: " + e.getMessage(),
                        "Kesalahan Database",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        private void tampilkanDataJurnal() {
            DefaultTableModel model
                    = (DefaultTableModel) jTable.getModel();

            model.setRowCount(0);

            for (Report report : daftarReportTampil) {
                model.addRow(new Object[]{
                    report.getReportDate(),
                    report.getCourse(),
                    report.getLecturer(),
                    report.getActivityType(),
                    report.getMode(),
                    report.getLecturerAttendance(),
                    report.getStudentAttendance(),
                    report.getDescription()
                });
            }
        }

        private void cariJurnal() {
            ReportRepository repository = new ReportRepository();

            try {
                daftarReportTampil
                        = repository.searchReports(txtCari.getText().trim());

                tampilkanDataJurnal();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal mencari jurnal: " + e.getMessage(),
                        "Kesalahan Database",
                        JOptionPane.ERROR_MESSAGE);
            }
        }

        /**
         * This method is called from within the constructor to initialize the
         * form. WARNING: Do NOT modify this code. The content of this method is
         * always regenerated by the Form Editor.
         */
        @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlJurnal = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        txtTanggalLaporan = new javax.swing.JTextField();
        cmbJenisAktivitas = new javax.swing.JComboBox<>();
        txtDosenKeluar = new javax.swing.JTextField();
        txtDosenMasuk = new javax.swing.JTextField();
        cmbJadwal = new javax.swing.JComboBox<>();
        cmbMode = new javax.swing.JComboBox<>();
        lblTanggalLaporan = new javax.swing.JLabel();
        lblMode = new javax.swing.JLabel();
        lblJadwal = new javax.swing.JLabel();
        lblJenisAktivitas = new javax.swing.JLabel();
        lblDeskripsi = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtDeskripsi = new javax.swing.JTextArea();
        lblWaktuAktivitas = new javax.swing.JLabel();
        lblDosenMasuk = new javax.swing.JLabel();
        lblDosenKeluar = new javax.swing.JLabel();
        lblMahasiswaKeluar = new javax.swing.JLabel();
        txtMahasiswaKeluar = new javax.swing.JTextField();
        btnSimpan = new javax.swing.JButton();
        btnTambahBaru = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        lblJumlahMahasiswa = new javax.swing.JLabel();
        txtJumlahMahasiswa = new javax.swing.JTextField();
        lblKehadiranDosen = new javax.swing.JLabel();
        cmbKehadiranDosen = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable = new javax.swing.JTable();

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTitle.setText("JURNAL ACTIVITY CONTROL");

        txtTanggalLaporan.addActionListener(this::txtTanggalLaporanActionPerformed);

        cmbJenisAktivitas.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtDosenMasuk.addActionListener(this::txtDosenMasukActionPerformed);

        cmbJadwal.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbJadwal.addActionListener(this::cmbJadwalActionPerformed);

        cmbMode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblTanggalLaporan.setText("Tanggal Laporan");

        lblMode.setText("Mode");

        lblJadwal.setText("Jadwal");

        lblJenisAktivitas.setText("Jenis Aktivitas");

        lblDeskripsi.setText("Deskripsi");

        txtDeskripsi.setColumns(20);
        txtDeskripsi.setRows(5);
        jScrollPane1.setViewportView(txtDeskripsi);

        lblWaktuAktivitas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblWaktuAktivitas.setText("Waktu Aktivitas");

        lblDosenMasuk.setText("Dosen Masuk");

        lblDosenKeluar.setText("Dosen Keluar");

        lblMahasiswaKeluar.setText("Mahasiswa Keluar");

        txtMahasiswaKeluar.addActionListener(this::txtMahasiswaKeluarActionPerformed);

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnTambahBaru.setText("Tambah Baru");

        btnHapus.setText("Hapus");

        txtCari.addActionListener(this::txtCariActionPerformed);

        btnCari.setText("Cari");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("Data Jurnal Aktivitas");

        lblJumlahMahasiswa.setText("Jumlah Mahasiswa Hadir");

        txtJumlahMahasiswa.addActionListener(this::txtJumlahMahasiswaActionPerformed);

        lblKehadiranDosen.setText("Kehadiran Dosen");

        cmbKehadiranDosen.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Tanggal", "Mata Kuliah", "Dosen", "Aktivitas", "Mode", "Kehadiran Dosen", "Jumlah Mahasiswa", "Deskripsi"
            }
        ));
        jTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTableMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(jTable);

        javax.swing.GroupLayout pnlJurnalLayout = new javax.swing.GroupLayout(pnlJurnal);
        pnlJurnal.setLayout(pnlJurnalLayout);
        pnlJurnalLayout.setHorizontalGroup(
            pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlJurnalLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlJurnalLayout.createSequentialGroup()
                        .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(pnlJurnalLayout.createSequentialGroup()
                                .addComponent(txtMahasiswaKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtJumlahMahasiswa))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(pnlJurnalLayout.createSequentialGroup()
                                    .addComponent(lblTanggalLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(80, 80, 80)
                                    .addComponent(lblJenisAktivitas, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(lblDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblWaktuAktivitas, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(pnlJurnalLayout.createSequentialGroup()
                                    .addComponent(lblDosenMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(109, 109, 109)
                                    .addComponent(lblDosenKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(lblMahasiswaKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(pnlJurnalLayout.createSequentialGroup()
                                    .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(lblJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cmbJadwal, 0, 171, Short.MAX_VALUE)
                                        .addComponent(txtTanggalLaporan))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(cmbMode, 0, 211, Short.MAX_VALUE)
                                        .addComponent(lblMode, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cmbJenisAktivitas, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlJurnalLayout.createSequentialGroup()
                                .addComponent(txtDosenMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtDosenKeluar, javax.swing.GroupLayout.DEFAULT_SIZE, 212, Short.MAX_VALUE)
                                    .addGroup(pnlJurnalLayout.createSequentialGroup()
                                        .addComponent(lblJumlahMahasiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE)))))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlJurnalLayout.createSequentialGroup()
                        .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 735, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblKehadiranDosen, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbKehadiranDosen, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlJurnalLayout.createSequentialGroup()
                                .addComponent(btnSimpan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnTambahBaru)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnHapus))
                            .addGroup(pnlJurnalLayout.createSequentialGroup()
                                .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 294, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnCari)))
                        .addGap(0, 1511, Short.MAX_VALUE))))
        );
        pnlJurnalLayout.setVerticalGroup(
            pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlJurnalLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblJadwal)
                    .addComponent(lblMode))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbJadwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbMode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTanggalLaporan)
                    .addComponent(lblJenisAktivitas))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTanggalLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbJenisAktivitas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDeskripsi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblWaktuAktivitas)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDosenMasuk)
                    .addComponent(lblDosenKeluar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtDosenMasuk, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtDosenKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMahasiswaKeluar)
                    .addComponent(lblJumlahMahasiswa))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMahasiswaKeluar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtJumlahMahasiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblKehadiranDosen)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbKehadiranDosen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnTambahBaru)
                    .addComponent(btnHapus))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlJurnalLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 570, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 11, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlJurnal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlJurnal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtTanggalLaporanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTanggalLaporanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTanggalLaporanActionPerformed

    private void txtDosenMasukActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDosenMasukActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDosenMasukActionPerformed

    private void cmbJadwalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbJadwalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbJadwalActionPerformed

    private void txtMahasiswaKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMahasiswaKeluarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMahasiswaKeluarActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        try {
            int indexJadwal = cmbJadwal.getSelectedIndex();

            if (indexJadwal < 0) {
                JOptionPane.showMessageDialog(this, "Pilih jadwal terlebih dahulu!");
                return;
            }

            String tanggal = txtTanggalLaporan.getText().trim();

            if (tanggal.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tanggal laporan harus diisi!");
                return;
            }

            LocalDate reportDate = LocalDate.parse(tanggal);

            String aktivitas = (String) cmbJenisAktivitas.getSelectedItem();
            String mode = (String) cmbMode.getSelectedItem();
            String kehadiranDosen = (String) cmbKehadiranDosen.getSelectedItem();

            String deskripsi = txtDeskripsi.getText().trim();

            LocalTime dosenMasuk = txtDosenMasuk.getText().trim().isEmpty()
                    ? null : LocalTime.parse(txtDosenMasuk.getText().trim());

            LocalTime dosenKeluar = txtDosenKeluar.getText().trim().isEmpty()
                    ? null : LocalTime.parse(txtDosenKeluar.getText().trim());

            LocalTime mahasiswaKeluar = txtMahasiswaKeluar.getText().trim().isEmpty()
                    ? null : LocalTime.parse(txtMahasiswaKeluar.getText().trim());

            Integer jumlahMahasiswa = txtJumlahMahasiswa.getText().trim().isEmpty()
                    ? null : Integer.parseInt(txtJumlahMahasiswa.getText().trim());

            ScheduleOption jadwal = daftarJadwal.get(indexJadwal);

            ReportRepository repository = new ReportRepository();

            repository.insertReport(
                    jadwal.getId(),
                    aktivitas,
                    mode,
                    deskripsi,
                    reportDate,
                    dosenMasuk,
                    dosenKeluar,
                    mahasiswaKeluar,
                    jumlahMahasiswa,
                    kehadiranDosen
            );

            JOptionPane.showMessageDialog(this, "Jurnal berhasil disimpan!");

            loadDataJurnal();

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Format tanggal harus yyyy-MM-dd dan waktu harus HH:mm.",
                    "Format Tidak Sesuai",
                    JOptionPane.WARNING_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah mahasiswa harus berupa angka.",
                    "Format Tidak Sesuai",
                    JOptionPane.WARNING_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan jurnal: " + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void txtCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCariActionPerformed

    private void txtJumlahMahasiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtJumlahMahasiswaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtJumlahMahasiswaActionPerformed

    private void jTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTableMouseClicked
        int selectedRow = jTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int modelRow = jTable.convertRowIndexToModel(selectedRow);

        Report report = daftarReportTampil.get(modelRow);

        // Mengisi tanggal
        txtTanggalLaporan.setText(
                report.getReportDate() == null
                ? "" : report.getReportDate().toString()
        );

        // Mengisi jenis aktivitas
        cmbJenisAktivitas.setSelectedItem(report.getActivityType());

        // Mengisi mode
        cmbMode.setSelectedItem(report.getMode());

        // Mengisi deskripsi
        txtDeskripsi.setText(report.getDescription());

        // Mengisi waktu aktivitas
        txtDosenMasuk.setText(
                report.getLecturerEnter() == null
                ? "" : report.getLecturerEnter().toString()
        );

        txtDosenKeluar.setText(
                report.getLecturerLeave() == null
                ? "" : report.getLecturerLeave().toString()
        );

        txtMahasiswaKeluar.setText(
                report.getStudentLeaving() == null
                ? "" : report.getStudentLeaving().toString()
        );

        // Mengisi jumlah mahasiswa
        txtJumlahMahasiswa.setText(
                report.getStudentAttendance() == null
                ? "" : report.getStudentAttendance().toString()
        );

        // Mengisi kehadiran dosen
        cmbKehadiranDosen.setSelectedItem(
                report.getLecturerAttendance()
        );

        // Memilih jadwal yang sesuai
        for (int i = 0; i < daftarJadwal.size(); i++) {
            if (daftarJadwal.get(i).getId()
                    .equals(report.getScheduleId())) {

                cmbJadwal.setSelectedIndex(i);
                break;
            }
        }
    }//GEN-LAST:event_jTableMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambahBaru;
    private javax.swing.JComboBox<String> cmbJadwal;
    private javax.swing.JComboBox<String> cmbJenisAktivitas;
    private javax.swing.JComboBox<String> cmbKehadiranDosen;
    private javax.swing.JComboBox<String> cmbMode;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblDosenKeluar;
    private javax.swing.JLabel lblDosenMasuk;
    private javax.swing.JLabel lblJadwal;
    private javax.swing.JLabel lblJenisAktivitas;
    private javax.swing.JLabel lblJumlahMahasiswa;
    private javax.swing.JLabel lblKehadiranDosen;
    private javax.swing.JLabel lblMahasiswaKeluar;
    private javax.swing.JLabel lblMode;
    private javax.swing.JLabel lblTanggalLaporan;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblWaktuAktivitas;
    private javax.swing.JPanel pnlJurnal;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextArea txtDeskripsi;
    private javax.swing.JTextField txtDosenKeluar;
    private javax.swing.JTextField txtDosenMasuk;
    private javax.swing.JTextField txtJumlahMahasiswa;
    private javax.swing.JTextField txtMahasiswaKeluar;
    private javax.swing.JTextField txtTanggalLaporan;
    // End of variables declaration//GEN-END:variables
}
