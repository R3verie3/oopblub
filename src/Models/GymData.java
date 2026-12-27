package Models;

import java.util.HashMap;

// Tempat menyimpan semua data selama program berjalan. Key HashMap = id.
public class GymData {
    private final HashMap<Integer, User> users = new HashMap<>();
    private final HashMap<Integer, Session> sessions = new HashMap<>();
    private final HashMap<Integer, Accessory> accessories = new HashMap<>();
    private final PointRule pointRule = new PointRule();
    private int lastId = 0;

    // Id selalu bertambah, jadi tidak akan kembar walaupun ada data yang dihapus
    public int nextId() {
        lastId++;
        return lastId;
    }

    public HashMap<Integer, User> getUsers() {
        return users;
    }

    public HashMap<Integer, Session> getSessions() {
        return sessions;
    }

    public HashMap<Integer, Accessory> getAccessories() {
        return accessories;
    }

    public PointRule getPointRule() {
        return pointRule;
    }
}
