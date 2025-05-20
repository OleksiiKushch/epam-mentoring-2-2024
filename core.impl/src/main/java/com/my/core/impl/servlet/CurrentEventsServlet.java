package com.my.core.impl.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.service.EventsService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.jetbrains.annotations.NotNull;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Sling Servlet that provides JSON data for current (active / incoming) events (that are either not completed or did not start yet).<br/><br/>
 * <b>Query Parameters:</b>
 * <ul>
 *   <li><b>now</b> (optional): Specifying the current date-time (ISO 8601 format).</li>
 * </ul>
 * <b>Error Handling:</b>
 * <ul>
 *   <li>If the <b>now</b> parameter isn't in a valid ISO 8601 format, it will handle the following exception and prepare a bad request response.</li>
 * </ul>
 * <b>Example Requests:</b>
 * <p>There is a node in the project (located at /content/epam-mentoring-2-2024/currentevents in the repository) that is mapped to the following resource type.</p>
 * <ul>
 *   <li>GET /content/epam-mentoring-2-2024/currentevents.json</li>
 *   <li>GET /content/epam-mentoring-2-2024/currentevents.json?now=2024-10-16T12:45</li>
 * </ul>
 */
@Component (service = Servlet.class)
@SlingServletResourceTypes (
        resourceTypes = "epam-mentoring-2-2024/currentevents",
        methods = HttpConstants.METHOD_GET,
        extensions = GeneralConstants.Extensions.JSON
)
public class CurrentEventsServlet extends SlingSafeMethodsServlet {

    private static final Logger LOGGER = LoggerFactory.getLogger(CurrentEventsServlet.class);

    private static final String INVALID_DATE_FORMAT_ERROR_MESSAGE =
            "Invalid date format. The input '%s' does not match the expected format. Please use the '%s' format.";

    @Reference
    private EventsService eventsService;

    @Override
    protected void doGet(@NotNull SlingHttpServletRequest request, @NotNull SlingHttpServletResponse response) throws IOException {
        response.setContentType(GeneralConstants.MediaTypes.APPLICATION_JSON);
        String nowParameter = request.getParameter(EventsConstants.NOW_PARAMETER);
        LocalDateTime now;
        try {
            now = processParameter(nowParameter);
        } catch (DateTimeParseException exception) {
            processBadRequest(response, nowParameter);
            return;
        }
        response.getWriter().write(new ObjectMapper().writeValueAsString(
                eventsService.getCurrentEvents(now)));
    }

    private LocalDateTime processParameter(String nowParam) {
        return Objects.isNull(nowParam) ?
                LocalDateTime.now() :
                LocalDateTime.parse(nowParam, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    private void processBadRequest(SlingHttpServletResponse response, String nowParam) throws IOException {
        String errorMessage = formErrorMessage(nowParam);
        LOGGER.error(errorMessage);
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.getWriter().write(errorMessage);
    }

    private String formErrorMessage(String nowParam) {
        return String.format(INVALID_DATE_FORMAT_ERROR_MESSAGE, nowParam, EventsConstants.EVENT_DATE_FROMAT);
    }
}
