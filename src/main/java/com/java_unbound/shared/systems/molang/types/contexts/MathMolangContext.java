
package com.java_unbound.shared.systems.molang.types.contexts;

import com.java_unbound.JavaUnbound;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class MathMolangContext {
    public static String Evaluate(String Function, double[] Values) {
        if (Function == null || Values == null) {
            return "0";
        }

        Function = Function.toLowerCase(Locale.ROOT);

        double Result = switch (Function) {
            case "abs" -> HasArguments(Values, 1) ? Math.abs(Values[0]) : 0;
            case "acos" -> HasArguments(Values, 1) ? Math.toDegrees(Math.acos(Values[0])) : 0;
            case "asin" -> HasArguments(Values, 1) ? Math.toDegrees(Math.asin(Values[0])) : 0;
            case "atan" -> HasArguments(Values, 1) ? Math.toDegrees(Math.atan(Values[0])) : 0;
            case "atan2" -> HasArguments(Values, 2) ? Math.toDegrees(Math.atan2(Values[0], Values[1])) : 0;
            case "ceil" -> HasArguments(Values, 1) ? Math.ceil(Values[0]) : 0;
            case "clamp" -> HasArguments(Values, 3) ? Math.max(Math.min(Values[0], Math.max(Values[1], Values[2])), Math.min(Values[1], Values[2])) : 0;
            case "copy_sign" -> HasArguments(Values, 2) ? Math.copySign(Values[0], Values[1]) : 0;
            case "cos" -> HasArguments(Values, 1) ? Math.cos(Math.toRadians(Values[0])) : 0;
            case "exp" -> HasArguments(Values, 1) ? Math.exp(Values[0]) : 0;
            case "floor" -> HasArguments(Values, 1) ? Math.floor(Values[0]) : 0;
            case "hermite_blend" -> HasArguments(Values, 1) ? Values[0] * Values[0] * (3 - 2 * Values[0]) : 0;
            case "inverse_lerp" -> HasArguments(Values, 3) && Values[1] != Values[0] ? (Values[2] - Values[0]) / (Values[1] - Values[0]) : 0;
            case "lerp" -> HasArguments(Values, 3) ? Values[0] + (Values[1] - Values[0]) * Values[2] : 0;
            case "lerprotate" -> HasArguments(Values, 3) ? Values[0] + MinimumAngle(Values[1] - Values[0]) * Values[2] : 0;
            case "ln", "log" -> HasArguments(Values, 1) ? Math.log(Values[0]) : 0;
            case "max" -> HasArguments(Values, 2) ? Math.max(Values[0], Values[1]) : 0;
            case "min" -> HasArguments(Values, 2) ? Math.min(Values[0], Values[1]) : 0;
            case "min_angle" -> HasArguments(Values, 1) ? MinimumAngle(Values[0]) : 0;
            case "mod" -> HasArguments(Values, 2) && Values[1] != 0 ? Values[0] % Values[1] : 0;
            case "pow" -> HasArguments(Values, 2) ? Math.pow(Values[0], Values[1]) : 0;
            case "random" -> HasArguments(Values, 2) ? RandomBetween(Values[0], Values[1]) : 0;
            case "random_integer" -> HasArguments(Values, 2) ? RandomInteger(Values[0], Values[1]) : 0;
            case "round" -> HasArguments(Values, 1) ? Math.floor(Values[0] + 0.5) : 0;
            case "sign" -> HasArguments(Values, 1) ? Values[0] > 0 ? 1 : -1 : 0;
            case "sin" -> HasArguments(Values, 1) ? Math.sin(Math.toRadians(Values[0])) : 0;
            case "sqrt" -> HasArguments(Values, 1) ? Math.sqrt(Values[0]) : 0;
            case "tan" -> HasArguments(Values, 1) ? Math.tan(Math.toRadians(Values[0])) : 0;
            case "trunc" -> HasArguments(Values, 1) ? Values[0] < 0 ? Math.ceil(Values[0]) : Math.floor(Values[0]) : 0;
            case "die_roll" -> DieRoll(Values, false);
            case "die_roll_integer" -> DieRoll(Values, true);
            case "pi" -> Math.PI;

            default -> Ease(Function, Values);
        };

        return String.valueOf(Result);
    }

    private static double Ease(String Function, double[] Values) {
        if (!HasArguments(Values, 3)) {
            return 0;
        }

        double Time = Values[2];

        if (Time == 0) {
            return Values[0];
        }
        if (Time == 1) {
            return Values[1];
        }

        Double Progress = switch (Function) {
            case "ease_in_back" -> EaseInBack(Time);
            case "ease_out_back" -> EaseOutBack(Time);
            case "ease_in_out_back" -> EaseInOutBack(Time);

            case "ease_in_bounce" -> EaseInBounce(Time);
            case "ease_out_bounce" -> EaseOutBounce(Time);
            case "ease_in_out_bounce" -> EaseInOutBounce(Time);

            case "ease_in_circ" -> EaseInCircular(Time);
            case "ease_out_circ" -> EaseOutCircular(Time);
            case "ease_in_out_circ" -> EaseInOutCircular(Time);

            case "ease_in_cubic" -> EaseInCubic(Time);
            case "ease_out_cubic" -> EaseOutCubic(Time);
            case "ease_in_out_cubic" -> EaseInOutCubic(Time);

            case "ease_in_elastic" -> EaseInElastic(Time);
            case "ease_out_elastic" -> EaseOutElastic(Time);
            case "ease_in_out_elastic" -> EaseInOutElastic(Time);

            case "ease_in_expo" -> EaseInExponential(Time);
            case "ease_out_expo" -> EaseOutExponential(Time);
            case "ease_in_out_expo" -> EaseInOutExponential(Time);

            case "ease_in_quad" -> EaseInQuadratic(Time);
            case "ease_out_quad" -> EaseOutQuadratic(Time);
            case "ease_in_out_quad" -> EaseInOutQuadratic(Time);

            case "ease_in_quart" -> EaseInQuartic(Time);
            case "ease_out_quart" -> EaseOutQuartic(Time);
            case "ease_in_out_quart" -> EaseInOutQuartic(Time);

            case "ease_in_quint" -> EaseInQuintic(Time);
            case "ease_out_quint" -> EaseOutQuintic(Time);
            case "ease_in_out_quint" -> EaseInOutQuintic(Time);

            case "ease_in_sine" -> EaseInSine(Time);
            case "ease_out_sine" -> EaseOutSine(Time);
            case "ease_in_out_sine" -> EaseInOutSine(Time);

            default -> {
                JavaUnbound.LOGGER.error("NO PATH FOUND");

                yield null;
            }
        };

        return Progress == null ? 0 : Values[0] + (Values[1] - Values[0]) * Progress;
    }

    private static boolean HasArguments(double[] Values, int Count) {
        return Values.length >= Count;
    }

    private static double MinimumAngle(double Angle) {
        double Result = Angle % 360;

        if (Result >= 180) {
            Result -= 360;
        } else if (Result < -180) {
            Result += 360;
        }

        return Result;
    }

    private static double RandomBetween(double First, double Second) {
        double Minimum = Math.min(First, Second);
        double Maximum = Math.max(First, Second);

        if (Minimum == Maximum) {
            return Minimum;
        }

        return Minimum * (1 - ThreadLocalRandom.current().nextDouble()) + Maximum * ThreadLocalRandom.current().nextDouble();
    }

    private static double RandomInteger(double First, double Second) {
        long Minimum = (long) Math.ceil(Math.min(First, Second));
        long Maximum = (long) Math.floor(Math.max(First, Second));

        if (Maximum < Minimum) {
            return 0;
        }

        if (Minimum == Maximum) {
            return Minimum;
        }

        ThreadLocalRandom Random = ThreadLocalRandom.current();
        long Range = Maximum - Minimum + 1;

        if (Range > 0) {
            long Mask = Range - 1;
            long RandomValue = Random.nextLong();

            if ((Range & Mask) == 0) {
                return (RandomValue & Mask) + Minimum;
            }

            long Candidate = RandomValue >>> 1;

            while (Candidate + Mask - (RandomValue = Candidate % Range) < 0) {
                Candidate = Random.nextLong() >>> 1;
            }

            return RandomValue + Minimum;
        }

        long Result;

        do {
            Result = Random.nextLong();
        } while (Result < Minimum || Result > Maximum);

        return Result;
    }

    private static double DieRoll(double[] Values, boolean Integer) {
        if (!HasArguments(Values, 3)) {
            return 0;
        }

        int Count = Math.max(0, (int) Values[0]);
        double Low = Math.min(Values[1], Values[2]);
        double High = Math.max(Values[1], Values[2]);
        double Result = 0;

        for (int Index = 0; Index < Count; Index++) {
            Result += Integer ? RandomInteger(Low, High) : RandomBetween(Low, High);
        }

        return Result;
    }

    private static double EaseInBack(double Time) {
        double Overshoot = 1.70158;

        return (Overshoot + 1) * Time * Time * Time - Overshoot * Time * Time;
    }

    private static double EaseOutBack(double Time) {
        double Overshoot = 1.70158;
        double OffsetTime = Time - 1;

        return 1 + (Overshoot + 1) * OffsetTime * OffsetTime * OffsetTime + Overshoot * OffsetTime * OffsetTime;
    }

    private static double EaseInOutBack(double Time) {
        double Overshoot = 1.70158 * 1.525;

        if (Time < 0.5) {
            double OffsetTime = 2 * Time;

            return OffsetTime * OffsetTime * ((Overshoot + 1) * OffsetTime - Overshoot) / 2;
        }

        double OffsetTime = 2 * Time - 2;

        return (OffsetTime * OffsetTime * ((Overshoot + 1) * OffsetTime + Overshoot) + 2) / 2;
    }

    private static double EaseOutBounce(double Time) {
        double BounceCoefficient = 7.5625;
        double BounceDivisor = 2.75;

        if (Time < 1 / BounceDivisor) {
            return BounceCoefficient * Time * Time;
        }

        if (Time < 2 / BounceDivisor) {
            double AdjustedTime = Time - 1.5 / BounceDivisor;

            return BounceCoefficient * AdjustedTime * AdjustedTime + 0.75;
        }

        if (Time < 2.5 / BounceDivisor) {
            double AdjustedTime = Time - 2.25 / BounceDivisor;

            return BounceCoefficient * AdjustedTime * AdjustedTime + 0.9375;
        }

        double AdjustedTime = Time - 2.625 / BounceDivisor;

        return BounceCoefficient * AdjustedTime * AdjustedTime + 0.984375;
    }

    private static double EaseInBounce(double Time) {
        return 1 - EaseOutBounce(1 - Time);
    }

    private static double EaseInOutBounce(double Time) {
        return Time < 0.5 ? (1 - EaseOutBounce(1 - 2 * Time)) / 2 : (1 + EaseOutBounce(2 * Time - 1)) / 2;
    }

    private static double EaseInCircular(double Time) {
        return 1 - Math.sqrt(1 - Time * Time);
    }

    private static double EaseOutCircular(double Time) {
        return Math.sqrt(1 - (Time - 1) * (Time - 1));
    }

    private static double EaseInOutCircular(double Time) {
        return Time < 0.5 ? (1 - Math.sqrt(1 - 4 * Time * Time)) / 2 : (Math.sqrt(1 - Math.pow(-2 * Time + 2, 2)) + 1) / 2;
    }

    private static double EaseInCubic(double Time) {
        return Time * Time * Time;
    }

    private static double EaseOutCubic(double Time) {
        return 1 - Math.pow(1 - Time, 3);
    }

    private static double EaseInOutCubic(double Time) {
        return Time < 0.5 ? 4 * Time * Time * Time : 1 - Math.pow(-2 * Time + 2, 3) / 2;
    }

    private static double EaseInElastic(double Time) {
        double ElasticPeriod = 2 * Math.PI / 3;

        return -Math.pow(2, 10 * Time - 10) * Math.sin((Time * 10 - 10.75) * ElasticPeriod);
    }

    private static double EaseOutElastic(double Time) {
        double ElasticPeriod = 2 * Math.PI / 3;

        return Math.pow(2, -10 * Time) * Math.sin((Time * 10 - 0.75) * ElasticPeriod) + 1;
    }

    private static double EaseInOutElastic(double Time) {
        double ElasticPeriod = 2 * Math.PI / 4.5;

        return Time < 0.5 ? -Math.pow(2, 20 * Time - 10) * Math.sin((20 * Time - 11.125) * ElasticPeriod) / 2 : Math.pow(2, -20 * Time + 10) * Math.sin((20 * Time - 11.125) * ElasticPeriod) / 2 + 1;
    }

    private static double EaseInExponential(double Time) {
        return Math.pow(2, 10 * Time - 10);
    }

    private static double EaseOutExponential(double Time) {
        return 1 - Math.pow(2, -10 * Time);
    }

    private static double EaseInOutExponential(double Time) {
        return Time < 0.5 ? Math.pow(2, 20 * Time - 10) / 2 : (2 - Math.pow(2, -20 * Time + 10)) / 2;
    }

    private static double EaseInQuadratic(double Time) {
        return Time * Time;
    }

    private static double EaseOutQuadratic(double Time) {
        return 1 - (1 - Time) * (1 - Time);
    }

    private static double EaseInOutQuadratic(double Time) {
        return Time < 0.5 ? 2 * Time * Time : 1 - Math.pow(-2 * Time + 2, 2) / 2;
    }

    private static double EaseInQuartic(double Time) {
        return Time * Time * Time * Time;
    }

    private static double EaseOutQuartic(double Time) {
        return 1 - Math.pow(1 - Time, 4);
    }

    private static double EaseInOutQuartic(double Time) {
        return Time < 0.5 ? 8 * Time * Time * Time * Time : 1 - Math.pow(-2 * Time + 2, 4) / 2;
    }

    private static double EaseInQuintic(double Time) {
        return Time * Time * Time * Time * Time;
    }

    private static double EaseOutQuintic(double Time) {
        return 1 - Math.pow(1 - Time, 5);
    }

    private static double EaseInOutQuintic(double Time) {
        return Time < 0.5 ? 16 * Time * Time * Time * Time * Time : 1 - Math.pow(-2 * Time + 2, 5) / 2;
    }

    private static double EaseInSine(double Time) {
        return 1 - Math.cos(Time * Math.PI / 2);
    }

    private static double EaseOutSine(double Time) {
        return Math.sin(Time * Math.PI / 2);
    }

    private static double EaseInOutSine(double Time) {
        return -(Math.cos(Math.PI * Time) - 1) / 2;
    }
}
