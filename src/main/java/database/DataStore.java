package database;

import models.Room;
import models.Sensor;
import models.SensorReading;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStore {
    private static Map<String, Room> rooms = new HashMap<>();
    private static Map<String, Sensor> sensors = new HashMap<>();
    private static Map<String, List<SensorReading>> readings = new HashMap<>();

    public static Map<String, Room> getRooms() { return rooms; }
    public static Map<String, Sensor> getSensors() { return sensors; }
    public static Map<String, List<SensorReading>> getReadings() { return readings; }
}