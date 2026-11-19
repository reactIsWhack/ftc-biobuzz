    package org.firstinspires.ftc.teamcode.Subsystems;

    import com.qualcomm.robotcore.hardware.HardwareMap;

    import org.firstinspires.ftc.teamcode.MotorControl.DCMotor;
    import org.firstinspires.ftc.teamcode.Utils.FileUtil;
    import org.firstinspires.ftc.teamcode.Utils.MathUtil;

    public class Turret {
        private int tickCnt;
        private DCMotor turretMotor;
        private final int gearRatio = 3;

        public void init(HardwareMap hwMap) {
            tickCnt = FileUtil.readMotorTicks();
            turretMotor = new DCMotor();
            // turretMotor.init(hwMap, "turretMotor");
        }

        public void rotateToTargetAngle(double targetAngle) {
            targetAngle = MathUtil.normalizeAngle(targetAngle);

            tickCnt += turretMotor.getTickCnt();
            double thetaInput = (tickCnt * 360) / turretMotor.getTpr();
            double rawThetaOutput = -thetaInput / gearRatio;
            double thetaOutput = (rawThetaOutput - Math.floor(rawThetaOutput/360) * 360); // convert rawThetaOutput to be in the range [0, 360)
            thetaOutput = MathUtil.normalizeAngle(thetaOutput);

            double error = targetAngle - thetaOutput;
            error = MathUtil.normalizeAngle(error);
            double kp = 0.5;
            double percentSpeed = -kp * error;
            percentSpeed = Math.max(Math.min(100, percentSpeed), -100);
            // set motor speed to percentSpeed
            turretMotor.runMotor();
        }

        public int getTurretMotorTicks() {
            return turretMotor.getTickCnt();
        }
    }
