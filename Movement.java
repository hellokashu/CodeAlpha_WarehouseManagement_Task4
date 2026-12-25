package com.warehouse.model;

import java.util.Objects;

/** A stock movement. Its movementId is immutable; quantity is a positive whole number. */
public final class Movement {
    public enum Direction { IN, OUT;
        public static Direction from(String value) {
            if (value == null) throw new IllegalArgumentException("Direction is required");
            return switch (value.trim().toLowerCase()) {
                case "in" -> IN; case "out" -> OUT;
                default -> throw new IllegalArgumentException("Direction must be 'in' or 'out'");
            };
        }
        @Override public String toString() { return name().toLowerCase(); }
    }
    private final String movementId;
    private final Item item;
    private final Direction direction;
    private final int quantity;
    private final String warehouse;

    public Movement(String movementId, Item item, Direction direction, int quantity, String warehouse) {
        if (movementId == null || movementId.isBlank()) throw new IllegalArgumentException("movement_id is required");
        if (item == null) throw new IllegalArgumentException("SKU/item is required");
        if (direction == null) throw new IllegalArgumentException("direction is required");
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be greater than zero");
        if (warehouse == null || warehouse.isBlank()) throw new IllegalArgumentException("warehouse is required");
        this.movementId = movementId.trim(); this.item = item; this.direction = direction;
        this.quantity = quantity; this.warehouse = warehouse.trim();
    }
    public String getMovementId() { return movementId; }
    public Item getItem() { return item; }
    public Direction getDirection() { return direction; }
    public int getQuantity() { return quantity; }
    public String getWarehouse() { return warehouse; }
    @Override public String toString() { return movementId + " | " + item.getSku() + " | " + direction + " | " + quantity + " | " + warehouse; }
    @Override public boolean equals(Object o) { return o instanceof Movement m && movementId.equals(m.movementId); }
    @Override public int hashCode() { return Objects.hash(movementId); }
}
