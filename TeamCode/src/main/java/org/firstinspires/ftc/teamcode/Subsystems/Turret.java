    package org.firstinspires.ftc.teamcode.Subsystems;

    import com.qualcomm.robotcore.hardware.HardwareMap;

    import org.firstinspires.ftc.robotcore.external.Telemetry;
    import org.firstinspires.ftc.teamcode.Hardware.DCMotor;

    public class Turret {
        private DCMotor turretMotor;
        private final int gearRatio = 3;
        final double power = 0.7;
        double prevErr = 0;

        public void init(HardwareMap hwMap) {
            turretMotor = new DCMotor();
            turretMotor.init(hwMap, "turretMotor", true, 0);
            turretMotor.resetEncoder();
        }

        public void resetEncoder() {
            turretMotor.resetEncoder();
        }

        public void turnTurret(double angleDegrees, Telemetry tm){
            double angleTicks = angleDegrees/360 * turretMotor.getTpr()*3;
            // deg big *(1 rev big / 360 deg big)
            double error = angleTicks - turretMotor.getPosition();
            tm.addData("error", error);
            tm.addData("currentTicks", turretMotor.getPosition());
            tm.addData("desiredTicks", angleTicks);
            tm.addData("tpr", turretMotor.getTpr());
            tm.addData("angle", angleTicks/turretMotor.getTpr() * 360);

            final double kp = 2.5;

            double percentSpeed = kp * error;
            //double targetPosition = turretMotor.getPosition() + changePosition;
            //targetPosition = Math.max(Math.min(targetPosition, Integer.MAX_VALUE), Integer.MIN_VALUE);
            percentSpeed = Math.max(Math.min(percentSpeed, 100), -100);
            //turretMotor.setPositionTicks((int)targetPosition);

            //if (!turretMotor.getMode().equals("runToPosition"))turretMotor.setMode("runToPosition");
            //tm.addData("targetTicks", targetPosition);
            //turretMotor.setPower(power);

            turretMotor.setPercentSpeed(percentSpeed);
            turretMotor.runMotor(turretMotor.getTprTurn());
            prevErr = error;
        }

        public void stopTurretMotor() {
            turretMotor.stopMotor();
        }
    }
