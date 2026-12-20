package service;

import com.google.gson.Gson;
import dao.KamarDao;

import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KamarService {
    private final KamarDao kamarDao = new KamarDao();
    private final Gson gson = new Gson();

    public String buildSnapshotJson(Connection conn) {
        Map<String, Object> payload = new HashMap<>();
        try {
            List<String> data = kamarDao.listNomorDanStatus(conn);
            payload.put("event", "KAMAR_SNAPSHOT");
            payload.put("items", data);
        } catch (Exception ex) {
            payload.put("event", "KAMAR_ERROR");
            payload.put("message", ex.getMessage());
        }
        return gson.toJson(payload);
    }
}