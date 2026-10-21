package com.elca.elcaconnect.notification.service;

import com.elca.elcaconnect.notification.service.command.CreateNotificationCommand;
import com.elca.elcaconnect.notification.service.command.NotificationCreationResult;

public interface NotificationCreationService {
    NotificationCreationResult createForElder(CreateNotificationCommand command);
}
