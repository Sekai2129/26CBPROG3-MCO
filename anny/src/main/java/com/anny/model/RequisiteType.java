package com.anny.model;

/** The kinds of requirement one course can have on another */
public enum RequisiteType {
    HARD,   // hard prerequisite
    SOFT,   // soft prerequisite
    CO      // corequisite (taken together with the course)
}
