
package org.firstinspires.ftc.teamcode.pedro.procedures;

import com.pedropathing.tuning.autotune.*;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

public class FlywheelTuner extends Procedure {

    // =====================================
    // CONFIGURATION
    // =====================================

    private static final String MOTOR_NAME = "flywheel";

    private static final double TICKS_PER_REV = 28.0;
    private static final double TARGET_RPM = 5700.0;

    private static final double BASE_POWER = 0.50;
    private static final double RELAY_AMPLITUDE = 0.15;
    private static final double HYSTERESIS = 50.0;

    private static final int CYCLES_TO_COLLECT = 6;
    private static final int TIMEOUT_SECONDS = 30;

    // =====================================
    // RESULTS
    // =====================================

    private double kP = 0;
    private double kI = 0;
    private double kD = 0;
    private double kF = 0;

    private double Ku = 0;
    private double Tu = 0;

    private int collectedCycles = 0;

    public FlywheelTuner() {
        super(
                "Flywheel PIDF Tuner",
                "Automatically calculates flywheel PIDF values."
        );
    }

    // =====================================
    // PROCEDURE
    // =====================================

    @Override
    public void run() throws InterruptedException {

        // Run the FTC hardware OpMode
        runOpMode(new FlywheelTest());

        // Publish results to Pedro AutoTune
        result("Cycles Collected", collectedCycles);

        if (collectedCycles >= 3) {

            result("Ultimate Gain", Ku);
            result("Ultimate Period", Tu);

            result("kP", kP);
            result("kI", kI);
            result("kD", kD);
            result("kF", kF);

            code(
                    Language.JAVA,
                    "public static double kP = " + kP + ";\n" +
                            "public static double kI = " + kI + ";\n" +
                            "public static double kD = " + kD + ";\n" +
                            "public static double kF = " + kF + ";"
            );

        } else {
            result("Status", "Not enough oscillation cycles");
        }
    }

    // =====================================
    // HARDWARE TUNING OPMODE
    // =====================================

    private class FlywheelTest extends TuningOpMode<Void> {

        public FlywheelTest() {
            super(
                    "Flywheel PIDF Test",
                    "Relay feedback test for flywheel PIDF.",
                    true
            );
        }

        @Override
        protected Void runTuningOpMode() {

            DcMotorEx motor = (DcMotorEx)
                    hardwareMap.dcMotor.get(MOTOR_NAME);

            double targetVelocity =
                    (TARGET_RPM / 60.0) * TICKS_PER_REV;

            double highPower =
                    BASE_POWER + RELAY_AMPLITUDE;

            double lowPower =
                    BASE_POWER - RELAY_AMPLITUDE;

            if (highPower > 1.0 || lowPower < 0.0) {
                return null;
            }

            double[] periods =
                    new double[CYCLES_TO_COLLECT];

            double[] amplitudes =
                    new double[CYCLES_TO_COLLECT];

            boolean highOutput = true;
            boolean firstCrossing = true;

            double previousVelocity = 0;

            double cycleMax = Double.NEGATIVE_INFINITY;
            double cycleMin = Double.POSITIVE_INFINITY;

            long previousCrossing = 0;

            try {

                motor.setMode(
                        DcMotor.RunMode.RUN_WITHOUT_ENCODER
                );

                motor.setZeroPowerBehavior(
                        DcMotor.ZeroPowerBehavior.FLOAT
                );

                waitForStart();

                if (isStopRequested()) {
                    return null;
                }

                long startTime = System.nanoTime();

                motor.setPower(highPower);

                while (opModeIsActive() &&
                        collectedCycles < CYCLES_TO_COLLECT) {

                    double elapsed =
                            (System.nanoTime() - startTime) / 1e9;

                    if (elapsed > TIMEOUT_SECONDS) {
                        break;
                    }

                    double velocity = motor.getVelocity();

                    // Relay controller
                    if (velocity < targetVelocity - HYSTERESIS) {
                        highOutput = true;
                    } else if (
                            velocity > targetVelocity + HYSTERESIS
                    ) {
                        highOutput = false;
                    }

                    motor.setPower(
                            highOutput ? highPower : lowPower
                    );

                    // Track velocity extremes
                    cycleMax = Math.max(cycleMax, velocity);
                    cycleMin = Math.min(cycleMin, velocity);

                    // Detect upward target crossing
                    if (
                            previousVelocity < targetVelocity &&
                                    velocity >= targetVelocity
                    ) {

                        long now = System.nanoTime();

                        if (!firstCrossing) {

                            double period =
                                    (now - previousCrossing) / 1e9;

                            double amplitude =
                                    (cycleMax - cycleMin) / 2.0;

                            if (period > 0.05 && amplitude > 1.0) {

                                periods[collectedCycles] = period;

                                amplitudes[collectedCycles] =
                                        amplitude;

                                collectedCycles++;
                            }
                        }

                        firstCrossing = false;
                        previousCrossing = now;

                        cycleMax = velocity;
                        cycleMin = velocity;
                    }

                    previousVelocity = velocity;

                    try {
                        Thread.sleep(20);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }

            } finally {

                motor.setPower(0);

            }

            // =====================================
            // CALCULATE PIDF
            // =====================================

            if (collectedCycles < 3) {
                return null;
            }

            double totalPeriod = 0;
            double totalAmplitude = 0;

            for (int i = 0; i < collectedCycles; i++) {

                totalPeriod += periods[i];
                totalAmplitude += amplitudes[i];

            }

            Tu = totalPeriod / collectedCycles;

            double averageAmplitude =
                    totalAmplitude / collectedCycles;

            // Ultimate gain
            Ku =
                    (4.0 * RELAY_AMPLITUDE) /
                            (Math.PI * averageAmplitude);

            // Ziegler-Nichols PID
            kP = 0.6 * Ku;

            double Ti = 0.5 * Tu;
            double Td = 0.125 * Tu;

            kI = kP / Ti;
            kD = kP * Td;

            // Approximate feedforward
            kF = BASE_POWER / targetVelocity;

            return null;
        }
    }
}
