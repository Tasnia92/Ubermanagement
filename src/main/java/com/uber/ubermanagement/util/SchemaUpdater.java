package com.uber.ubermanagement.util;

import java.sql.Connection;
import java.sql.Statement;

public class SchemaUpdater {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement stmt = conn.createStatement();
            
            // Add new columns to drivers table
            try {
                stmt.execute("ALTER TABLE drivers ADD COLUMN name VARCHAR(100) NOT NULL DEFAULT ''");
                System.out.println("Added 'name' column.");
            } catch (Exception e) { System.out.println("Error adding 'name': " + e.getMessage()); }
            
            try {
                stmt.execute("ALTER TABLE drivers ADD COLUMN email VARCHAR(100) NOT NULL DEFAULT ''");
                System.out.println("Added 'email' column.");
            } catch (Exception e) { System.out.println("Error adding 'email': " + e.getMessage()); }
            
            try {
                stmt.execute("ALTER TABLE drivers ADD COLUMN license_number VARCHAR(50)");
                System.out.println("Added 'license_number' column.");
            } catch (Exception e) { System.out.println("Error adding 'license_number': " + e.getMessage()); }
            
            try {
                stmt.execute("ALTER TABLE drivers ADD COLUMN vehicle_number VARCHAR(50)");
                System.out.println("Added 'vehicle_number' column.");
            } catch (Exception e) { System.out.println("Error adding 'vehicle_number': " + e.getMessage()); }
            
            try {
                stmt.execute("ALTER TABLE drivers ADD COLUMN vehicle_type VARCHAR(50)");
                System.out.println("Added 'vehicle_type' column.");
            } catch (Exception e) { System.out.println("Error adding 'vehicle_type': " + e.getMessage()); }

            // Sync existing data from users to drivers if name/email is empty
            stmt.execute("UPDATE drivers d JOIN users u ON d.user_id = u.id SET d.name = u.name, d.email = u.email WHERE d.name = '' OR d.email = ''");
            System.out.println("Synced existing driver names/emails.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
