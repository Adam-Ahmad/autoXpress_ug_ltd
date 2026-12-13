package com.autoxpress.ui;

import java.util.Objects;

/**
 * Lightweight value object for populating Swing {@link javax.swing.JComboBox} controls
 * with entity IDs and display labels.
 */
public class ComboItem {

    private final long id;
    private final String name;

    public ComboItem(long id, String name) {
        this.id = id;
        this.name = name != null ? name : "";
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ComboItem other)) return false;
        return id == other.id && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}
