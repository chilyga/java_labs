package edu.course.lab07;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class StringPipelineTest {

    @Test
    void normalizesSortsAndKeepsInputUntouched() {
        List<String> input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copy = new ArrayList<>(input);

        List<String> result = StringPipeline.normalize(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copy, input);
    }
}