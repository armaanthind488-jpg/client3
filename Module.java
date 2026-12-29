package de.craftclient;

public enum Module {
    FPS("FPS"), PING("Ping"), COORDS("Koordinaten"), CPS("CPS"),
    KEYSTROKES("Keystrokes"), ARMOR("Rüstung"), TOGGLE_SPRINT("Toggle Sprint");

    public final String title;
    public boolean enabled = true;

    Module(String title) { this.title = title; }
}
