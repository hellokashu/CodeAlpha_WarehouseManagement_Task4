CREATE DATABASE IF NOT EXISTS warehouse_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE warehouse_db;

CREATE TABLE IF NOT EXISTS items (
  sku VARCHAR(40) PRIMARY KEY,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS warehouses (
  warehouse_code VARCHAR(40) PRIMARY KEY,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movements (
  movement_id VARCHAR(50) PRIMARY KEY,
  sku VARCHAR(40) NOT NULL,
  direction ENUM('in','out') NOT NULL,
  quantity INT NOT NULL,
  warehouse_code VARCHAR(40) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_movement_quantity CHECK (quantity > 0),
  CONSTRAINT fk_movement_item FOREIGN KEY (sku) REFERENCES items(sku),
  CONSTRAINT fk_movement_warehouse FOREIGN KEY (warehouse_code) REFERENCES warehouses(warehouse_code),
  INDEX idx_movements_sku (sku),
  INDEX idx_movements_warehouse (warehouse_code)
) ENGINE=InnoDB;
