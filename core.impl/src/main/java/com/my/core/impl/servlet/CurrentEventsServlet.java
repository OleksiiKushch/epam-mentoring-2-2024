package com.my.core.impl.servlet;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.model.Event;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.ServletResolverConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;

import javax.servlet.Servlet;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Objects;

/**
 * Sling Servlet that provides JSON data for current (active / incoming) events (that are either not completed or did not start yet).<br/><br/>
 * <b>Query Parameters:</b>
 * <ul>
 *   <li><b>now</b> (optional): Specifying the current date-time (ISO 8601 format).</li>
 * </ul>
 * <b>Error Handling:<b/>
 * <ul>
 *   <li>If the <b>now</b> parameter isn't in a valid ISO 8601 format, it will throw a {@link java.time.format.DateTimeParseException}</li>
 * </ul>
 * <b>Example Requests:</b>
 * <ul>
 *   <li>GET /bin/events</li>
 *   <li>GET /bin/events?now=2024-10-16T12:00</li>
 * </ul>
 */
@Component(
        service = {Servlet.class},
        property = {
                ServletResolverConstants.SLING_SERVLET_PATHS + GeneralConstants.EQUAL_SIGN + "/bin/epam-mentoring-2-2024/epamevents",
                ServletResolverConstants.SLING_SERVLET_METHODS + GeneralConstants.EQUAL_SIGN + HttpConstants.METHOD_GET,
                ServletResolverConstants.SLING_SERVLET_EXTENSIONS + GeneralConstants.EQUAL_SIGN + GeneralConstants.JSON_EXTENSION,
        }
)
public class CurrentEventsServlet extends SlingSafeMethodsServlet {

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        response.setContentType(GeneralConstants.APPLICATION_JSON_MEDIA_TYPE);
        JsonArray result = new JsonArray();

        String nowParam = request.getParameter(EventsConstants.NOW_PARAMETER);
        LocalDateTime now = Objects.isNull(nowParam) ? LocalDateTime.now() :
                LocalDateTime.parse(nowParam, DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        Resource eventsResource = request.getResourceResolver().getResource(EventsConstants.EVENTS_ROOT_NODE_PATH);
        if (Objects.nonNull(eventsResource)) {
            for (Resource eventResource : eventsResource.getChildren()) {
                Event event = eventResource.adaptTo(Event.class);
                if (Objects.nonNull(event) && now.isBefore(toLocalDateTime(event.getEndDate()))) {
                    JsonObject eventJson = new JsonObject();
                    eventJson.addProperty("name", event.getName());
                    eventJson.addProperty("startDate", event.getStartDate().toString());
                    eventJson.addProperty("endDate", event.getEndDate().toString());
                    result.add(eventJson);
                }
            }
        }

        response.getWriter().write(result.toString());
    }

    private LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }
}
