package com.mrivys.domain.module;

public final class DomainModule {
    public enum Category { COMBAT, MOVEMENT, RENDER, PLAYER, WORLD, MISC }

    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private int keyCode = -1;
    private boolean keyWasDown;

    public DomainModule(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public String name() { return name; }
    public String description() { return description; }
    public Category category() { return category; }
    public boolean enabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { enabled = !enabled; }
    public int keyCode() { return keyCode; }
    public void setKeyCode(int keyCode) { this.keyCode = keyCode; }
    public boolean keyWasDown() { return keyWasDown; }
    public void setKeyWasDown(boolean keyWasDown) { this.keyWasDown = keyWasDown; }
}
