/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ngo2026;

import oru.inf.InfDB;
import oru.inf.InfException;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author martinaberg
 */
public class HanteraPartners extends javax.swing.JFrame {
    
    private InfDB idb;
    private String ePost;
    
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(HanteraPartners.class.getName());

    /**
     * Creates new form HanteraPartners
     */
    public HanteraPartners(InfDB idb, String ePost) {
        
        this.idb = idb;
        this.ePost = ePost;
        
        initComponents();
        
        hamtaProjekt();
        hamtaAllaPartners();
        visaPartners();
    }
    
     private String hamtaAid(){
        String sqlFraga = "SELECT aid FROM anstalld WHERE epost = '" + ePost + "'";
        
        try{
            return idb.fetchSingle(sqlFraga);
        } catch (InfException e){
            System.out.println("Kunde inte hämta aid: " + e.getMessage());
            return null;
        }  
    }
     private void hamtaProjekt(){
     String aid = hamtaAid();
        
        if (aid == null){
           return;
        }
        String sqlFraga = "SELECT pid, projektnamn FROM projekt WHERE projektchef = " + aid;
        
        try{
            ArrayList<HashMap<String, String>> projektLista = idb.fetchRows(sqlFraga);
            
            for (HashMap<String, String> projekt : projektLista){             
                String namn = projekt.get("projektnamn");
                
                cmbProjekt.addItem(namn);
            }
        } catch (InfException e){
            System.out.println("Kunde inte hämta projekt: " + e.getMessage());
        }
    }
     private void hamtaAllaPartners(){
         String sqlFraga = "SELECT pid, namn FROM partner";
         
         try{
            ArrayList<HashMap<String, String>> partnerLista = idb.fetchRows(sqlFraga);
            
            for (HashMap<String, String> partner : partnerLista){               
                String namn = partner.get("namn");
                
                cmbAllaPartners.addItem(namn);
            }
        } catch (InfException e){
            System.out.println("Kunde inte hämta partners: " + e.getMessage());
        }
     }
     private void visaPartners(){
         String projektnamn = (String) cmbProjekt.getSelectedItem();
         
         if (projektnamn == null){
             return;
         }
         String aid = hamtaAid();
         
         if (aid == null){
             return;
         }
         
         String sqlFraga = "SELECT partner.pid, partner.namn, partner.kontaktperson, partner.kontaktepost "
                 + "FROM partner "
                 + "JOIN projekt_partner ON partner.pid = projekt_partner.partner_pid "
                 + "JOIN projekt ON projekt_partner.pid = projekt.pid "
                 + "WHERE projekt.projektnamn = '" + projektnamn + "' "
                 + "AND projekt.projektchef = " + aid;
         
         try{
            ArrayList<HashMap<String, String>> partnerLista = idb.fetchRows(sqlFraga);
            
            DefaultTableModel modell = (DefaultTableModel) tblPartners.getModel();
            modell.setRowCount(0);
            
            for (HashMap<String, String> partner : partnerLista){
                modell.addRow(new Object[]{
                    partner.get("pid"),
                    partner.get("namn"),
                    partner.get("kontaktperson"),
                    partner.get("kontaktepost")        
                });
            }    
        }catch (InfException e){
            System.out.println("Kunde inte hämta partners: " + e.getMessage());             
            }
    }
    private String hamtaPartnerPid(String namn) {
        String sqlFraga = "SELECT pid FROM partner WHERE namn = '" + namn + "'";
        
        try {
            return idb.fetchSingle(sqlFraga);
        } catch (InfException e){
            System.out.println("Kunde inte hämta partners ID: " + e.getMessage());
            return null;
        }
    }
    
