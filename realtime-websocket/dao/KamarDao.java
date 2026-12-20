package dao;

import java.util.ArrayList;
import java.util.List;

public class KamarDao {
    private final List<String> logPerubahan = new ArrayList<>();

    public void catatEvent(String eventJson) {
        logPerubahan.add(eventJson);
    }

    public List<String> getLogPerubahan() {
        return new ArrayList<>(logPerubahan);
    }
}