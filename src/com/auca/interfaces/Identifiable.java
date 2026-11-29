package com.auca.interfaces;

/** Anything that has an identity in the tax system. */
public interface Identifiable {
    String getId();
    String getDisplayName();
    boolean isActive();
}
