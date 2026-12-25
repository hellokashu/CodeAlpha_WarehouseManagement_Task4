package com.warehouse.repository;

import com.warehouse.db.Database;
import com.warehouse.model.Item;
import com.warehouse.model.Movement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovementRepository {
    public void save(Movement m) throws SQLException {
        String itemSql = "INSERT INTO items(sku) VALUES (?) ON DUPLICATE KEY UPDATE sku=VALUES(sku)";
        String warehouseSql = "INSERT INTO warehouses(warehouse_code) VALUES (?) ON DUPLICATE KEY UPDATE warehouse_code=VALUES(warehouse_code)";
        String sql = "INSERT INTO movements(movement_id, sku, direction, quantity, warehouse_code) VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement p = c.prepareStatement(itemSql)) { p.setString(1,m.getItem().getSku()); p.executeUpdate(); }
            try (PreparedStatement p = c.prepareStatement(warehouseSql)) { p.setString(1,m.getWarehouse()); p.executeUpdate(); }
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1,m.getMovementId()); p.setString(2,m.getItem().getSku());
                p.setString(3,m.getDirection().toString()); p.setInt(4,m.getQuantity()); p.setString(5,m.getWarehouse()); p.executeUpdate();
            }
            c.commit();
        }
    }
    public int importAll(List<Movement> movements) throws SQLException {
        int count=0;
        try (Connection c=Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                for (Movement m: movements) {
                    try (PreparedStatement p=c.prepareStatement("INSERT INTO items(sku) VALUES (?) ON DUPLICATE KEY UPDATE sku=VALUES(sku)")) { p.setString(1,m.getItem().getSku()); p.executeUpdate(); }
                    try (PreparedStatement p=c.prepareStatement("INSERT INTO warehouses(warehouse_code) VALUES (?) ON DUPLICATE KEY UPDATE warehouse_code=VALUES(warehouse_code)")) { p.setString(1,m.getWarehouse()); p.executeUpdate(); }
                    try (PreparedStatement p=c.prepareStatement("INSERT INTO movements(movement_id,sku,direction,quantity,warehouse_code) VALUES (?,?,?,?,?)")) {
                        p.setString(1,m.getMovementId()); p.setString(2,m.getItem().getSku()); p.setString(3,m.getDirection().toString()); p.setInt(4,m.getQuantity()); p.setString(5,m.getWarehouse()); p.executeUpdate();
                    }
                    count++;
                }
                c.commit(); return count;
            } catch (SQLException | RuntimeException ex) { c.rollback(); throw ex; }
        }
    }
    public List<Movement> findAll() throws SQLException {
        List<Movement> list=new ArrayList<>();
        String sql="SELECT movement_id,sku,direction,quantity,warehouse_code FROM movements ORDER BY movement_id";
        try(Connection c=Database.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery(sql)) {
            while(r.next()) list.add(new Movement(r.getString(1),new Item(r.getString(2)),Movement.Direction.from(r.getString(3)),r.getInt(4),r.getString(5)));
        } return list;
    }
    public boolean updateQuantity(String movementId, int quantity) throws SQLException {
        if(quantity<=0) throw new IllegalArgumentException("quantity must be greater than zero");
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement("UPDATE movements SET quantity=? WHERE movement_id=?")) {
            p.setInt(1,quantity); p.setString(2,movementId); return p.executeUpdate()==1;
        }
    }
    public boolean delete(String movementId) throws SQLException {
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM movements WHERE movement_id=?")) {
            p.setString(1,movementId); return p.executeUpdate()==1;
        }
    }
    public int count() throws SQLException {
        try(Connection c=Database.getConnection(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT COUNT(*) FROM movements")) { r.next(); return r.getInt(1); }
    }
}
