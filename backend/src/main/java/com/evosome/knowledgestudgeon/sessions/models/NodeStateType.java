package com.evosome.knowledgestudgeon.sessions.models;

/** LOCKED → AVAILABLE → PASSED — единственно допустимый переход (Domain Model). */
public enum NodeStateType {
    LOCKED,
    AVAILABLE,
    PASSED
}
