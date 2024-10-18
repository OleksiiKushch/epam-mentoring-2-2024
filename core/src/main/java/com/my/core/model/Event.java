package com.my.core.model;

import java.util.Date;

public interface Event {

    String getName();
    Date getStartDate();
    Date getEndDate();
    String getLink();
    String getDateFormat();
    boolean isRtl();
    boolean isPreview();
}
