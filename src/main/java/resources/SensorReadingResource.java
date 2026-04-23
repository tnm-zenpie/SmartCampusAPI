package resources;

import database.DataStore;
import models.Sensor;
import models.SensorReading;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public class SensorReadingResource {

    private String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadings() {
        List<SensorReading> readings = DataStore.getReadings().getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(readings).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        Sensor parentSensor = DataStore.getSensors().get(sensorId);

        if (parentSensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                           .entity("Cannot add reading. Sensor not found.")
                           .build();
        }
        
        // Task 5.3: State Constraint (403 Forbidden)
        if ("MAINTENANCE".equalsIgnoreCase(parentSensor.getStatus())) {
            throw new exceptions.SensorUnavailableException("Sensor is in maintenance mode and cannot accept readings.");
        }

        if (reading.getId() == null) {
            reading.setId(UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        DataStore.getReadings().putIfAbsent(sensorId, new ArrayList<>());
        DataStore.getReadings().get(sensorId).add(reading);

        parentSensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}