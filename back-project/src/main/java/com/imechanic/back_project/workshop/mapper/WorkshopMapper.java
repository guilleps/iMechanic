package com.imechanic.back_project.workshop.mapper;

import com.imechanic.back_project.workshop.controller.response.StaffResponse;
import com.imechanic.back_project.workshop.controller.response.WorkshopResponse;
import com.imechanic.back_project.workshop.entity.StaffMember;
import com.imechanic.back_project.workshop.entity.Workshop;
import org.springframework.stereotype.Component;

@Component
public class WorkshopMapper {

    public WorkshopResponse toResponse(Workshop workshop) {
        return new WorkshopResponse(workshop.getId(), workshop.getName(), workshop.getTaxId(),
                workshop.getAddress(), workshop.getPhone(), workshop.getCreatedAt());
    }

    public StaffResponse toResponse(StaffMember member) {
        return new StaffResponse(member.getId(), member.getFirstName(), member.getLastName(),
                member.getFullName(), member.getUser().getEmail(), member.getPhone(), member.getRole(),
                member.getUser().getStatus(), member.getCreatedAt());
    }
}
