package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Hardware.DCMotor;

public class Intake {
    private final DCMotor intakeMotorLeft = new DCMotor();
    private final DCMotor intakeMotorRight = new DCMotor();
    private final double kpIntake = 5;

    public void init(HardwareMap hardwareMap, double initPercentSpeed) {
        intakeMotorLeft.init(hardwareMap, "intakeMotorLeft", false, initPercentSpeed, kpIntake);
        intakeMotorRight.init(hardwareMap, "intakeMotorRight", false, initPercentSpeed, kpIntake);
        intakeMotorRight.reverseDirection();
    }

    public void runIntake(double percentSpeed) {
//        intakeMotorLeft.setPower(percentSpeed);
//        intakeMotorRight.setPower(-percentSpeed);
        if(percentSpeed > 0){
            intakeMotorLeft.setPower(0.1);
            intakeMotorRight.setPower(-0.1);
        }else{
            intakeMotorLeft.setPower(-0.1);
            intakeMotorRight.setPower(0.1);
        }
    //    intakeMotorLeft.runMotor(intakeMotorLeft.getTprNormal());
      //  intakeMotorRight.runMotor(-intakeMotorRight.getTprNormal());
    }

    public void stopIntake() {
        intakeMotorLeft.stopMotor();
        intakeMotorRight.stopMotor();
    }
}
