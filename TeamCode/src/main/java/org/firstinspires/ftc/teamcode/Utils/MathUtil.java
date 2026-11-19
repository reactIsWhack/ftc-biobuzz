package org.firstinspires.ftc.teamcode.Utils;

public class MathUtil {
    public static double normalizeAngle(double angle) {
        if (angle > 180) return angle - 360;
        if (angle < -180) return angle + 360;
        return angle;
    }
}
