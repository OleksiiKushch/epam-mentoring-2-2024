package com.my.core.impl.servlet;

import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.event.jobs.JobManager;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.jetbrains.annotations.NotNull;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component (service = Servlet.class)
@SlingServletPaths ("/bin/epamMentoring22024/logCurrentDateTime")
public class LogCurrentDateTimeServlet extends SlingAllMethodsServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogCurrentDateTimeServlet.class);

    private static final String JOB_TRIGGERED_LOG_MESSAGE = "Log Current DateTime Job triggered. User ID: {}";
    private static final String JOB_TRIGGERED_RESPONSE_MESSAGE =
            "{\"message\" : \"Log Current DateTime Job triggered.\"}";

    @Reference
    private JobManager jobManager;

    @Override
    protected void doGet(@NotNull SlingHttpServletRequest request, @NotNull SlingHttpServletResponse response) throws IOException {
        Map<String, Object> props = new HashMap<>();    // Some payload
        String userID = getUserID(request);
        props.put(GeneralConstants.USER_ID_PROPERTY, userID);
        jobManager.addJob(EventsConstants.LOG_CURRENT_DATE_TIME_JOB_CONSUMER_TOPIC, props);
        LOGGER.debug(JOB_TRIGGERED_LOG_MESSAGE, userID);
        response.setStatus(SlingHttpServletResponse.SC_OK);
        response.setContentType(GeneralConstants.MediaTypes.APPLICATION_JSON);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(JOB_TRIGGERED_RESPONSE_MESSAGE);
    }

    private String getUserID(SlingHttpServletRequest request) {
        String userID = request.getResourceResolver().getUserID();
        return Objects.nonNull(userID) ? userID : GeneralConstants.ANONYMOUS_USER_ID;
    }
}
