package com.example.spot.resource;

import com.example.spot.dto.SpotDto;
import com.example.spot.repository.SpotRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Path("/spots")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class SpotResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(SpotResource.class);

    @Inject
    SpotRepository spotRepository;

    @GET
    public List<SpotDto> getSpots() {
        try {
            List<SpotDto> spots = spotRepository.findAll();
            LOGGER.warn("[SPOT] getSpots returned " + spots.size() + " spots");
            return spots;
        } catch (Exception e) {
            LOGGER.error("[SPOT] getSpots failed: " + e.getMessage(), e);
            throw e;
        }
    }

    @GET
    @Path("/{spotId}")
    public SpotDto getSpot(@PathParam("spotId") String spotId) {
        try {
            return spotRepository.findById(spotId)
                    .orElseThrow(() -> {
                        LOGGER.warn("[SPOT] spot not found: " + spotId);
                        return new NotFoundException("Spot not found: " + spotId);
                    });
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("[SPOT] getSpot failed for spotId=" + spotId + ": " + e.getMessage(), e);
            throw e;
        }
    }
}
