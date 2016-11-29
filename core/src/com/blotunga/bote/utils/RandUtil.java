/*
 * Copyright (C) 2014-2016 Blotunga
 *
 * This file is part of the Birth of the Empires project.
 *
 * Licensed under Mozilla Public License, v. 2.0. (the "License").
 * You may not use this file except in compliance with
 * the License. You may obtain a copy of the License at:
 *
 * http://mozilla.org/MPL/2.0/
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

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

    /** Returns a random number between 0 (inclusive) and the specified value (inclusive). */
    static public int random (int range) {
        return nextInt(range + 1);
    }

    public static int nextInt(int n) {
        RandomXS128 rnd = randomNumberGenerator;
        if (rnd == null)
            rnd = initRNG();
        return rnd.nextInt(n);
    }
}
