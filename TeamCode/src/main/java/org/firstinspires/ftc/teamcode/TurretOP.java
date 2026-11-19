package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.MotorControl.DCMotor;
import org.firstinspires.ftc.teamcode.Subsystems.Turret;
import org.firstinspires.ftc.teamcode.Utils.FileUtil;

@TeleOp
public class TurretOP extends OpMode {
    private Turret turret;
    private final DCMotor intakeMotorLeft = new DCMotor();
    private DCMotor intakeMotorRight;
    private final DCMotor turretMotor = new DCMotor();
    @Override
    public void init() {
        // turret.init(hardwareMap);
        intakeMotorLeft.init(hardwareMap, "intakeMotorLeft", false, 3);
        // intakeMotorRight.init(hardwareMap, "intakeMotorRight");
        turretMotor.init(hardwareMap, "turretMotor", true, 60);
    }

    @Override
    public void loop() {
        // turret.rotateToTargetAngle(80);
        turretMotor.decrementDebounce();
        if (gamepad1.right_bumper) {
            turretMotor.changePercentSpeed(1);
        } else if (gamepad1.left_bumper) {
            turretMotor.changePercentSpeed(-1);
        };

        if (gamepad1.a) {
            intakeMotorLeft.runMotor();
        }
        if (gamepad1.y) {
            turretMotor.runMotor();
        }
        if (!gamepad1.a && !gamepad1.y) {
            turretMotor.setPercentSpeed(0);
            intakeMotorLeft.setPercentSpeed(0);
            turretMotor.runMotor();
            intakeMotorLeft.runMotor();
        }

        telemetry.addData("max speed (tps)", turretMotor.getMaxTps());
        telemetry.addData("target velocity (tps)", turretMotor.getTargetVelocity());
        telemetry.addData("current speed (tps)", turretMotor.getTpsSpeed());
        telemetry.addData("error", turretMotor.getError());
        telemetry.addData("dv", turretMotor.getDv());
        telemetry.addData("measured vel", turretMotor.getMeasuredVel());
        telemetry.update();
    }

    @Override
    public void stop() {
        //FileUtil.writeMotorTicks(turret.getTurretMotorTicks());
    }
}
