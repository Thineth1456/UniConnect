package edu.uok.dto;

/** Score out of 100 with a breakdown. Mirrors MatchResult in the class diagram. */
public record MatchResultDto(
        double totalScore,
        double skillScore,       // max 40
        double scheduleScore,    // max 25
        double locationScore,    // max 10
        double preferenceScore,  // max 10
        double salaryScore,      // max 15
        String explanation) {

    public static MatchResultDto of(double skill, double schedule, double location,
                                    double preference, double salary) {
        double total = skill + schedule + location + preference + salary;
        String text = String.format(
                "Total %.0f%% = skills %.0f/40, schedule %.0f/25, location %.0f/10, preferences %.0f/10, salary %.0f/15",
                total, skill, schedule, location, preference, salary);
        return new MatchResultDto(total, skill, schedule, location, preference, salary, text);
    }
}