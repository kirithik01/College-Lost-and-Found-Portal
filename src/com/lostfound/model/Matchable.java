package com.lostfound.model;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Interface for entities that can be searched using a keyword.
 */
public interface Matchable {
    boolean matches(String keyword);
}
