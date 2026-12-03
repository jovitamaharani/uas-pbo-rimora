/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package frontend;

import backend.model.Schedules;
import backend.repository.SchedulesRepository;
import backend.repository.SchedulesRepository.ComboOption;
import backend.repository.SchedulesRepository.TimeSlotOption;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author ahmad
 */
public class FrmJadwal extends javax.swing.JPanel {

    private static final LocalDate DEFAULT_DATE = LocalDate.of(1970, 1, 1);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] DAYS = {"Senin", "Selasa", "Rabu", "Kamis", "Jumat"};
    private static final String[] SEMESTERS = {"Ganjil", "Genap"};

    private final SchedulesRepository repository = new SchedulesRepository();
    private List<Schedules> listSchedule = new ArrayList<>();
    private final Map<UUID, String> roomNames = new HashMap<>();
    private final Map<UUID, String> classNames = new HashMap<>();
    private final Map<UUID, String> lecturerNames = new HashMap<>();
    private final Map<UUID, String> courseNames = new HashMap<>();
    private final Map<LocalTime, String> startSlotLabels = new HashMap<>();
    private final Map<LocalTime, String> endSlotLabels = new HashMap<>();

    /**
     * Creates new form FrmJadwal
     */
    public FrmJadwal() {
        initComponents();
        txtId.setEditable(false);
        jTable2.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                jTable2MouseClicked(evt);
            }
        });
        tampilkanCombo();
        tampilkanData();
        kosongkanForm();
    }

    public void tampilkanCombo() {
        cmbDay.setModel(new DefaultComboBoxModel<>(DAYS));
        cmbSemester.setModel(new DefaultComboBoxModel<>(SEMESTERS));

        try {
            isiCombo(cmbRoom, repository.findRoomOptions(), roomNames);
            isiCombo(cmbStuClass, repository.findStudentClassOptions(), classNames);
            isiCombo(cmbLecturer, repository.findLecturerOptions(), lecturerNames);
            isiCombo(cmbCourse, repository.findCourseOptions(), courseNames);
            isiTimeSlotCombo(cmbStartSlot, repository.findTimeSlotOptions(true), startSlotLabels);
            isiTimeSlotCombo(cmbEndSlot, repository.findTimeSlotOptions(false), endSlotLabels);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pilihan data: " + e.getMessage());
        }
    }

    private void isiTimeSlotCombo(JComboBox<Object> combo, List<TimeSlotOption> options, Map<LocalTime, String> labelMap) {
        DefaultComboBoxModel<Object> model = new DefaultComboBoxModel<>();
        labelMap.clear();
        for (TimeSlotOption opt : options) {
            model.addElement(opt);
            if (opt.getTime() != null) {
                labelMap.put(opt.getTime(), opt.toString());
            }
        }
        combo.setModel(model);
    }

    private void pilihTimeSlotByTime(JComboBox<Object> combo, LocalTime targetTime) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object item = combo.getItemAt(i);
            if (item instanceof TimeSlotOption opt && targetTime != null && targetTime.equals(opt.getTime())) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    private LocalTime getSelectedSlotTime(JComboBox<Object> combo) {
        Object selected = combo.getSelectedItem();
        if (selected instanceof TimeSlotOption opt) {
            return opt.getTime();
        }
        return null;
    }

    private void isiCombo(JComboBox<Object> combo, List<ComboOption> options, Map<UUID, String> nameMap) {
        DefaultComboBoxModel<Object> model = new DefaultComboBoxModel<>();
        nameMap.clear();
        for (ComboOption opt : options) {
            model.addElement(opt);
            if (opt.getId() != null) {
                nameMap.put(opt.getId(), opt.getLabel());
            }
        }
        combo.setModel(model);
    }

    private void pilihComboById(JComboBox<Object> combo, UUID targetId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object item = combo.getItemAt(i);
            if (item instanceof ComboOption opt && targetId != null && targetId.equals(opt.getId())) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    private UUID getSelectedComboId(JComboBox<Object> combo) {
        Object selected = combo.getSelectedItem();
        if (selected instanceof ComboOption opt) {
            return opt.getId();
        }
        return null;
    }

    public void kosongkanForm() {
        txtId.setText("");
        if (cmbRoom.getItemCount() > 0) {
            cmbRoom.setSelectedIndex(0);
        }
        if (cmbStuClass.getItemCount() > 0) {
            cmbStuClass.setSelectedIndex(0);
        }
        if (cmbLecturer.getItemCount() > 0) {
            cmbLecturer.setSelectedIndex(0);
        }
        if (cmbCourse.getItemCount() > 0) {
            cmbCourse.setSelectedIndex(0);
        }
        if (cmbDay.getItemCount() > 0) {
            cmbDay.setSelectedIndex(0);
        }
        if (cmbSemester.getItemCount() > 0) {
            cmbSemester.setSelectedIndex(0);
        }
        if (cmbStartSlot.getItemCount() > 0) {
            cmbStartSlot.setSelectedIndex(0);
        }
        if (cmbEndSlot.getItemCount() > 0) {
            cmbEndSlot.setSelectedIndex(0);
        }
    }

    public void tampilkanData() {
        try {
            isiTabel(repository.findAll());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data jadwal: " + e.getMessage());
        }
    }

    public void cari(String keyword) {
        try {
            isiTabel(repository.search(keyword));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencari data jadwal: " + e.getMessage());
        }
    }

    private void isiTabel(List<Schedules> data) {
        String[] kolom = {"UUID", "Ruangan", "Kelas", "Dosen", "Matkul", "Hari", "Jam Mulai", "Jam Selesai", "Semester"};
        DefaultTableModel model = new DefaultTableModel(new Object[][]{}, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        listSchedule = data;
        for (Schedules s : listSchedule) {
            Object[] rowData = new Object[9];
            rowData[0] = s.getId();
            rowData[1] = roomNames.getOrDefault(s.getRoom_id(), "-");
            rowData[2] = classNames.getOrDefault(s.getStudent_class_id(), "-");
            rowData[3] = lecturerNames.getOrDefault(s.getLecturer_id(), "-");
            rowData[4] = courseNames.getOrDefault(s.getCourse_id(), "-");
            rowData[5] = formatHari(s.getDays_of_week());
            LocalTime st = s.getStart_time() != null ? s.getStart_time().toLocalTime() : null;
            LocalTime et = s.getEnd_time() != null ? s.getEnd_time().toLocalTime() : null;
            rowData[6] = st != null ? startSlotLabels.getOrDefault(st, st.format(TIME_FMT)) : "-";
            rowData[7] = et != null ? endSlotLabels.getOrDefault(et, et.format(TIME_FMT)) : "-";
            rowData[8] = s.getSemester() != null ? s.getSemester() : "-";
            model.addRow(rowData);
        }
        jTable2.setModel(model);
    }

    private String formatHari(int day) {
        if (day >= 1 && day <= DAYS.length) {
            return DAYS[day - 1];
        }
        return String.valueOf(day);
    }

    private void jTable2MouseClicked(MouseEvent evt) {
        int row = jTable2.getSelectedRow();
        if (row < 0 || row >= listSchedule.size()) {
            return;
        }

        Schedules selected = listSchedule.get(row);
        txtId.setText(selected.getId() != null ? selected.getId().toString() : "");
        pilihComboById(cmbRoom, selected.getRoom_id());
        pilihComboById(cmbStuClass, selected.getStudent_class_id());
        pilihComboById(cmbLecturer, selected.getLecturer_id());
        pilihComboById(cmbCourse, selected.getCourse_id());

        int dayIndex = selected.getDays_of_week() - 1;
        if (dayIndex >= 0 && dayIndex < cmbDay.getItemCount()) {
            cmbDay.setSelectedIndex(dayIndex);
        }

        pilihTimeSlotByTime(cmbStartSlot, selected.getStart_time() != null
                ? selected.getStart_time().toLocalTime()
                : null);
        pilihTimeSlotByTime(cmbEndSlot, selected.getEnd_time() != null
                ? selected.getEnd_time().toLocalTime()
                : null);

        if (selected.getSemester() != null) {
            for (int i = 0; i < cmbSemester.getItemCount(); i++) {
                if (selected.getSemester().equalsIgnoreCase(cmbSemester.getItemAt(i))) {
                    cmbSemester.setSelectedIndex(i);
                    break;
                }
            }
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

        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtId = new javax.swing.JTextPane();
        cmbRoom = new javax.swing.JComboBox<>();
        cmbStuClass = new javax.swing.JComboBox<>();
        cmbCourse = new javax.swing.JComboBox<>();
        cmbDay = new javax.swing.JComboBox<>();
        cmbStartSlot = new javax.swing.JComboBox<>();
        cmbEndSlot = new javax.swing.JComboBox<>();
        cmbSemester = new javax.swing.JComboBox<>();
        btnSave = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        btnAdd1 = new javax.swing.JButton();
        txtSearch = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();
        cmbLecturer = new javax.swing.JComboBox<>();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        jLabel1.setText("ID");

        jLabel2.setText("Ruangan");

        jLabel3.setText("Kelas");

        jLabel4.setText("Matkul");

        jLabel5.setText("Hari");

        jLabel6.setText("Waktu Mulai");

        jLabel7.setText("Waktu Selesai");

        jLabel8.setText("Semester");

        jScrollPane1.setViewportView(txtId);

        cmbRoom.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbRoom.addActionListener(this::cmbRoomActionPerformed);

        cmbStuClass.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbCourse.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbDay.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbStartSlot.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbEndSlot.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbSemester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnSave.setText("Simpan");
        btnSave.addActionListener(this::btnSaveActionPerformed);

        btnAdd.setText("Tambah Baru");
        btnAdd.addActionListener(this::btnAddActionPerformed);

        btnAdd1.setText("Hapus");
        btnAdd1.addActionListener(this::btnAdd1ActionPerformed);

        btnSearch.setText("Cari");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "UUID", "Ruangan", "Kelas", "Dosen", "Matkul", "Hari", "Jam Mulai", "Jam Selesai", "Semester"
            }
        ));
        jScrollPane3.setViewportView(jTable2);
        jTable2.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_INTERVAL_SELECTION);

        jLabel9.setText("Dosen");

        cmbLecturer.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 84, Short.MAX_VALUE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1)
                    .addComponent(cmbRoom, 0, 172, Short.MAX_VALUE)
                    .addComponent(cmbStuClass, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbCourse, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbDay, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbStartSlot, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbEndSlot, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbSemester, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbLecturer, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(436, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnSave)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAdd)
                        .addGap(18, 18, 18)
                        .addComponent(btnAdd1)
                        .addGap(18, 18, 18)
                        .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnSearch)))
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(jScrollPane3)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbRoom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbStuClass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbCourse, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(cmbLecturer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbDay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbStartSlot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cmbEndSlot, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(cmbSemester, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50)
                .addComponent(btnSave)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(btnAdd1)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 395, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        UUID roomId = getSelectedComboId(cmbRoom);
        UUID classId = getSelectedComboId(cmbStuClass);
        UUID lecturerId = getSelectedComboId(cmbLecturer);
        UUID courseId = getSelectedComboId(cmbCourse);

        if (roomId == null || classId == null || lecturerId == null || courseId == null) {
            JOptionPane.showMessageDialog(this, "Ruangan, kelas, dosen, dan mata kuliah wajib dipilih.");
            return;
        }

        LocalTime startTime = getSelectedSlotTime(cmbStartSlot);
        LocalTime endTime = getSelectedSlotTime(cmbEndSlot);
        if (startTime == null || endTime == null) {
            JOptionPane.showMessageDialog(this, "Slot jam mulai dan jam selesai wajib dipilih.");
            return;
        }

        Schedules schedule = new Schedules();
        schedule.setRoom_id(roomId);
        schedule.setStudent_class_id(classId);
        schedule.setLecturer_id(lecturerId);
        schedule.setCourse_id(courseId);
        schedule.setDays_of_week(cmbDay.getSelectedIndex() + 1);
        schedule.setStart_time(startTime.atDate(DEFAULT_DATE));
        schedule.setEnd_time(endTime.atDate(DEFAULT_DATE));
        schedule.setSemester(cmbSemester.getSelectedItem() != null
                ? cmbSemester.getSelectedItem().toString()
                : null);

        try {
            String idText = txtId.getText().trim();
            boolean success;
            if (idText.isEmpty()) {
                success = repository.insert(schedule);
            } else {
                schedule.setId(UUID.fromString(idText));
                success = repository.update(schedule);
            }

            if (success) {
                tampilkanData();
                kosongkanForm();
                JOptionPane.showMessageDialog(this, "Data jadwal berhasil disimpan.");
            } else {
                JOptionPane.showMessageDialog(this, "Data jadwal gagal disimpan.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        kosongkanForm();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnAdd1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd1ActionPerformed
        String idText = txtId.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data jadwal yang akan dihapus terlebih dahulu.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus jadwal ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (repository.delete(UUID.fromString(idText))) {
                tampilkanData();
                kosongkanForm();
                JOptionPane.showMessageDialog(this, "Data jadwal berhasil dihapus.");
            } else {
                JOptionPane.showMessageDialog(this, "Data jadwal tidak ditemukan.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus data jadwal: " + e.getMessage());
        }
    }//GEN-LAST:event_btnAdd1ActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        cari(txtSearch.getText());
    }//GEN-LAST:event_btnSearchActionPerformed

    private void cmbRoomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRoomActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbRoomActionPerformed


    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            javax.swing.JFrame frame = new javax.swing.JFrame("Tes Jadwal");
            frame.setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(new FrmJadwal());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnAdd1;
    private javax.swing.JButton btnSave;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<Object> cmbCourse;
    private javax.swing.JComboBox<String> cmbDay;
    private javax.swing.JComboBox<Object> cmbEndSlot;
    private javax.swing.JComboBox<Object> cmbLecturer;
    private javax.swing.JComboBox<Object> cmbRoom;
    private javax.swing.JComboBox<String> cmbSemester;
    private javax.swing.JComboBox<Object> cmbStartSlot;
    private javax.swing.JComboBox<Object> cmbStuClass;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTextPane txtId;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
