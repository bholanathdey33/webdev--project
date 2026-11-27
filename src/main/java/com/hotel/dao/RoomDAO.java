package com.hotel.dao;

import com.hotel.model.RoomType;
import com.hotel.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {
    public List<RoomType> getAllRoomTypes() throws SQLException {
        String sql = "SELECT id, room_name, description, price_per_night, max_guests, total_rooms "
                + "FROM room_types ORDER BY id";
        List<RoomType> rooms = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                rooms.add(mapRoom(result));
            }
        }
        return rooms;
    }

    public RoomType getRoomTypeById(int roomTypeId) throws SQLException {
        String sql = "SELECT id, room_name, description, price_per_night, max_guests, total_rooms "
                + "FROM room_types WHERE id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomTypeId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRoom(result) : null;
            }
        }
    }

    public RoomType getRoomTypeForUpdate(Connection connection, int roomTypeId) throws SQLException {
        String sql = "SELECT id, room_name, description, price_per_night, max_guests, total_rooms "
                + "FROM room_types WHERE id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomTypeId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapRoom(result) : null;
            }
        }
    }

    private RoomType mapRoom(ResultSet result) throws SQLException {
        RoomType room = new RoomType();
        room.setId(result.getInt("id"));
        room.setRoomName(result.getString("room_name"));
        room.setDescription(result.getString("description"));
        room.setPricePerNight(result.getBigDecimal("price_per_night"));
        room.setMaxGuests(result.getInt("max_guests"));
        room.setTotalRooms(result.getInt("total_rooms"));
        return room;
    }
}
