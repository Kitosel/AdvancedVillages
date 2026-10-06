package pl.kiosel.villages.data.village.features;

import pl.kiosel.villages.AdvancedVillages;

import java.util.HashSet;
import java.util.Set;

public class FeatureManager {

    private final AdvancedVillages plugin;
    private final Set<Feature> features = new HashSet<>();

    public FeatureManager(AdvancedVillages plugin) {
        this.plugin = plugin;
    }

    private void register() {
        features.add(null);
    }

    public void enableAllFeatures() {
        for (Feature feature : features)
            feature.enable();
    }

    public void disableAllFeatures() {
        for (Feature feature : features)
            feature.disable();
    }

    public void reloadAllFeatures() {
        for (Feature feature : features)
            feature.reload();
    }

}
