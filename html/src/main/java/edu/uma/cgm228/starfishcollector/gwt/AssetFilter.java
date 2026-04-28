package edu.uma.cgm228.starfishcollector.gwt;

import com.badlogic.gdx.backends.gwt.preloader.DefaultAssetFilter;

public class AssetFilter extends DefaultAssetFilter {
    @Override
    public boolean preload(String file) {
        return !file.endsWith(".png") || !file.endsWith(".ogg") || !file.endsWith(".jpg");
    }
}
