
import java.awt.Color;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author arant
 */
public class Dashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dashboard.class.getName());

    /**
     * Creates new form Dashboard
     */
    
    private final StudentDAO dao = new StudentDAO();
    public Dashboard() {
        initComponents();
        setupTableModel();  // Step 1
        setupActionColumn(); // Step 4
        refreshTable("", null, null); // Step 3
        refreshCounters();  // Step 5
        
        
        //para placeholders
        search.setText("Search Student by name");
        search.setForeground(Color.GRAY);
        
        
        //focus listeners sa placeholder
        search.addFocusListener(new java.awt.event.FocusAdapter() {
    @Override
    public void focusGained(java.awt.event.FocusEvent e) {
        if (search.getText().equals("Search Student by name")) {
            search.setText("");
            search.setForeground(Color.BLACK);
        }
    }

        @Override
        public void focusLost(java.awt.event.FocusEvent e) {
            if (search.getText().isEmpty()) {
                search.setText("Search Student by name");
                search.setForeground(Color.GRAY);
            }
        }
    });
        
        
        //action listeners
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
        public void insertUpdate(javax.swing.event.DocumentEvent e) { triggerFilter(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { triggerFilter(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { triggerFilter(); }
});
        
        boxLevel.addActionListener(e -> triggerFilter());
        boxCourse.addActionListener(e -> triggerFilter());
        
        setLocationRelativeTo(null);
        
       
    }
    
    private void triggerFilter() {
    String nameLike = search.getText().trim();
    
     // If it's still the placeholder, ignore it
    if (nameLike.equals("Search Student by name")) {
        nameLike = "";
    }

    Integer year = parseYearSelection(boxLevel.getSelectedItem());
    String course = parseCourseSelection(boxCourse.getSelectedItem());

    refreshTable(nameLike, year, course);
}
    
       
    
    
    private class ActionRenderer extends JButton implements javax.swing.table.TableCellRenderer {
    public ActionRenderer() {
        setText("View");
        setBackground(new java.awt.Color(64, 160, 43));
        setForeground(java.awt.Color.WHITE);
        setFocusPainted(false);
    }

    @Override
    public java.awt.Component getTableCellRendererComponent(
        javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column
    ) {
        return this;
    }
}
    
    private void setupTableModel() {
    DefaultTableModel model = new DefaultTableModel(
        new Object[]{"ID","Photo","Full Name","Age","Course","Year Level","Action"}, 0
    ) {
        @Override public boolean isCellEditable(int row, int col) {
            return col == 6; // only Action column editable
        }
        @Override public Class<?> getColumnClass(int col) {
            return col == 1 ? ImageIcon.class : Object.class;
        }
    };
    table.setModel(model);

    // Hide ID column
    table.getColumnModel().getColumn(0).setMinWidth(0);
    table.getColumnModel().getColumn(0).setMaxWidth(0);

    // Adjust row height
    table.setRowHeight(56);
}
    
    private ImageIcon toAvatar(byte[] bytes, int size) {
    if (bytes == null) {
        return new ImageIcon(getClass().getResource("/images/default.png"));
    }
    Image img = new ImageIcon(bytes).getImage()
        .getScaledInstance(size, size, Image.SCALE_SMOOTH);
    return new ImageIcon(img);
}
    
    
    
    private void refreshTable(String nameLike, Integer year, String course) {
    DefaultTableModel model = (DefaultTableModel) table.getModel();
    model.setRowCount(0);

    for (Student s : dao.findAll(nameLike, year, course)) {
        ImageIcon avatar = toAvatar(s.getPhoto(), 48);
        model.addRow(new Object[]{
            s.getId(),
            avatar,
            s.getFullName(),
            s.getAge(),
            s.getCourse(),
            s.getYearLevel(),
            "View"
        });
        
         System.out.println("Filters: name=" + nameLike + ", year=" + year + ", course=" + course);
    }
}
    
    
    
    // to be edited
    
private void openEditDialogForSelectedRow() {
    int r = table.getSelectedRow();
    if (r < 0) return;

    int id = Integer.parseInt(table.getModel().getValueAt(r, 0).toString());

    java.awt.Window win = SwingUtilities.getWindowAncestor(this);
    java.awt.Frame owner = (win instanceof java.awt.Frame) ? (java.awt.Frame) win : null;

    EditStudentDialog dlg = new EditStudentDialog(owner, true, id);
    dlg.setLocationRelativeTo(this);
    dlg.setVisible(true);

    if (dlg.isUpdated()) {
    refreshTable("", null, null); // show all students
    refreshCounters();
}

}


private Integer parseYearSelection(Object sel) {
    if (sel == null) return null;
    String s = sel.toString().trim();
    if ("All".equalsIgnoreCase(s)) return null;
    // If your combo shows words (e.g., "Freshmen"), map them here:
    switch (s.toLowerCase()) {
        case "freshmen": return 1;
        case "sophomore": return 2;
        case "junior": return 3;
        case "senior": return 4;
        default:
            // Otherwise assume it's a numeric string like "1","2","3","4"
            try { return Integer.valueOf(s); } catch (NumberFormatException e) { return null; }
    }
}

private String parseCourseSelection(Object sel) {
    if (sel == null) return null;
    String s = sel.toString().trim();
    return "All".equalsIgnoreCase(s) ? null : s;
}
    

    private void setupActionColumn() {
    table.getColumn("Action").setCellRenderer((TableCellRenderer) new ActionRenderer());
    ActionEditor editor = new ActionEditor(table, () -> openEditDialogForSelectedRow());
    table.getColumn("Action").setCellEditor(editor);
}
    
    private void refreshCounters() {
    totals.setText(String.valueOf(dao.countAll()));
    firstYears.setText(String.valueOf(dao.countByYear(1)));
    secondYears.setText(String.valueOf(dao.countByYear(2)));
    thirdYears.setText(String.valueOf(dao.countByYear(3)));
    fourthYears.setText(String.valueOf(dao.countByYear(4)));
}
    
    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new RoundedPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        totals = new javax.swing.JLabel();
        jPanel6 = new RoundedPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        firstYears = new javax.swing.JLabel();
        jPanel7 = new RoundedPanel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        secondYears = new javax.swing.JLabel();
        jPanel8 = new RoundedPanel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        fourthYears = new javax.swing.JLabel();
        jPanel9 = new RoundedPanel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        thirdYears = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        search = new javax.swing.JTextField();
        boxLevel = new javax.swing.JComboBox<>();
        addStudent = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        table = new RoundedTable();
        boxCourse = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(51, 102, 0));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-graduation-cap-25 (1).png"))); // NOI18N
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, 30, 30));

        jLabel2.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Bohol Island State University");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 20, 260, 30));

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 50, Short.MAX_VALUE)
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(325, 10, 1, 50));

        jLabel3.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Student Management System");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 27, -1, -1));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-settings-25.png"))); // NOI18N
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(1010, 20, 30, 30));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-profile-25.png"))); // NOI18N
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(1050, 20, 30, 30));

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        jPanel3.setBackground(new java.awt.Color(204, 204, 204));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 102, 102));
        jLabel6.setText("Total Students");
        jPanel4.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-user-groups-35.png"))); // NOI18N
        jPanel4.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, -1, -1));

        totals.setBackground(new java.awt.Color(51, 102, 0));
        totals.setFont(new java.awt.Font("Arial", 1, 36)); // NOI18N
        totals.setForeground(new java.awt.Color(51, 102, 0));
        totals.setText("100");
        jPanel4.add(totals, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 38, 69, 36));

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel12.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(102, 102, 102));
        jLabel12.setText("Freshmens");
        jPanel6.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-user-groups-35.png"))); // NOI18N
        jPanel6.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, -1, -1));

        firstYears.setBackground(new java.awt.Color(51, 102, 0));
        firstYears.setFont(new java.awt.Font("Arial", 1, 36)); // NOI18N
        firstYears.setForeground(new java.awt.Color(51, 102, 0));
        firstYears.setText("100");
        jPanel6.add(firstYears, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 38, 69, 36));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel15.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(102, 102, 102));
        jLabel15.setText("Sophomores");
        jPanel7.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-user-groups-35.png"))); // NOI18N
        jPanel7.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, -1, -1));

        secondYears.setBackground(new java.awt.Color(51, 102, 0));
        secondYears.setFont(new java.awt.Font("Arial", 1, 36)); // NOI18N
        secondYears.setForeground(new java.awt.Color(51, 102, 0));
        secondYears.setText("100");
        jPanel7.add(secondYears, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 38, 69, 36));

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel18.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(102, 102, 102));
        jLabel18.setText("Seniors");
        jPanel8.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-student-40.png"))); // NOI18N
        jPanel8.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 35, -1, -1));

        fourthYears.setBackground(new java.awt.Color(51, 102, 0));
        fourthYears.setFont(new java.awt.Font("Arial", 1, 36)); // NOI18N
        fourthYears.setForeground(new java.awt.Color(51, 102, 0));
        fourthYears.setText("100");
        jPanel8.add(fourthYears, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 38, 69, 36));

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel21.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(102, 102, 102));
        jLabel21.setText("Juniors");
        jPanel9.add(jLabel21, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel22.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-user-groups-35.png"))); // NOI18N
        jPanel9.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, -1, -1));

        thirdYears.setBackground(new java.awt.Color(51, 102, 0));
        thirdYears.setFont(new java.awt.Font("Arial", 1, 36)); // NOI18N
        thirdYears.setForeground(new java.awt.Color(51, 102, 0));
        thirdYears.setText("100");
        jPanel9.add(thirdYears, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 38, 69, 36));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setLayout(new javax.swing.BoxLayout(jPanel5, javax.swing.BoxLayout.LINE_AXIS));

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-search-25.png"))); // NOI18N
        jPanel5.add(jLabel9);

        search.setBackground(new java.awt.Color(255, 255, 255));
        search.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        search.setForeground(new java.awt.Color(0, 0, 0));
        search.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        search.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 10, 1, 1));
        search.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchActionPerformed(evt);
            }
        });
        jPanel5.add(search);

        boxLevel.setBackground(new java.awt.Color(255, 255, 255));
        boxLevel.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        boxLevel.setForeground(new java.awt.Color(0, 0, 0));
        boxLevel.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Freshmen", "Sophomore", "Junior", "Senior" }));

        addStudent.setBackground(new java.awt.Color(51, 102, 0));
        addStudent.setFont(new java.awt.Font("Arial", 1, 14)); // NOI18N
        addStudent.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/icons8-add-25.png"))); // NOI18N
        addStudent.setText("Add Student");
        addStudent.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        addStudent.setIconTextGap(10);
        addStudent.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addStudentActionPerformed(evt);
            }
        });

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, "John Rey Aranton", "19", "BSIT", "1", "View"},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Photo", "Full Name", "Age", "Course", "Year Level", "Action"
            }
        ));
        scrollPane.setViewportView(table);

        boxCourse.setBackground(new java.awt.Color(255, 255, 255));
        boxCourse.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        boxCourse.setForeground(new java.awt.Color(0, 0, 0));
        boxCourse.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "BSIT", "BSCRIM", "BSCS", "BSELEC", "BSELEX", "BSIT - FPST" }));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(scrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 1026, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(33, 33, 33)
                                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(32, 32, 32)
                                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(41, 41, 41)
                                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, 292, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(58, 58, 58)
                                .addComponent(boxLevel, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(60, 60, 60)
                                .addComponent(boxCourse, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(35, 35, 35)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, 177, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(addStudent, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(41, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE)
                    .addComponent(jPanel9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel8, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(23, 23, 23)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(boxLevel, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(boxCourse, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(addStudent, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(scrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 469, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(43, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel3);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 1101, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 574, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void searchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_searchActionPerformed

    private void addStudentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addStudentActionPerformed
        // TODO add your handling code here:
        AddStudent dlg = new AddStudent(this, true);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
        refreshTable("", null, null);
        refreshCounters();

    }//GEN-LAST:event_addStudentActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Dashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addStudent;
    private javax.swing.JComboBox<String> boxCourse;
    private javax.swing.JComboBox<String> boxLevel;
    private javax.swing.JLabel firstYears;
    private javax.swing.JLabel fourthYears;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTextField search;
    private javax.swing.JLabel secondYears;
    private javax.swing.JTable table;
    private javax.swing.JLabel thirdYears;
    private javax.swing.JLabel totals;
    // End of variables declaration//GEN-END:variables
}
