package frontend;

import backend.model.Role;
import backend.model.User;
import backend.repository.RoleRepository;
import backend.repository.UserRepository;
import backend.service.RoleService;
import backend.service.UserService;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class FrmUser extends javax.swing.JPanel {

    private final UserService userService = new UserService(new UserRepository());
    private final RoleService roleService = new RoleService(new RoleRepository());

    private List<User> listUser = new ArrayList<>();
    private List<Role> listRole = new ArrayList<>();
    private String currentPassword = null;

    public FrmUser() {
        initComponents();
        setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 12, 12));

        txtId.setEditable(false);
        txtIdKelas.setEditable(false);
        txtIdTahunAkademik.setEditable(false);

        jLabel6.setVisible(false);
        txtPassword.setVisible(false);

        loadRoleComboBox();
        loadUsers();
    }

    public void loadUsers() {
        loadRoleComboBox();
        cari("");
    }

    private String nullIfBlank(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private UUID parseUuidOrNull(String text) {
        String cleaned = nullIfBlank(text);
        if (cleaned == null) {
            return null;
        }
        return UUID.fromString(cleaned);
    }

    private void loadRoleComboBox() {
        try {
            listRole = roleService.getAllRoles();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement("-- Pilih Role --");
            for (Role r : listRole) {
                model.addElement(r.getName() != null ? r.getName() : "-");
            }
            cmbRole.setModel(model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat daftar role: " + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private UUID getSelectedRoleId() {
        int idx = cmbRole.getSelectedIndex();
        if (idx <= 0 || idx - 1 >= listRole.size()) {
            return null;
        }
        return listRole.get(idx - 1).getId();
    }

    private void selectRoleById(UUID roleId) {
        if (roleId == null) {
            cmbRole.setSelectedIndex(0);
            return;
        }
        for (int i = 0; i < listRole.size(); i++) {
            Role r = listRole.get(i);
            if (roleId.equals(r.getId())) {
                cmbRole.setSelectedIndex(i + 1);
                return;
            }
        }
        cmbRole.setSelectedIndex(0);
    }

    private void kosongkanForm() {
        currentPassword = null;
        txtId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtTelepon.setText("");
        txtNim.setText("");
        cmbRole.setSelectedIndex(0);
        txtIdKelas.setText("");
        lblNamaKelas.setText("Nama Kelas");
        txtIdTahunAkademik.setText("");
        lblNamaTahunAkaemik.setText("Tahun Akademik");
        txtCari.setText("");
        tblUser.clearSelection();
        txtName.requestFocus();
    }

    private void cari(String keyword) {
        try {
            String q = keyword == null ? "" : keyword.trim().toLowerCase();
            List<User> semuaUser = userService.getAllUsers();
            listUser = new ArrayList<>();

            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"ID", "Nama", "Role", "Kelas", "Email", "Telepon", "NIM", "Tahun Akademik"}, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (User u : semuaUser) {
                String idStr = u.getId() != null ? String.valueOf(u.getId()) : "";
                String nama = u.getName() != null ? u.getName() : "";
                String email = u.getEmail() != null ? u.getEmail() : "";
                String telp = u.getTelepon() != null ? u.getTelepon() : "-";
                String nim = u.getNim() != null ? u.getNim() : "-";
                String roleStr = (u.getRoleName() != null && !u.getRoleName().isBlank())
                        ? u.getRoleName()
                        : (u.getRoleId() != null ? String.valueOf(u.getRoleId()) : "-");
                String kelasStr = u.getStudentClassId() != null ? String.valueOf(u.getStudentClassId()) : "-";
                String taStr = u.getAcademicYearId() != null ? String.valueOf(u.getAcademicYearId()) : "-";

                if (q.isEmpty()
                        || nama.toLowerCase().contains(q)
                        || email.toLowerCase().contains(q)
                        || nim.toLowerCase().contains(q)
                        || roleStr.toLowerCase().contains(q)
                        || idStr.toLowerCase().contains(q)) {
                    listUser.add(u);
                    model.addRow(new Object[]{idStr, nama, roleStr, kelasStr, email, telp, nim, taStr});
                }
            }
            tblUser.setModel(model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data user: " + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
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

        txtName = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        btnTambahBaru = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblUser = new javax.swing.JTable();
        txtId = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtTelepon = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtNim = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtIdKelas = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        cmbRole = new javax.swing.JComboBox<>();
        btnCariKelas = new javax.swing.JButton();
        jLabel11 = new javax.swing.JLabel();
        txtIdTahunAkademik = new javax.swing.JTextField();
        btnCariTahunAkademik = new javax.swing.JButton();
        lblNamaKelas = new javax.swing.JLabel();
        lblNamaTahunAkaemik = new javax.swing.JLabel();

        jLabel1.setText("ID");

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        jLabel2.setText("Nama");

        btnTambahBaru.setText("Tambah Baru");
        btnTambahBaru.addActionListener(this::btnTambahBaruActionPerformed);

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        btnCari.setText("Cari");
        btnCari.addActionListener(this::btnCariActionPerformed);

        tblUser.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Nama", "Role", "Kelas", "Email", "Telepon", "NIM", "Tahun Akademik"
            }
        ));
        tblUser.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblUserMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblUser);

        txtId.setEditable(false);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Daftar User");

        jLabel4.setText("Email");

        jLabel5.setText("Telepon");

        jLabel6.setText("Password");

        jLabel7.setText("Role ");

        jLabel8.setText("NIM");

        jLabel9.setText("Student Class");

        txtPassword.setText("jPasswordField1");

        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnCariKelas.setText("Cari");
        btnCariKelas.addActionListener(this::btnCariKelasActionPerformed);

        jLabel11.setText("Academic Year");

        btnCariTahunAkademik.setText("Cari");
        btnCariTahunAkademik.addActionListener(this::btnCariTahunAkademikActionPerformed);

        lblNamaKelas.setText("Nama Kelas");

        lblNamaTahunAkaemik.setText("Tahun Akademik");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(btnTambahBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(btnHapus)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(btnCari, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(btnSimpan))
                            .addGap(256, 256, 256))
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtIdKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(btnCariKelas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtPassword))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(cmbRole, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtNim, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtIdTahunAkademik, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(btnCariTahunAkademik, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(18, 18, 18)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblNamaKelas)
                                .addComponent(lblNamaTahunAkaemik)))
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 775, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel3))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 26, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtTelepon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtNim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtIdKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCariKelas)
                    .addComponent(lblNamaKelas))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtIdTahunAkademik, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCariTahunAkademik)
                    .addComponent(lblNamaTahunAkaemik))
                .addGap(18, 18, 18)
                .addComponent(btnSimpan)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTambahBaru)
                    .addComponent(btnHapus)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari))
                .addGap(14, 14, 14)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String telepon = nullIfBlank(txtTelepon.getText());
        String nim = nullIfBlank(txtNim.getText());
        UUID roleId = getSelectedRoleId();
        UUID studentClassId = parseUuidOrNull(txtIdKelas.getText());
        UUID academicYearId = parseUuidOrNull(txtIdTahunAkademik.getText());

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan Email wajib diisi.");
            return;
        }
        if (roleId == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih Role terlebih dahulu.");
            return;
        }

        String idText = txtId.getText().trim();
        boolean isNew = idText.isEmpty();

        try {
            User user = new User();
            if (!isNew) {
                user.setId(UUID.fromString(idText));
            }
            user.setName(name);
            user.setEmail(email);
            user.setTelepon(telepon);
            user.setNim(nim);
            user.setRoleId(roleId);
            user.setStudentClassId(studentClassId);
            user.setAcademicYearId(academicYearId);

            if (isNew) {
                user.setPassword("12345678");
            } else {
                user.setPassword(currentPassword);
            }

            boolean saved = isNew
                    ? userService.createUser(user)
                    : userService.updateUser(user);

            if (saved) {
                loadUsers();
                kosongkanForm();
            } else {
                JOptionPane.showMessageDialog(this, "Data user gagal disimpan.");
            }
        } catch (SQLException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan user: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnTambahBaruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahBaruActionPerformed
        kosongkanForm();
    }//GEN-LAST:event_btnTambahBaruActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        int row = tblUser.getSelectedRow();
        if (row < 0 || row >= listUser.size()) {
            JOptionPane.showMessageDialog(this, "Pilih data user pada tabel terlebih dahulu.");
            return;
        }

        User user = listUser.get(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus user \"" + user.getName() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            userService.deleteUser(user.getId());
            kosongkanForm();
            loadUsers();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menghapus user: " + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        cari(txtCari.getText());
    }//GEN-LAST:event_btnCariActionPerformed

    private void tblUserMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblUserMouseClicked
        int row = tblUser.getSelectedRow();
        if (row < 0 || row >= listUser.size()) {
            return;
        }

        User user = listUser.get(row);
        currentPassword = user.getPassword();
        txtId.setText(user.getId() != null ? String.valueOf(user.getId()) : "");
        txtName.setText(user.getName() != null ? user.getName() : "");
        txtEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        txtTelepon.setText(user.getTelepon() != null ? user.getTelepon() : "");
        txtNim.setText(user.getNim() != null ? user.getNim() : "");
        selectRoleById(user.getRoleId());

        txtIdKelas.setText(user.getStudentClassId() != null ? String.valueOf(user.getStudentClassId()) : "");
        lblNamaKelas.setText(user.getStudentClassId() != null ? "Kelas terpilih" : "Nama Kelas");

        txtIdTahunAkademik.setText(user.getAcademicYearId() != null ? String.valueOf(user.getAcademicYearId()) : "");
        lblNamaTahunAkaemik.setText(user.getAcademicYearId() != null ? "Tahun terpilih" : "Tahun Akademik");
    }//GEN-LAST:event_tblUserMouseClicked

    private void btnCariKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariKelasActionPerformed
        JOptionPane.showMessageDialog(this, "Hubungkan dengan service/dialog pencarian Student Class.");
    }//GEN-LAST:event_btnCariKelasActionPerformed

    private void btnCariTahunAkademikActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariTahunAkademikActionPerformed
        JOptionPane.showMessageDialog(this, "Hubungkan dengan service/dialog pencarian Academic Year.");
    }//GEN-LAST:event_btnCariTahunAkademikActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnCariKelas;
    private javax.swing.JButton btnCariTahunAkademik;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JButton btnTambahBaru;
    private javax.swing.JComboBox<String> cmbRole;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblNamaKelas;
    private javax.swing.JLabel lblNamaTahunAkaemik;
    private javax.swing.JTable tblUser;
    private javax.swing.JTextField txtCari;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtIdKelas;
    private javax.swing.JTextField txtIdTahunAkademik;
    private javax.swing.JTextField txtName;
    private javax.swing.JTextField txtNim;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtTelepon;
    // End of variables declaration//GEN-END:variables
}
