package com.naomi.curiopath.onboarding;

public class Interest {
    private final String name;
    private final String icon;
    private boolean selected;

    public Interest(String name, String icon) {
        this.name = name;
        this.icon = icon;
        this.selected = false;
    }

    public String getName() { return name; }
    public String getIcon() { return icon; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}