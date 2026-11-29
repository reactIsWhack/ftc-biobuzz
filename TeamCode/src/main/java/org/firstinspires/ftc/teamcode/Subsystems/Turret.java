    package org.firstinspires.ftc.teamcode.Subsystems;

    import com.qualcomm.robotcore.hardware.HardwareMap;
    import com.qualcomm.robotcore.util.ElapsedTime;

    import org.firstinspires.ftc.robotcore.external.Telemetry;
    import org.firstinspires.ftc.teamcode.Hardware.DCMotor;

    public class Turret {
        private DCMotor headingMotor;
        private final double kpShootingMotor = 3;
        private double defaultShootingSpeed = 55;


        private DCMotor shootingMotor = new DCMotor();
        private Intake intake = new Intake();
        private ElapsedTime runtime = new ElapsedTime();
        private double shootingMotorWarmUpSec = 1;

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
        private final double kpHeadingMotor = 0.5;
        double prevErr = 0;

        double d1 = 47;
        double power1 = 59;
        double d2 = 41;
        double power2 = 58;
        double d3 = 36;
        double power3 = 58;
        double d4 = 30;
        double power4 = 54;
        double d5 = 24;
        double power5 = 53;


        public void init(HardwareMap hwMap) {
            headingMotor = new DCMotor();
            headingMotor.init(hwMap, "headingMotor", true, 0, kpHeadingMotor);
            headingMotor.resetEncoder();
            shootingMotor.init(hwMap, "shootingMotor", true, defaultShootingSpeed, kpShootingMotor);
        }

        public void resetEncoder() {
            headingMotor.resetEncoder();
        }

        public void turnTurret(double angleDegrees, Telemetry tm){
            double angleTicks = angleDegrees/360 * headingMotor.getTpr()*gearRatio;
            // deg big *(1 rev big / 360 deg big)
            double error = angleTicks - headingMotor.getPosition();
            tm.addData("error", error);
            tm.addData("currentTicks", headingMotor.getPosition());
            tm.addData("desiredTicks", angleTicks);
            tm.addData("tpr", headingMotor.getTpr());
            tm.addData("angle", angleTicks/headingMotor.getTpr() * 360);

            final double kp = 2.5;

            double percentSpeed = kp * error;
            //double targetPosition = headingMotor.getPosition() + changePosition;
            //targetPosition = Math.max(Math.min(targetPosition, Integer.MAX_VALUE), Integer.MIN_VALUE);
            percentSpeed = Math.max(Math.min(percentSpeed, 100), -100);
            //headingMotor.setPositionTicks((int)targetPosition);

            //if (!headingMotor.getMode().equals("runToPosition"))headingMotor.setMode("runToPosition");
            //tm.addData("targetTicks", targetPosition);
            //headingMotor.setPower(power);

            headingMotor.setPercentSpeed(percentSpeed);
            headingMotor.runMotor(headingMotor.getTprTurn());
            prevErr = error;


        }
        public double autoAim(boolean isRed,double  robotX, double robotY, double targetX, double topTargetY, double bottomTargetY){
            //double angle = 0;
            //Rishon made ts btw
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
            //Our team used to be 25% percent Chinese, after the season the percentage dropped to a record low of 0%, The percentage of Indians in the team went up 15%.
            //The white population doubled
            //Persian population in new season (~15%)
            //Syrian population in exile (About 1)

            return angle;
        }
        public void Shoot(double power){
            if (runtime.seconds() >= shootingMotorWarmUpSec) intake.runIntake(0.2);
            shootingMotor.setPercentSpeed(shootingMotor.getCurrPercentSpeed());
            shootingMotor.runMotor(shootingMotor.getTprNormal());
        }
        public void stopShoot(double power){
                shootingMotor.setPercentSpeed(0);
            }

        public void fire(double power){
            shootingMotor.setPercentSpeed(shootingMotor.getCurrPercentSpeed());
            shootingMotor.runMotor(shootingMotor.getTprNormal());
        }
        public double powerAutoAdjuster(boolean isRed,double  robotX, double robotY, double targetX, double topTargetY, double bottomTargetY) {
            double distanceX = (targetX - robotX);
            double distanceTopY = (topTargetY - robotY);
            double robotDistanceTop = Math.sqrt((distanceTopY * distanceTopY) + (distanceX * distanceX));
            double distanceBottomY = (bottomTargetY - robotY);
            double robotDistanceBottom = Math.sqrt((distanceBottomY * distanceBottomY) + (distanceX * distanceX));
            double distance;
            if (robotDistanceTop < robotDistanceBottom) {
                distance = robotDistanceTop;
            } else {
                distance = robotDistanceBottom;
            }

            if(distance >= d2) {
                double m = ((power2-power1)/(d2-d1));
                double power = m*(distance-d1) + power1;
            }else if(distance >= d3){
                double m = ((power3-power2)/(d3-d2));
                double power = m*(distance-d2) + power2;
            }else if(distance >= d4){
                double m = ((power4-power3)/(d4-d3));
                double power = m*(distance-d3) + power3;
            }else if(distance >= d5){
                double m = ((power5-power4)/(d5-d4));
                double power = m*(distance-d4) + power4;
                }
            return power;
        }



        public void stopheadingMotor() {
            headingMotor.stopMotor();
        }
    }
