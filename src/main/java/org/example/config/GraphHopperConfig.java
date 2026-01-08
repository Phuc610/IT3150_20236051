package org.example.config;

import com.graphhopper.GraphHopper;
import com.graphhopper.config.CHProfile;
import com.graphhopper.config.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphHopperConfig {

    @Value("${graphhopper.osm-file}")
    private String osmFile;

    @Value("${graphhopper.graph-cache}")
    private String graphCache;

    @Value("${graphhopper.profile.name:car}")
    private String profileName;

    @Value("${graphhopper.profile.vehicle:car}")
    private String vehicle;

    @Value("${graphhopper.profile.weighting:custom}")
    private String weighting;

    @Bean
    public GraphHopper graphHopper() {
        GraphHopper hopper = new GraphHopper()
                .setOSMFile(osmFile)
                .setGraphHopperLocation(graphCache)
                .setProfiles(
                        new Profile(profileName)
                                .setVehicle(vehicle)
                                .setWeighting(weighting)
                );

        hopper.getCHPreparationHandler().setCHProfiles(new CHProfile(profileName));
        hopper.importOrLoad();
        return hopper;
    }
}

