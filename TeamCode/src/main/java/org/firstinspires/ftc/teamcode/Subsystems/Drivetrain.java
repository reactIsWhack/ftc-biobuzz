package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Hardware.ControlHubIMU;
import org.firstinspires.ftc.teamcode.Hardware.DCMotor;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.Utils.ConstantsUtil;

public class Drivetrain {
    /*
    DISCLAIMER
    positive power --> backwards
    negative power --> forwards
    */

    final private DCMotor rearLeftMotor = new DCMotor();
    final private DCMotor rearRightMotor = new DCMotor();
    final private DCMotor frontLeftMotor = new DCMotor();
    final private DCMotor frontRightMotor = new DCMotor();
    final private ControlHubIMU imu = new ControlHubIMU();
    final private double kpDrivetrain = 5;
    private Telemetry telemetry;

    public void init(HardwareMap hardwareMap, Telemetry telemetry) {
        rearLeftMotor.init(hardwareMap, "rearLeft", false, 0, kpDrivetrain);
        rearRightMotor.init(hardwareMap, "rearRight", false, 0, kpDrivetrain);
        frontLeftMotor.init(hardwareMap, "frontLeft", false, 0, kpDrivetrain);
        frontRightMotor.init(hardwareMap, "frontRight", false, 0, kpDrivetrain);
        this.telemetry = telemetry;

        // reverse left side motors so that left and right motors spin in the same direction given positive or negative power
        rearLeftMotor.reverseDirection();
        frontLeftMotor.reverseDirection();

        imu.init(hardwareMap);

    }

    public double[] adjustXYCentricDrive(double left_y, double left_x) {
        if (left_y == 0 && left_x == 0) {
            return new double[]{0, 0};
        }
        double robotHeading = imu.getRobotHeading();

        double joystickAngle = (Math.atan2(-left_y, left_x)) - (Math.PI / 2);
        if (joystickAngle < 0) joystickAngle += (2 * Math.PI);
        telemetry.addData("joystickAngle", Math.toDegrees(joystickAngle));
        telemetry.addData("robotHeading", Math.toDegrees(robotHeading));

        double theta = joystickAngle - robotHeading;
        double percent = 35;
        double newX = Math.sin(theta) * (percent/100);
        double newY = -1 * Math.cos(theta) * (percent/100);
        telemetry.addData("theta", Math.toDegrees(theta));
        telemetry.addData("new x", newX);
        telemetry.addData("new y", newY);
        return new double[]{newY, newX};
    }

    public void drive(double left_y, double left_x, double turn) {
        //double[] newXY = adjustXYCentricDrive(left_y, left_x);
        //double fwd = newXY[0];
        //double str = newXY[1];
        //double fwd = left_y;
        //double str = left_x;
        double fwd = left_y;
        double str = -left_x;
        double maxPower = Math.max(1, Math.abs(fwd) + Math.abs(str) + Math.abs(turn));

        telemetry.addData("fwd", fwd);
        telemetry.addData("str", str);
        telemetry.addData("max power", maxPower);
        double maxPercent = 0.65;
        double fl = (fwd + str + turn)/maxPower * maxPercent * 100;
        double fr = (fwd - str - turn)/maxPower * maxPercent * 100;
        double bl = (fwd - str + turn)/maxPower * maxPercent * 100;
        double br = (fwd + str - turn)/maxPower * maxPercent * 100;

        telemetry.addData("fl", fl);
        telemetry.addData("fr", fr);
        telemetry.addData("bl", bl);
        telemetry.addData("br", br);

        // set percentages
        frontLeftMotor.setPercentSpeed(fl);
        frontRightMotor.setPercentSpeed(fr);
        rearLeftMotor.setPercentSpeed(bl);
        rearRightMotor.setPercentSpeed(br);
//
//        // run motors
        frontLeftMotor.runMotor(frontLeftMotor.getTprNormal());
        frontRightMotor.runMotor(frontRightMotor.getTprNormal());
        rearLeftMotor.runMotor(rearLeftMotor.getTprNormal());
        rearRightMotor.runMotor(rearRightMotor.getTprNormal());
        //frontLeftMotor.setPower(fl);
        //frontRightMotor.setPower(fr);
        //rearRightMotor.setPower(br);
        //rearLeftMotor.setPower(bl);
    }

    public void driveFL(double power) {
        rearRightMotor.setPercentSpeed(power*100);
        frontLeftMotor.setPercentSpeed(power*100);
        rearRightMotor.runMotor(rearRightMotor.getTprNormal());
        frontLeftMotor.runMotor(frontLeftMotor.getTprNormal());
    }
}