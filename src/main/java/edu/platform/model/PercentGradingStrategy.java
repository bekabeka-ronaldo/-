package edu.platform.model;

/** Әріптік шкала (A-F). */
public class PercentGradingStrategy implements GradingStrategy {
    @Override public String name() { return "Әріптік (A-F)"; }

    @Override
    public String convert(Gradable g) {
        if (!g.isGraded()) return "-";
        double p = g.getPercent();
        if (p >= 90) return "A";
        if (p >= 80) return "B";
        if (p >= 70) return "C";
        if (p >= 60) return "D";
        return "F";
    }
}
