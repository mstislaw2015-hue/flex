package com.msti.module;

public enum Category {
    COMBAT("Combat"), MOVEMENT("Movement"), VISUAL("Visual"), MISC("Misc");

    public final String title;
    Category(String title) { this.title = title; }
}
