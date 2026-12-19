package edu.platform.model;

/** Бес балдық шкала. */
public class FivePointGradingStrategy implements GradingStrategy {
    @Override public String name() { return "5 балдық"; }

    @Override
    public String convert(Gradable g) {
        if (!g.isGraded()) return "-";
        double p = g.getPercent();
        if (p >= 90) return "5 (өте жақсы)";
        if (p >= 75) return "4 (жақсы)";
        if (p >= 50) return "3 (қанағат.)";
        return "2 (қанағатсыз)";
    }
}
