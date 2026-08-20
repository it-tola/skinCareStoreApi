package com.tola.rupp.kh.store.SkinCareStore.common.enums;

public enum SupportStatus {
    OPEN,     // no admin has replied yet, visible to all admins
    CLAIMED,  // an admin has replied, locked to that admin
    CLOSED    // resolved, will auto-reopen as CLAIMED if requester messages again
}