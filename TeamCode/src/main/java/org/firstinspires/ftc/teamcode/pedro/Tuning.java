package org.firstinspires.ftc.teamcode.pedro;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.MecanumTuner;

import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;

import org.firstinspires.ftc.teamcode.pedro.procedures.MecanumTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.ThreeWheelTuner;

public class Tuning {
    @Tuner
    public static Procedure mecanumTuner() {
        return new MecanumTuner();
    }

    @Tuner
    public static Procedure threeWheelTuner() {
        return new ThreeWheelTuner();
    }
    // Tuners go here
<<<<<<< HEAD
    @Tuner
    public static Procedure mecanumTuner() {
        return new MecanumTuner();
    }
=======
>>>>>>> be6dc1d5456328336cd1a362e07a0e4dfd5c6cec

}
