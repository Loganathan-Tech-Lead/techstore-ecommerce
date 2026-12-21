package com.loganathan.techstore.notification.api;

import com.loganathan.techstore.notification.service.NotificationService;
import com.loganathan.techstore.notification.service.NotificationService.Notification;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) { this.service = service; }

    @GetMapping("/recent")
    List<Notification> recent() { return service.recent(); }
}
