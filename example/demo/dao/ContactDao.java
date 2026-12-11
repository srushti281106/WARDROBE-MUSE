package com.example.demo.dao;

import com.example.demo.model.ContactMessage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ContactDao {

    private final JdbcTemplate jdbcTemplate;

    public ContactDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int saveContactMessage(ContactMessage msg) {
        String sql = "INSERT INTO contact_message (name, email, topic, message) VALUES (?, ?, ?, ?)";
        return jdbcTemplate.update(sql, msg.getName(), msg.getEmail(), msg.getTopic(), msg.getMessage());
    }

    public List<ContactMessage> getAllMessages() {
        String sql = "SELECT * FROM contact_message ORDER BY id DESC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ContactMessage m = new ContactMessage();
            m.setId(rs.getInt("id"));
            m.setName(rs.getString("name"));
            m.setEmail(rs.getString("email"));
            m.setTopic(rs.getString("topic"));
            m.setMessage(rs.getString("message"));
            m.setCreatedAt(rs.getTimestamp("created_at"));
            return m;
        });
    }
}
