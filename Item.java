package com.warehouse.model;

import java.util.Objects;

/** An inventory item identified by an immutable SKU. */
public final class Item {
    private final String sku;

    public Item(String sku) {
        if (sku == null || sku.isBlank()) throw new IllegalArgumentException("SKU is required");
        this.sku = sku.trim();
    }
    public String getSku() { return sku; }
    @Override public boolean equals(Object o) { return o instanceof Item item && sku.equals(item.sku); }
    @Override public int hashCode() { return Objects.hash(sku); }
    @Override public String toString() { return "Item{sku='" + sku + "'}"; }
}
