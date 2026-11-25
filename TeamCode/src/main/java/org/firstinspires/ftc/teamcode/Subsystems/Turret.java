    package org.firstinspires.ftc.teamcode.Subsystems;

    import com.qualcomm.robotcore.hardware.HardwareMap;

    import org.firstinspires.ftc.robotcore.external.Telemetry;
    import org.firstinspires.ftc.teamcode.Hardware.DCMotor;

    public class Turret {
        private DCMotor turretMotor;
        private final int gearRatio = 3;


        private double fieldMaxLength = 141.5;
        private double fieldHalfLength = fieldMaxLength/2;
        private double boxHalfLength = fieldMaxLength/12;
        private double redTeamXCoord = fieldHalfLength - boxHalfLength;

        private double blueTeamXCoord = fieldHalfLength + boxHalfLength;

        private final double redTY = fieldHalfLength + boxHalfLength;
        private final double redBY = fieldHalfLength - boxHalfLength;
        private double BlueTY = redTY;
        private double BlueBY = redBY;
        //MIguel miguel miguel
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
            double angleTicks = angleDegrees/360 * turretMotor.getTpr()*gearRatio;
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
        public double autoAim(boolean isRed,double  robotX, double robotY, double targetX, double topTargetY, double bottomTargetY){
            //double angle = 0;
            double distanceX = (targetX - robotX);
            double distanceTopY = (topTargetY - robotY);
            double robotDistanceTop = Math.sqrt((distanceTopY*distanceTopY) + (distanceX*distanceX));
            double distanceBottomY = (bottomTargetY - robotY);
            double robotDistanceBottom = Math.sqrt((distanceBottomY*distanceBottomY)+(distanceX*distanceX));
//                if(robotDistanceBottom > robotDistanceTop){
//                    angle = Math.atan2(distanceTopY, distanceX);
//                }else{angle = Math.atan2(distanceBottomY, distanceX);}
            double angle = robotDistanceBottom > robotDistanceTop ? Math.atan2(distanceTopY, distanceX) : Math.atan2(distanceBottomY, distanceX);
            //My favorite onigiri from Maruichi is mustard green 🤤🤤
            //Our team used to be 25% percent Chinese, after the post season genocide the percentage dropped to a record low of 0%, The percentage of Indians in the team went up 15%.
            //The white population doubled
            //Persian population in new season (~15%)
            //Syrian population in exile (About 1)

            return angle;
        }
        public void stopTurretMotor() {
            turretMotor.stopMotor();
        }
    }
