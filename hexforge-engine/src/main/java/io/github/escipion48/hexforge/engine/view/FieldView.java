package io.github.escipion48.hexforge.engine.view;

/**
 * A field as templates need it: Java type text and every check it gets (GENERATED_CODE.md, "Common
 * rules for records and classes").
 *
 * @param type Java type text, already imported
 * @param nullChecked gets {@code Objects.requireNonNull}
 * @param copy {@code List.copyOf}, {@code Set.copyOf} or null when the value is stored as is
 * @param mutableCopy {@code ArrayList} or {@code LinkedHashSet} for classes, null otherwise
 * @param min lower bound or null
 * @param max upper bound or null
 * @param bigDecimal bounds compare with {@code compareTo}
 * @param sizeAccessor {@code length()} or {@code size()} when a size bound exists, else null
 * @param patternConstant name of the {@code Pattern} constant, or null
 * @param patternLiteral the regular expression as a Java string literal, or null
 * @param getter getter name for classes: {@code getName} or {@code isName}
 */
public record FieldView(
        String name,
        String type,
        boolean nullable,
        boolean nullChecked,
        String copy,
        String mutableCopy,
        boolean notBlank,
        Long min,
        Long max,
        boolean bigDecimal,
        Long sizeMin,
        Long sizeMax,
        String sizeAccessor,
        String patternConstant,
        String patternLiteral,
        boolean sensitive,
        String getter) {

    /** Whether the field has a constraint check besides the null check. */
    public boolean constrained() {
        return notBlank
                || min != null
                || max != null
                || sizeAccessor != null
                || patternConstant != null;
    }

    /** Prefix that skips a constraint check when a nullable value is null. */
    public String guard() {
        return nullable ? name + " != null && " : "";
    }

    /** Java literal of a bound: {@code 5} or {@code 5000000000L}. */
    public static String literal(Long bound) {
        return bound >= Integer.MIN_VALUE && bound <= Integer.MAX_VALUE
                ? bound.toString()
                : bound + "L";
    }

    /** Expression printed by {@code toString()}: the value, or a mask for sensitive fields. */
    public String toStringValue() {
        if (!sensitive) {
            return name;
        }
        return nullable ? "(" + name + " == null ? null : \"****\")" : "\"****\"";
    }

    /** Condition of a failed size check, with the null guard of nullable fields. */
    public String sizeCondition() {
        String size = name + "." + sizeAccessor;
        String tooSmall = sizeMin == null ? null : size + " < " + literal(sizeMin);
        String tooBig = sizeMax == null ? null : size + " > " + literal(sizeMax);
        String failed =
                tooSmall != null && tooBig != null
                        ? tooSmall + " || " + tooBig
                        : tooSmall != null ? tooSmall : tooBig;
        if (!nullable) {
            return failed;
        }
        return guard() + (tooSmall != null && tooBig != null ? "(" + failed + ")" : failed);
    }

    /** Message of a size check, e.g. {@code size should be between 1 and 20}. */
    public String sizeMessage() {
        if (sizeMin != null && sizeMax != null) {
            return name + " size should be between " + sizeMin + " and " + sizeMax;
        }
        return sizeMin != null
                ? name + " size should be at least " + sizeMin
                : name + " size should be at most " + sizeMax;
    }
}
