package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Hardware.DCMotor;

public class Intake {
    private final DCMotor intakeMotorLeft = new DCMotor();
    private final DCMotor intakeMotorRight = new DCMotor();

    public void init(HardwareMap hardwareMap, double initPercentSpeed) {
        intakeMotorLeft.init(hardwareMap, "intakeMotorLeft", false, initPercentSpeed);
        intakeMotorRight.init(hardwareMap, "intakeMotorRight", false, initPercentSpeed);
        intakeMotorRight.reverseDirection();
    }

    public void runIntake(double percentSpeed) {
        intakeMotorLeft.setPercentSpeed(percentSpeed);
        intakeMotorRight.setPercentSpeed(percentSpeed);
        intakeMotorLeft.runMotor(intakeMotorLeft.getTprNormal());
        intakeMotorRight.runMotor(intakeMotorRight.getTprNormal());
    }

    public void stopIntake() {
        intakeMotorLeft.stopMotor();
        intakeMotorRight.stopMotor();
    }
}
