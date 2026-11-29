package org.firstinspires.ftc.teamcode.TeleOperations;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Hardware.DCMotor;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;

@TeleOp
public class TurretOP extends OpMode {
    private Turret turret = new Turret();
    private final DCMotor intakeMotorLeft = new DCMotor();
    private final DCMotor intakeMotorRight = new DCMotor();
    private final DCMotor shootingMotor = new DCMotor();
    private double range = 50;
    @Override
    public void init() {
        // turret.init(hardwareMap);
        intakeMotorLeft.init(hardwareMap, "intakeMotorLeft", false, 5, 5);
        intakeMotorRight.init(hardwareMap, "intakeMotorRight", false, 5, 5);
        shootingMotor.init(hardwareMap, "shootingMotor", true, 65, 5);
        intakeMotorRight.reverseDirection();
        turret.init(hardwareMap);
    }

    @Override
    public void loop() {
        shootingMotor.decrementDebounce();
        if (gamepad1.right_bumper) {
            shootingMotor.changePercentSpeed(1);
        } else if (gamepad1.left_bumper) {
            shootingMotor.changePercentSpeed(-1);
        };

        if (gamepad1.a) {
            intakeMotorLeft.setPercentSpeed(intakeMotorLeft.getCurrPercentSpeed());
            intakeMotorLeft.runMotor(intakeMotorLeft.getTprNormal());
        }

        if (gamepad1.b) {
            intakeMotorRight.setPercentSpeed(intakeMotorRight.getCurrPercentSpeed());
            intakeMotorRight.runMotor(intakeMotorRight.getTprNormal());
        }

        if (gamepad1.y) {
            shootingMotor.setPercentSpeed(shootingMotor.getCurrPercentSpeed());
            shootingMotor.runMotor(shootingMotor.getTprNormal());
        }
        if (!gamepad1.a && !gamepad1.y && !gamepad1.b) {
            shootingMotor.stopMotor();
            intakeMotorLeft.stopMotor();
            intakeMotorRight.stopMotor();
        }

        double desiredAngle = 0;
        if (gamepad1.left_trigger > 0) {
            desiredAngle = gamepad1.left_trigger * range;
        } else if (gamepad1.right_trigger > 0) {
            desiredAngle = -1 * gamepad1.right_trigger * range;
        }
        turret.turnTurret(desiredAngle, telemetry);

        telemetry.addData("max speed (tps)", shootingMotor.getMaxTps());
        telemetry.addData("current speed (tps)", shootingMotor.getTpsSpeed());
        telemetry.addData("error", shootingMotor.getError());
        telemetry.addData("curr percent", shootingMotor.getCurrPercentSpeed());
        telemetry.update();
    }
}
