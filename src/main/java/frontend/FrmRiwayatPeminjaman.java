/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package frontend;

import backend.model.OccupancyLog;
import backend.repository.OccupancyLogRepository;
import backend.repository.OccupancyLogRepository.ComboOption;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author HP OMNIBOOK
 */
public class FrmRiwayatPeminjaman extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmRiwayatPeminjaman.class.getName());
    private static final DateTimeFormatter INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter INPUT_SEC_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OccupancyLogRepository repository = new OccupancyLogRepository();
    private List<OccupancyLog> listLog = new ArrayList<>();

    /**
     * Creates new form FrmRiwayatPeminjaman
     */
    public FrmRiwayatPeminjaman() {
        initComponents();
        tampilkanCombo();
        tampilkanData();
        kosongkanForm();
    }

    public void tampilkanCombo() {
        try {
            isiCombo(cmbRoom, repository.findRoomOptions());
            isiCombo(cmbUser, repository.findUserOptions());
            isiCombo(cmbSchedule, repository.findScheduleOptions());
            isiCombo(cmbBooking, repository.findBookingOptions());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pilihan data: " + e.getMessage());
        }
    }

    private void isiCombo(JComboBox combo, List<ComboOption> options) {
        DefaultComboBoxModel<ComboOption> model = new DefaultComboBoxModel<>();
        for (ComboOption opt : options) {
            model.addElement(opt);
        }
        combo.setModel(model);
    }

    private void pilihComboById(JComboBox combo, UUID targetId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboOption opt = (ComboOption) combo.getItemAt(i);
            if (targetId == null && opt.getId() == null) {
                combo.setSelectedIndex(i);
                return;
            }
            if (targetId != null && targetId.equals(opt.getId())) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    public void kosongkanForm() {
        txtId.setText("");
        if (cmbRoom.getItemCount() > 0) {
            cmbRoom.setSelectedIndex(0);
        }
        if (cmbUser.getItemCount() > 0) {
            cmbUser.setSelectedIndex(0);
        }
        if (cmbSchedule.getItemCount() > 0) {
            cmbSchedule.setSelectedIndex(0);
        }
        if (cmbBooking.getItemCount() > 0) {
            cmbBooking.setSelectedIndex(0);
        }
        txtStartTime.setText(LocalDateTime.now().format(INPUT_FMT));
        txtEndTime.setText("");
        txtCreatedAt.setText("");
    }

    public void tampilkanData() {
        String[] kolom = {"Waktu Pengajuan", "Ruang", "Peminjam", "Detail Peminjaman", "Status"};
        DefaultTableModel model = new DefaultTableModel(new Object[][]{}, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            listLog = repository.findAll();
            Object[] rowData = new Object[5];
            for (OccupancyLog log : listLog) {
                rowData[0] = log.getWaktuPengajuan();
                rowData[1] = log.getRoomName();
                rowData[2] = log.getPeminjam();
                rowData[3] = log.getDetailPeminjaman();
                rowData[4] = log.getStatusDisplay();
                model.addRow(rowData);
            }
            tblRiwayat.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat: " + e.getMessage());
        }
    }

    public void cari(String keyword) {
        String[] kolom = {"Waktu Pengajuan", "Ruang", "Peminjam", "Detail Peminjaman", "Status"};
        DefaultTableModel model = new DefaultTableModel(new Object[][]{}, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            listLog = repository.search(keyword);
            Object[] rowData = new Object[5];
            for (OccupancyLog log : listLog) {
                rowData[0] = log.getWaktuPengajuan();
                rowData[1] = log.getRoomName();
                rowData[2] = log.getPeminjam();
                rowData[3] = log.getDetailPeminjaman();
                rowData[4] = log.getStatusDisplay();
                model.addRow(rowData);
            }
            tblRiwayat.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencari riwayat: " + e.getMessage());
        }
    }

    private LocalDateTime parseDateTime(String text) {
        String trimmed = text.trim();
        try {
            return LocalDateTime.parse(trimmed, INPUT_FMT);
        } catch (DateTimeParseException ignored) {
            return LocalDateTime.parse(trimmed, INPUT_SEC_FMT);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtId = new javax.swing.JTextField();
        cmbRoom = new javax.swing.JComboBox();
        cmbUser = new javax.swing.JComboBox();
        cmbSchedule = new javax.swing.JComboBox();
        cmbBooking = new javax.swing.JComboBox();
        txtStartTime = new javax.swing.JTextField();
        txtEndTime = new javax.swing.JTextField();
        txtCreatedAt = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        btnTambahBaru = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("ID");

        jLabel2.setText("Ruang");

        jLabel3.setText("Peminjam");

        jLabel4.setText("Jadwal");

        jLabel5.setText("Booking");

        jLabel6.setText("Waktu Mulai");

        jLabel7.setText("Waktu Selesai");

        jLabel8.setText("Created At");

        txtId.setEditable(false);

        txtCreatedAt.setEditable(false);

        jLabel9.setText("Format: yyyy-MM-dd HH:mm");

        jLabel10.setText("Format: yyyy-MM-dd HH:mm");

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnTambahBaru.setText("Tambah Baru");
        btnTambahBaru.addActionListener(this::btnTambahBaruActionPerformed);

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        btnCari.setText("Cari");
        btnCari.addActionListener(this::btnCariActionPerformed);

        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Waktu Pengajuan", "Ruang", "Peminjam", "Detail Peminjaman", "Status"
            }
        ));
        tblRiwayat.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblRiwayatMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblRiwayat);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 620, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTambahBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnHapus)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnSimpan)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbRoom, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbUser, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbSchedule, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cmbBooking, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtStartTime))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtEndTime))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txtCreatedAt)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel9)
                            .addComponent(jLabel10))))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbSchedule, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbBooking, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtStartTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtEndTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtCreatedAt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addComponent(btnSimpan)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambahBaru)
                    .addComponent(btnHapus)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari))
                .addGap(14, 14, 14)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        ComboOption roomOpt = (ComboOption) cmbRoom.getSelectedItem();
        ComboOption userOpt = (ComboOption) cmbUser.getSelectedItem();
        ComboOption scheduleOpt = (ComboOption) cmbSchedule.getSelectedItem();
        ComboOption bookingOpt = (ComboOption) cmbBooking.getSelectedItem();

        if (roomOpt == null || roomOpt.getId() == null) {
            JOptionPane.showMessageDialog(this, "Ruang wajib dipilih.");
            return;
        }
        if (userOpt == null || userOpt.getId() == null) {
            JOptionPane.showMessageDialog(this, "Peminjam wajib dipilih.");
            return;
        }
        if (txtStartTime.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Waktu Mulai wajib diisi.");
            return;
        }

        LocalDateTime startTime;
        LocalDateTime endTime = null;
        try {
            startTime = parseDateTime(txtStartTime.getText());
            if (!txtEndTime.getText().trim().isEmpty()) {
                endTime = parseDateTime(txtEndTime.getText());
            }
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format waktu harus yyyy-MM-dd HH:mm");
            return;
        }

        OccupancyLog log = new OccupancyLog();
        String idText = txtId.getText().trim();
        boolean isNew = idText.isEmpty();
        if (!isNew) {
            log.setId(UUID.fromString(idText));
        }

        log.setRoomId(roomOpt.getId());
        log.setUserId(userOpt.getId());
        log.setScheduleId(scheduleOpt != null ? scheduleOpt.getId() : null);
        log.setBookingId(bookingOpt != null ? bookingOpt.getId() : null);
        log.setStartTime(startTime);
        log.setEndTime(endTime);

        try {
            boolean success = isNew ? repository.insert(log) : repository.update(log);
            if (success) {
                tampilkanData();
                kosongkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data gagal disimpan.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error database: " + e.getMessage());
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnTambahBaruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahBaruActionPerformed
        kosongkanForm();
    }//GEN-LAST:event_btnTambahBaruActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        int row = tblRiwayat.getSelectedRow();
        if (row < 0 || row >= listLog.size()) {
            JOptionPane.showMessageDialog(this, "Pilih data pada tabel terlebih dahulu.");
            return;
        }

        OccupancyLog log = listLog.get(row);
        try {
            repository.delete(log.getId());
            kosongkanForm();
            tampilkanData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data: " + e.getMessage());
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        cari(txtCari.getText());
    }//GEN-LAST:event_btnCariActionPerformed

    private void tblRiwayatMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblRiwayatMouseClicked
        int row = tblRiwayat.getSelectedRow();
        if (row < 0 || row >= listLog.size()) {
            return;
        }

        OccupancyLog log = listLog.get(row);
        txtId.setText(log.getId() != null ? log.getId().toString() : "");
        pilihComboById(cmbRoom, log.getRoomId());
        pilihComboById(cmbUser, log.getUserId());
        pilihComboById(cmbSchedule, log.getScheduleId());
        pilihComboById(cmbBooking, log.getBookingId());
        txtStartTime.setText(log.getStartTime() != null ? log.getStartTime().format(INPUT_FMT) : "");
        txtEndTime.setText(log.getEndTime() != null ? log.getEndTime().format(INPUT_FMT) : "");
        txtCreatedAt.setText(log.getCreatedAt() != null ? log.getCreatedAt().format(INPUT_SEC_FMT) : "");
    }//GEN-LAST:event_tblRiwayatMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmRiwayatPeminjaman().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambahBaru;
    private javax.swing.JComboBox cmbBooking;
    private javax.swing.JComboBox cmbRoom;
    private javax.swing.JComboBox cmbSchedule;
    private javax.swing.JComboBox cmbUser;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblRiwayat;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtCreatedAt;
    private javax.swing.JTextField txtEndTime;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtStartTime;
    // End of variables declaration//GEN-END:variables
}
