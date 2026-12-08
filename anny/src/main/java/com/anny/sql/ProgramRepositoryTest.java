
package com.anny.sql;

import com.anny.model.ProgramModel;
import java.util.List;

public class ProgramRepositoryTest {

    public static void main(String[] args) throws Exception {

        ProgramRepository repository = new ProgramRepository();

        List<ProgramModel> programs =
                repository.getVerifiedPrograms();

        System.out.println("Verified programs:");

        for (ProgramModel program : programs) {
            System.out.println(
                    program.getProgramCode() + " - " +
                    program.getProgramName()
            );
        }
    }
}