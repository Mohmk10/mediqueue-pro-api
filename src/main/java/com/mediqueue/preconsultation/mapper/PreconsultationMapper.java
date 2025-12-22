package com.mediqueue.preconsultation.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.mediqueue.preconsultation.dto.CreateFormTemplateRequest;
import com.mediqueue.preconsultation.dto.FormTemplateDto;
import com.mediqueue.preconsultation.dto.PreconsultationFormDto;
import com.mediqueue.preconsultation.dto.SubmitPreconsultationRequest;
import com.mediqueue.preconsultation.entity.FormTemplate;
import com.mediqueue.preconsultation.entity.PreconsultationForm;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PreconsultationMapper {

    @Mapping(target = "doctorId", source = "doctor.id")
    @Mapping(target = "doctorName", expression = "java(template.getDoctor() != null ? template.getDoctor().getFullName() : null)")
    FormTemplateDto toDto(FormTemplate template);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    FormTemplate toEntity(CreateFormTemplateRequest request);

    @Mapping(target = "appointmentId", source = "appointment.id")
    @Mapping(target = "templateId", source = "template.id")
    @Mapping(target = "templateName", source = "template.name")
    @Mapping(target = "reviewedById", source = "reviewedBy.id")
    @Mapping(target = "reviewedByName", expression = "java(form.getReviewedBy() != null ? form.getReviewedBy().getFullName() : null)")
    @Mapping(target = "isSubmitted", expression = "java(form.isSubmitted())")
    @Mapping(target = "isReviewed", expression = "java(form.isReviewed())")
    PreconsultationFormDto toDto(PreconsultationForm form);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "appointment", ignore = true)
    @Mapping(target = "template", ignore = true)
    @Mapping(target = "submittedAt", ignore = true)
    @Mapping(target = "reviewedBy", ignore = true)
    @Mapping(target = "reviewedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateFromRequest(SubmitPreconsultationRequest request, @MappingTarget PreconsultationForm form);

}
