package com.mediqueue.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    INTERNAL_SERVER_ERROR("ERR_001", "Une erreur interne s'est produite", HttpStatus.INTERNAL_SERVER_ERROR),
    VALIDATION_ERROR("ERR_002", "Erreur de validation", HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND("ERR_003", "Ressource non trouvée", HttpStatus.NOT_FOUND),
    DUPLICATE_RESOURCE("ERR_004", "La ressource existe déjà", HttpStatus.CONFLICT),
    UNAUTHORIZED("ERR_005", "Non autorisé", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("ERR_006", "Accès interdit", HttpStatus.FORBIDDEN),
    BAD_REQUEST("ERR_007", "Requête invalide", HttpStatus.BAD_REQUEST),

    INVALID_CREDENTIALS("AUTH_001", "Email ou mot de passe incorrect", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED("AUTH_002", "Token expiré", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID("AUTH_003", "Token invalide", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_EXPIRED("AUTH_004", "Refresh token expiré", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID("AUTH_005", "Refresh token invalide", HttpStatus.UNAUTHORIZED),
    ACCOUNT_DISABLED("AUTH_006", "Compte désactivé", HttpStatus.FORBIDDEN),
    EMAIL_NOT_VERIFIED("AUTH_007", "Email non vérifié", HttpStatus.FORBIDDEN),
    PHONE_NOT_VERIFIED("AUTH_008", "Téléphone non vérifié", HttpStatus.FORBIDDEN),

    USER_NOT_FOUND("USER_001", "Utilisateur non trouvé", HttpStatus.NOT_FOUND),
    USER_EMAIL_EXISTS("USER_002", "Cet email est déjà utilisé", HttpStatus.CONFLICT),
    USER_PHONE_EXISTS("USER_003", "Ce numéro de téléphone est déjà utilisé", HttpStatus.CONFLICT),
    PATIENT_NOT_FOUND("USER_004", "Patient non trouvé", HttpStatus.NOT_FOUND),
    DOCTOR_NOT_FOUND("USER_005", "Médecin non trouvé", HttpStatus.NOT_FOUND),
    SECRETARY_NOT_FOUND("USER_006", "Secrétaire non trouvé", HttpStatus.NOT_FOUND),
    PATIENT_PROFILE_EXISTS("USER_007", "Un profil patient existe déjà pour cet utilisateur", HttpStatus.CONFLICT),
    DOCTOR_PROFILE_EXISTS("USER_008", "Un profil médecin existe déjà pour cet utilisateur", HttpStatus.CONFLICT),
    DOCTOR_LICENSE_EXISTS("USER_009", "Ce numéro de licence est déjà utilisé", HttpStatus.CONFLICT),

    CLINIC_NOT_FOUND("CLINIC_001", "Cabinet non trouvé", HttpStatus.NOT_FOUND),
    CLINIC_NAME_EXISTS("CLINIC_002", "Un cabinet avec ce nom existe déjà", HttpStatus.CONFLICT),

    APPOINTMENT_NOT_FOUND("APPT_001", "Rendez-vous non trouvé", HttpStatus.NOT_FOUND),
    APPOINTMENT_SLOT_UNAVAILABLE("APPT_002", "Ce créneau n'est plus disponible", HttpStatus.CONFLICT),
    APPOINTMENT_ALREADY_CANCELLED("APPT_003", "Ce rendez-vous est déjà annulé", HttpStatus.CONFLICT),
    APPOINTMENT_CANNOT_MODIFY("APPT_004", "Ce rendez-vous ne peut plus être modifié", HttpStatus.CONFLICT),
    APPOINTMENT_IN_PAST("APPT_005", "Impossible de créer un rendez-vous dans le passé", HttpStatus.BAD_REQUEST),

    SCHEDULE_CONFLICT("SCHED_001", "Conflit d'horaire", HttpStatus.CONFLICT),
    WORKING_HOURS_NOT_FOUND("SCHED_002", "Horaires de travail non trouvés", HttpStatus.NOT_FOUND),
    HOLIDAY_ALREADY_EXISTS("SCHED_003", "Un jour férié existe déjà à cette date", HttpStatus.CONFLICT),

    QUEUE_ENTRY_NOT_FOUND("QUEUE_001", "Entrée de file d'attente non trouvée", HttpStatus.NOT_FOUND),
    PATIENT_ALREADY_IN_QUEUE("QUEUE_002", "Le patient est déjà dans la file d'attente", HttpStatus.CONFLICT),
    QUEUE_OPERATION_NOT_ALLOWED("QUEUE_003", "Opération non autorisée sur la file d'attente", HttpStatus.FORBIDDEN),

    REMINDER_NOT_FOUND("REM_001", "Rappel non trouvé", HttpStatus.NOT_FOUND),
    REMINDER_ALREADY_SENT("REM_002", "Ce rappel a déjà été envoyé", HttpStatus.CONFLICT),
    NOTIFICATION_FAILED("REM_003", "Échec de l'envoi de la notification", HttpStatus.INTERNAL_SERVER_ERROR),

    FORM_TEMPLATE_NOT_FOUND("FORM_001", "Modèle de formulaire non trouvé", HttpStatus.NOT_FOUND),
    PRECONSULTATION_NOT_FOUND("FORM_002", "Formulaire de pré-consultation non trouvé", HttpStatus.NOT_FOUND),
    PRECONSULTATION_ALREADY_SUBMITTED("FORM_003", "Le formulaire a déjà été soumis", HttpStatus.CONFLICT),

    WAITLIST_ENTRY_NOT_FOUND("WAIT_001", "Entrée de liste d'attente non trouvée", HttpStatus.NOT_FOUND),
    ALREADY_ON_WAITLIST("WAIT_002", "Déjà sur la liste d'attente pour ce médecin", HttpStatus.CONFLICT),

    FILE_UPLOAD_ERROR("FILE_001", "Erreur lors du téléchargement du fichier", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_TYPE_NOT_ALLOWED("FILE_002", "Type de fichier non autorisé", HttpStatus.BAD_REQUEST),
    FILE_SIZE_EXCEEDED("FILE_003", "Taille de fichier dépassée", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;

}