    private void laggTillPartner(){
        String projektNamn = (String) cmbProjekt.getSelectedItem();
        String partnerNamn = (String) cmbAllaPartners.getSelectedItem();
        
        if (projektNamn == null || partnerNamn == null){
            javax.swing.JOptionPane.showMessageDialog(this, "Välj både projekt och partner.");
            return;
        }
        String projektPid = hamtaProjektPid(projektNamn);
        String partnerPid = hamtaPartnerPid(partnerNamn);
        
         if (projektPid == null || partnerPid == null) {
            return;
        }
        String kontrollFraga = "SELECT COUNT(*) FROM projekt_partner "
        + "WHERE pid = " + projektPid
        + " AND partner_pid = " + partnerPid;
        
        try{
            String antal = idb.fetchSingle(kontrollFraga);
            
            if(!"0".equals(antal)) {
                javax.swing.JOptionPane.showMessageDialog(this, "Partnern är redan kopplad till projektet.");
                return;
            }
            
            String sqlFraga = "INSERT INTO projekt_partner (pid, partner_pid) VALUES ("
                    + projektPid + ", " + partnerPid + ")";
            
            idb.insert(sqlFraga);
            
             javax.swing.JOptionPane.showMessageDialog(this, "Partnern har lagts till!");
             
             visaPartners();
             
        } catch (InfException e){
            System.out.println("Kunde inte lägga till partner: " + e.getMessage());             
            }   
    }
    private String hamtaProjektPid(String namn){
        String aid = hamtaAid();
        
        if (aid==null){
            return null;
        }   
        String sqlFraga = "SELECT pid FROM projekt "
                + "WHERE projektnamn = '" + namn + "' "
                + "AND projektchef = " + aid;
        
        
        try{
            return idb.fetchSingle(sqlFraga);   
            } catch (InfException e){
            System.out.println("Kunde inte hämta projektets ID: " + e.getMessage());  
            return null;
            }
    }
    private void taBortPartner(){
        int valdRad = tblPartners.getSelectedRow();
        
        if (valdRad == -1){
            javax.swing.JOptionPane.showMessageDialog(this, "Välj en partner i tabellen först.");
            return;            
        }
        
        String projektnamn = (String) cmbProjekt.getSelectedItem();
        
        if (projektnamn == null) {
        return;
        }
        
        String projektPid = hamtaProjektPid(projektnamn);
        String partnerPid = tblPartners.getValueAt(valdRad, 0).toString();
       
        if (projektPid == null) {
        return;
        }
        
        String sqlFraga = "DELETE FROM projekt_partner WHERE pid = " + projektPid
                + " AND partner_pid = " + partnerPid;
        
        try { 
        idb.delete(sqlFraga);
        
        javax.swing.JOptionPane.showMessageDialog(this, "Partnern har tagits bort från projektet.");
        
        visaPartners();
        
        } catch (InfException e){
            System.out.println("Kunde inte ta bort partner: " + e.getMessage());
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
        cmbProjekt = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPartners = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        cmbAllaPartners = new javax.swing.JComboBox<>();
        btnLaggTill = new javax.swing.JButton();
        btnTaBort = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Välj projekt:");

        cmbProjekt.addActionListener(this::cmbProjektActionPerformed);

        jLabel2.setText("Projektets samarbetspartner:");

        tblPartners.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Partner-ID", "Namn", "Kontaktperson", "E-post"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblPartners);

        jLabel3.setText("Välj samarbetspartner att lägga till:");

        btnLaggTill.setText("Lägg till partner");
        btnLaggTill.addActionListener(this::btnLaggTillActionPerformed);

        btnTaBort.setText("Ta bort vald partner");
        btnTaBort.addActionListener(this::btnTaBortActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(cmbProjekt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(153, 153, 153))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 358, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(55, 55, 55)
                                .addComponent(btnLaggTill)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnTaBort))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(31, 31, 31)
                                .addComponent(cmbAllaPartners, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(36, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(82, 82, 82)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbProjekt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbAllaPartners, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLaggTill)
                    .addComponent(btnTaBort))
                .addContainerGap(108, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbProjektActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbProjektActionPerformed
        visaPartners();
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbProjektActionPerformed

    private void btnLaggTillActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaggTillActionPerformed
        laggTillPartner();        
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLaggTillActionPerformed

    private void btnTaBortActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTaBortActionPerformed
    taBortPartner();
    // TODO add your handling code here:
    }//GEN-LAST:event_btnTaBortActionPerformed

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
        //java.awt.EventQueue.invokeLater(() -> new HanteraPartners().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLaggTill;
    private javax.swing.JButton btnTaBort;
    private javax.swing.JComboBox<String> cmbAllaPartners;
    private javax.swing.JComboBox<String> cmbProjekt;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblPartners;
    // End of variables declaration//GEN-END:variables
}
