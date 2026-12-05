package com.naomi.curiopath.model;

import java.util.Objects;

public class Interest {
    private final String id;
    private final String name;
    private final String icon;
    private boolean selected;

    public Interest(String name, String icon) {
        this(name != null ? name.toLowerCase() : "", name, icon, false);
    }

    public Interest(String id, String name, String icon) {
        this(id, name, icon, false);
    }

    public Interest(String id, String name, String icon, boolean selected) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.selected = selected;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Interest interest = (Interest) o;
        return Objects.equals(id, interest.id) || Objects.equals(name, interest.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}
