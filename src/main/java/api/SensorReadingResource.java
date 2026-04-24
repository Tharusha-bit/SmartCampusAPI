package api;

import models.DataStore;
import models.Sensor;
import models.SensorReading;
import exceptions.SensorUnavailableException;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {
    private String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public Response getReadings() {
        List<SensorReading> readings = DataStore.sensorReadings.getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(readings).build();
    }

    @POST
    public Response addReading(SensorReading reading) {
        Sensor sensor = DataStore.sensors.get(sensorId);
        if (sensor == null) return Response.status(Response.Status.NOT_FOUND).build();
        
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor is in maintenance and cannot accept readings.");
        }

        DataStore.sensorReadings.computeIfAbsent(sensorId, k -> new CopyOnWriteArrayList<>()).add(reading);
        sensor.setCurrentValue(reading.getValue()); // Update parent state [cite: 145]
        
        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}