package dao;

import exception.InvalidCourseException;
import exception.InvalidEnrolmentException;

final class EnrolmentPolicy {
    private EnrolmentPolicy() {
    }

    static String initialStatus(int occupiedSeats, int capacity)
            throws InvalidEnrolmentException {
        if (occupiedSeats < 0 || capacity <= 0) {
            throw new InvalidEnrolmentException("Course seat counts are invalid.");
        }
        return occupiedSeats < capacity ? "ENROLLED" : "WAITLISTED";
    }

    static int nextWaitlistPosition(int currentMaximum)
            throws InvalidEnrolmentException {
        if (currentMaximum < 0 || currentMaximum == Integer.MAX_VALUE) {
            throw new InvalidEnrolmentException("Waitlist position cannot be allocated.");
        }
        return currentMaximum + 1;
    }

    static void validateTransition(String currentStatus, String newStatus)
            throws InvalidEnrolmentException {
        boolean valid = ("ENROLLED".equals(currentStatus) && "DROPPED".equals(newStatus))
                || ("WAITLISTED".equals(currentStatus)
                && ("ENROLLED".equals(newStatus) || "DROPPED".equals(newStatus)));
        if (!valid) {
            throw new InvalidEnrolmentException(
                    "Unsupported enrolment status transition: "
                            + currentStatus + " to " + newStatus);
        }
    }

    static void validateCapacity(int occupiedSeats, int proposedCapacity)
            throws InvalidCourseException {
        if (occupiedSeats < 0 || proposedCapacity <= 0) {
            throw new InvalidCourseException("Course capacity values are invalid.");
        }
        if (proposedCapacity < occupiedSeats) {
            throw new InvalidCourseException(
                    "Course capacity cannot be lower than its current enrolled count.");
        }
    }
}
