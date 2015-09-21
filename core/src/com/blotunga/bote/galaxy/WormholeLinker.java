package com.blotunga.bote.galaxy;

import com.badlogic.gdx.utils.ObjectSet;
import com.blotunga.bote.constants.WormholeLinkType;
import com.blotunga.bote.utils.IntPoint;

public class WormholeLinker {
    private IntPoint target;
    private WormholeLinkType linktype;
    private ObjectSet<String> exploredBy;

    public WormholeLinker() {
        target = null;
        linktype = WormholeLinkType.LINK_NONE;
        exploredBy = new ObjectSet<String>();
    }

    public IntPoint getTarget() {
        return target;
    }

    public void setTarget(IntPoint target) {
        this.target = target;
    }

    public WormholeLinkType getLinktype() {
        return linktype;
    }

    public void setLinktype(WormholeLinkType linktype) {
        this.linktype = linktype;
    }

    public boolean isExplored(String race) {
        return exploredBy.contains(race);
    }

    public void explore(String race) {
        exploredBy.add(race);
    }
}
