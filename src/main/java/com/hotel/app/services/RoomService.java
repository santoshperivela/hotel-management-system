package com.hotel.app.services;

import com.hotel.app.fx.RoomFX;
import com.hotel.app.models.AbstractRoom;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;

public class RoomService {
    private Map<String, AbstractRoom> roomMap = new HashMap<>();
    private ObservableList<RoomFX> roomObservableList = FXCollections.observableArrayList();
    
    public Map<String, AbstractRoom> getRoomMap() { return roomMap; }
    public ObservableList<RoomFX> getRoomObservableList() { return roomObservableList; }

    public void addRoom(AbstractRoom room) {
        roomMap.put(room.getRoomNumber(), room);
        roomObservableList.add(new RoomFX(room));
    }

    public void refreshRoomList() {
        roomObservableList.clear(); 
        roomMap.values().forEach(r -> roomObservableList.add(new RoomFX(r)));
    }
}
