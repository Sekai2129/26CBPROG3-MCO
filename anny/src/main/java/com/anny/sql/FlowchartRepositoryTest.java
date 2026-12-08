package com.anny.sql;

import com.anny.model.FlowchartModel;
import java.util.List;

import com.anny.sql.FlowchartRepository;

public class FlowchartRepositoryTest {

    public static void main(String[] args) throws Exception {

        FlowchartRepository repository = new FlowchartRepository();

        List<FlowchartModel> flowcharts =
                repository.getVerifiedFlowchartsForProgram(1);

        System.out.println("Verified flowcharts:");

        for (FlowchartModel flowchart : flowcharts) {

            System.out.println(
                    "Flowchart ID: " + flowchart.getFlowchartID()
            );

            System.out.println(
                    "Program ID: " + flowchart.getProgramID()
            );

            System.out.println(
                    "Curriculum Year: " +
                    flowchart.getFlowchartCurriculumYear()
            );

            System.out.println(
                    "Minimum Units: " + flowchart.getFlowchartMinUnits()
            );

            System.out.println("--------------------");
        }
    }
}