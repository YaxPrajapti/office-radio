package com.officeradio.office_radio.common;

public class SystemConstants {

    public static final String ROOM_CREATION_FAILED_CODE = "ROOM_CREATION_FAILED";
    public static final String ROOM_CREATION_FAILED_MESSAGE = "Unable to create the room. Please try again.";
    public static final String METHOD_ARG_INVALID_CODE = "VALIDATION_FAILED";
    public static final String METHOD_ARG_INVALID_MESSAGE = "Received method argument is not valid";
    public static final String HOST_REMOVAL_EXCEPTION_CODE = "HOST_REMOVAL_EXCEPTION";
    public static final String HOST_REMOVAL_EXCEPTION_MESSAGE = "Host cannot be removed from the room until host is delegated";
    public static final String RESOURCE_NOT_FOUND_CODE = "RESOURCE_NOT_FOUND_CODE";
    public static final String RESOURCE_NOT_FOUND_MESSAGE = "Resource you are looking for does not exists";
    public static final String ROOM_JOIN_FAILED_CODE = "ROOM_JOIN_FAILED";
    public static final String ROOM_JOIN_FAILED_MESSAGE = "Unable to join the room. Please try again.";
    public static final String UNAUTHORIZED_CODE = "UNAUTHORIZED";
    public static final String UNAUTHORIZED_MESSAGE = "You are not a participant in this room.";
    public static final String SESSION_PARTICIPANT_KEY = "PARTICIPANT";

    private SystemConstants() {
    }

}
