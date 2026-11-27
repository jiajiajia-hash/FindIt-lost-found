package com.findit.common;

public final class BizConstants {

    private BizConstants() {
    }

    public static final class Role {
        public static final String USER = "USER";
        public static final String ADMIN = "ADMIN";

        private Role() {
        }
    }

    public static final class ItemType {
        public static final String LOST = "LOST";
        public static final String FOUND = "FOUND";

        private ItemType() {
        }
    }

    public static final class ItemStatus {
        public static final String ACTIVE = "ACTIVE";
        public static final String PENDING_HANDOVER = "PENDING_HANDOVER";
        public static final String FOUND = "FOUND";
        public static final String RETURNED = "RETURNED";
        public static final String CLOSED = "CLOSED";

        private ItemStatus() {
        }

        public static boolean isActive(String status) {
            return ACTIVE.equals(status);
        }
    }

    public static final class ClaimStatus {
        public static final String PENDING = "PENDING";
        public static final String APPROVED = "APPROVED";
        public static final String REJECTED = "REJECTED";
        public static final String CANCELLED = "CANCELLED";
        public static final String COMPLETED = "COMPLETED";

        private ClaimStatus() {
        }
    }

    public static final class NotificationType {
        public static final String MATCH = "MATCH";
        public static final String CLAIM = "CLAIM";
        public static final String ITEM = "ITEM";
        public static final String ANNOUNCEMENT = "ANNOUNCEMENT";
        public static final String REPORT = "REPORT";

        private NotificationType() {
        }
    }

    public static final class ReportStatus {
        public static final String PENDING = "PENDING";
        public static final String HANDLED = "HANDLED";
        public static final String REJECTED = "REJECTED";

        private ReportStatus() {
        }
    }
}
