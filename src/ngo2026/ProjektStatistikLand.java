/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ngo2026;

import oru.inf.InfDB;
import oru.inf.InfException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author haneenkhaled
 */
public class ProjektStatistikLand extends JFrame {
    private InfDB idb;
    private String ePost;
   
    public ProjektStatistikLand (InfDB idb, String ePost) {
        
        this.idb = idb;
        this.ePost = ePost;
        
        visaStatistik();
    }
    
    private String hamtaAid() {
       String sqlFraga = "SELECT aid FROM anstalld WHERE epost = '"
               + ePost.replace("'", "'") + "'";
       
       try {
           return idb.fetchSingle(sqlFraga);
       } catch (InfException e) {
                   System.out.println("Kunde inte hämta aid:" + e.getMessage());
                   return null;
                   }
       }
    
   private ArrayList<HashMap<String, String>> hamtaProjekt() {
       ArrayList<HashMap<String, String>> projektLista = new ArrayList<>();
       
       String aid = hamtaAid();
       
       if (aid == null) {
           return projektLista;
       }
       
       String sqlFraga = "SELECT land, kostnad FROM projekt WHERE projektchef = " + aid;
       
       try {
           projektLista = idb.fetchRows(sqlFraga);
       } catch (InfException e) {
                   System.out.println("Kunde inte hämta projekten: " + e.getMessage());
                   }
       
       return projektLista;
       
       }
   
   private void visaStatistik() {
       ArrayList<HashMap<String, String>> projektLista = hamtaProjekt();
       
       LinkedHashMap<String, Double> kostnadPerLand = new LinkedHashMap<>();
       
       try {
           for (HashMap<String, String> projekt : projektLista) {
               String land = projekt.get("land");
               String kostnadText = projekt.get("kostnad");
               
               if (land !=null && kostnadText !=null) {
                   double kostnad = Double.parseDouble(
                   kostnadText.replace(",","."));
                   
                   if (kostnadPerLand.containsKey(land)) {
                       double tidigareKostnad = kostnadPerLand.get(land);
                       kostnadPerLand.put(land, tidigareKostnad + kostnad);
                      
                   } else {
                       kostnadPerLand.put(land, kostnad);
                   }
               }
           }
           
           DefaultTableModel modell = new DefaultTableModel();
           
           modell.addColumn ("Land");
           modell.addColumn ("Total kostnad");
           
           for (String land : kostnadPerLand.keySet()) {
               modell.addRow(new Object[] {
                   land,
                   String.format("%.2f", kostnadPerLand.get(land))
                       
               });
           }
           
           JTable tabell = new JTable(modell);
           setTitle ("Projektkostnader per land");
           setSize(500,400);
           setLocationRelativeTo(null);
           setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
           
           add(new JScrollPane(tabell));
           
           setVisible(true);
                 
       } catch (NumberFormatException e) {
           javax.swing.JOptionPane.showMessageDialog(
                   this, 
                   "En projektkostnad har fel format" );
       }
   }
}
