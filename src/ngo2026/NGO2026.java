package ngo2026;

import oru.inf.InfDB;
import oru.inf.InfException;

public class NGO2026 {

    private static InfDB idb;

    public static void main(String[] args) {
        try {
            idb = new InfDB("sdgsweden", "3306", "dbAdmin2024", "dbAdmin2024PW");
            new Inloggning(idb).setVisible(true);
            System.out.println("funkar");
        } catch (InfException ex) {
            System.out.println(ex.getMessage());
        }
    }
}