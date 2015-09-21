package com.blotunga.bote.utils;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.RandomXS128;
import com.blotunga.bote.constants.GameConstants;

public class RandUtil {
    private static RandomXS128 randomNumberGenerator;

    private static synchronized RandomXS128 initRNG() {
        MathUtils.random();
        RandomXS128 rnd = randomNumberGenerator;
        return (rnd == null) ? (randomNumberGenerator = GameConstants.randomSeed == 0 ? new RandomXS128()
                : new RandomXS128(GameConstants.randomSeed)) : rnd;
    }

    public static double random() {
        RandomXS128 rnd = randomNumberGenerator;
        if (rnd == null)
            rnd = initRNG();
        return rnd.nextDouble();
    }

    public static int nextInt(int n) {
        RandomXS128 rnd = randomNumberGenerator;
        if (rnd == null)
            rnd = initRNG();
        return rnd.nextInt(n);
    }
}
