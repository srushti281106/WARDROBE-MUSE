package com.example.demo.controller;

import com.example.demo.dao.ContactDao;
import com.example.demo.model.ContactMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin(origins = "*")
public class ContactController {

    private final ContactDao contactDao;

    public ContactController(ContactDao contactDao) {
        this.contactDao = contactDao;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> submitMessage(@RequestBody ContactMessage msg) {
        Map<String, Object> response = new HashMap<>();
        int rows = contactDao.saveContactMessage(msg);
        if (rows > 0) {
            response.put("success", true);
            response.put("message", "Your inquiry has been received! Our local boutique team will contact you shortly.");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        response.put("success", false);
        response.put("message", "Unable to submit inquiry.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @GetMapping
    public List<ContactMessage> getMessages() {
        return contactDao.getAllMessages();
    }
}
