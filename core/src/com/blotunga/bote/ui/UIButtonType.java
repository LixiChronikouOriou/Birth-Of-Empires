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

package com.blotunga.bote.ui;

import com.badlogic.gdx.scenes.scene2d.EventListener;
import com.blotunga.bote.ui.screens.DiplomacyScreen;
import com.blotunga.bote.ui.screens.EmpireScreen;
import com.blotunga.bote.ui.screens.IntelScreen;
import com.blotunga.bote.ui.screens.OptionsScreen;
import com.blotunga.bote.ui.screens.ResearchScreen;
import com.blotunga.bote.ui.screens.SystemBuildScreen;
import com.blotunga.bote.ui.screens.TradeScreen;
import com.blotunga.bote.ui.screens.UniverseRenderer;

public enum UIButtonType {
    OPTIONS("BTN_OPTIONS", new UIButtonListeners(OptionsScreen.class)),
    GALAXY_MAP_BUTTON("BTN_GALAXY", new UIButtonListeners(UniverseRenderer.class)),
    SYSTEM_VIEW_BUTTON("BTN_SYSTEM", new UIButtonListeners(SystemBuildScreen.class)),
    RESEARCH_BUTTON("BTN_RESEARCH", new UIButtonListeners(ResearchScreen.class)),
    INTELLIGENCE_BUTTON("BTN_SECURITY", new UIButtonListeners(IntelScreen.class)),
    DIPLOMACY_BUTTON("BTN_DIPLOMACY", new UIButtonListeners(DiplomacyScreen.class)),
    TRADE_BUTTON("BTN_TRADE", new UIButtonListeners(TradeScreen.class)),
    EMPIRE_OVERVIEW_BUTTON("BTN_EMPIRE", new UIButtonListeners(EmpireScreen.class)),
    END_TURN("BTN_ROUNDEND", new UIButtonListeners.EndTurnButtonListener());

    private String label;
    private EventListener listener;

    UIButtonType(String label, EventListener listener) {
        this.label = label;
        this.listener = listener;
    }

    public String getLabel() {
        return label;
    }

    public EventListener getListener() {
        return listener;
    }
}
