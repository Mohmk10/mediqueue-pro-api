package com.mediqueue.reminder.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.reminder.dto.NotificationPreferencesDto;
import com.mediqueue.reminder.dto.ReminderDto;
import com.mediqueue.reminder.dto.UpdateNotificationPreferencesRequest;
import com.mediqueue.reminder.entity.NotificationPreferences;
import com.mediqueue.reminder.entity.Reminder;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReminderMapper {

    @Mapping(target = "appointmentId", source = "appointment.id")
    ReminderDto toDto(Reminder reminder);

    @Mapping(target = "userId", source = "user.id")
    NotificationPreferencesDto toDto(NotificationPreferences preferences);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateNotificationPreferencesRequest request, @MappingTarget NotificationPreferences preferences);

}
