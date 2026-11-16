package workshop.task_2_1;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Task 2.1: усі мови, якими може користуватися команда (без повторів).
 */
public class DeveloperService {

    public static List<String> getLanguages(List<Developer> team) {
        return team.stream()
                .map(Developer::getLanguages)
                .flatMap(Set::stream)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
