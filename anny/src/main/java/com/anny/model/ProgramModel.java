package com.anny.model;

/**
 * 
 * Original School data so read-only, all fields are final and there are no setters.
 * It does NOT hold its flowchart. FlowchartModel stores the programId instead,
 * and Database finds the flowchart for a program.
 */
public class ProgramModel {

    private final int programID;
    private final String programCode;
    private final String programName;

    public ProgramModel(int programID, String programCode, String programName) {
        if (programCode == null || programCode.isBlank()) {
            throw new IllegalArgumentException("Program code cannot be empty.");
        }
        if (programName == null || programName.isBlank()) {
            throw new IllegalArgumentException("Program name cannot be empty.");
        }
        this.programID = programID;
        this.programCode = programCode;
        this.programName = programName;
    }

    public int getProgramID() {
        return programID;
    }

    public String getProgramCode() {
        return programCode;
    }

    public String getProgramName() {
        return programName;
    }

    
}
