package com.my.core.impl.service.search;

import com.adobe.aemds.guide.utils.JcrResourceConstants;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationStatus;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.crx.JcrConstants;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.ServiceUtils;
import com.my.core.service.search.EventsSearchService;
import com.my.core.service.search.SearchStrategy;
import org.osgi.framework.ServiceException;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component (service = EventsSearchService.class, immediate = true)
@Designate (ocd = EventsSearchServiceQueryBuilder.Configuration.class)
public class EventsSearchServiceQueryBuilder implements EventsSearchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventsSearchServiceQueryBuilder.class);

    /**
     * Some methods in the target service have a limit on how deep they search for items on a page (for example, method: {@link #getAllEventPagesWithUsedEvents}).
     * This constant represents the minimal nesting level on the page (start depth) where the target components can be located.
     * Example of the distribution of nesting levels on a page:
     * <code><pre>
     * > page
     *  > jcr:content
     *   > responsive
     *    > eventinfo (level 0)
     *    > responsive
     *     > eventinfo (level 1)
     *     > responsive
     *      > eventinfo (level 2)
     *      > responsive
     *       > eventinfo (level 3)
     *       > ...
     * </pre></code>
     * @see #eventComponentMaxNestingLevel
     */
    private static final int EVENT_COMPONENT_MIN_NESTING_LEVEL = 0;

    /**
     * Pattern for related paths that match components directly under the page's root container (nesting level 0).
     */
    private static final String EVENT_COMPONENT_MIN_NESTING_PATTERN = "../../";

    private int eventComponentMaxNestingLevel;

    @Reference
    private QueryBuilder builder;

    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        this.eventComponentMaxNestingLevel = configuration.eventComponentMaxNestingLevel();
    }

    @Override
    public SearchStrategy getSearchStrategy() {
        return SearchStrategy.QUERY_BUILDER;
    }

    @Override
    public List<Node> getAllUnconfiguredEventInfoComponents(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("1_group.p.or", "true");
        queryMap.put("1_group.1_path", GeneralConstants.CONTENT_ROOT_PATH);
        queryMap.put("1_group.2_path", GeneralConstants.CONF_ROOT_PATH);
        queryMap.put("type", JcrConstants.NT_UNSTRUCTURED);
        queryMap.put("2_group.p.or", "true");
        queryMap.put("2_group.1_property", JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY);
        queryMap.put("2_group.1_property.value", EventsConstants.EVENT_INFO_RESOURCE_TYPE);
        queryMap.put("2_group.2_property", JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY);
        queryMap.put("2_group.2_property.value", EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE);
        queryMap.put("property", EventsConstants.EVENT_PROPERTY);
        queryMap.put("property.operation", "not");
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllCompletedEvents(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_path", EventsConstants.SITE_CONTENT_ROOT_PATH);
        queryMap.put("group.2_path", EventsConstants.SITE_ETC_EVENTS_ROOT_PATH);
        queryMap.put("type", EventsConstants.EPM_EVENT);
        queryMap.put("daterange.property", EventsConstants.END_DATE_PROPERTY);
        queryMap.put("daterange.upperBound", LocalDateTime.now().toString());
        queryMap.put("orderby", "@" + EventsConstants.NAME_PROPERTY);
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllOngoingEvents(Session session) {
        String currentDateTimeStr = LocalDateTime.now().toString();
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_path", EventsConstants.SITE_CONTENT_ROOT_PATH);
        queryMap.put("group.2_path", EventsConstants.SITE_ETC_EVENTS_ROOT_PATH);
        queryMap.put("type", EventsConstants.EPM_EVENT);
        queryMap.put("1_daterange.property", EventsConstants.END_DATE_PROPERTY);
        queryMap.put("1_daterange.lowerBound", currentDateTimeStr);
        queryMap.put("1_daterange.lowerOperation", ">=");
        queryMap.put("2_daterange.property", EventsConstants.START_DATE_PROPERTY);
        queryMap.put("2_daterange.upperBound", currentDateTimeStr);
        queryMap.put("orderby", "@" + EventsConstants.NAME_PROPERTY);
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllUpcomingEvents(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("group.p.or", "true");
        queryMap.put("group.1_path", EventsConstants.SITE_CONTENT_ROOT_PATH);
        queryMap.put("group.2_path", EventsConstants.SITE_ETC_EVENTS_ROOT_PATH);
        queryMap.put("type", EventsConstants.EPM_EVENT);
        queryMap.put("daterange.property", EventsConstants.START_DATE_PROPERTY);
        queryMap.put("daterange.lowerBound", LocalDateTime.now().toString());
        queryMap.put("orderby", "@" + EventsConstants.NAME_PROPERTY);
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllActivatedEventPages(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", GeneralConstants.CONTENT_ROOT_PATH);
        queryMap.put("type", JcrResourceConstants.CQ_PAGE_CONTENT);
        queryMap.put("1_property", JcrResourceConstants.NT_TEMPLATE);
        queryMap.put("1_property.value", EventsConstants.EVENT_PAGE_TEMPLATE_PATH);
        queryMap.put("2_property", ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION);
        queryMap.put("2_property.value", ReplicationActionType.ACTIVATE.getName());
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllDeactivatedEventPages(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", GeneralConstants.CONTENT_ROOT_PATH);
        queryMap.put("type", JcrResourceConstants.CQ_PAGE_CONTENT);
        queryMap.put("1_property", JcrResourceConstants.NT_TEMPLATE);
        queryMap.put("1_property.value", EventsConstants.EVENT_PAGE_TEMPLATE_PATH);
        queryMap.put("2_property", ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION);
        queryMap.put("2_property.value", ReplicationActionType.DEACTIVATE.getName());
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllNeverActivatedEventPages(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", GeneralConstants.CONTENT_ROOT_PATH);
        queryMap.put("type", JcrResourceConstants.CQ_PAGE_CONTENT);
        queryMap.put("1_property", JcrResourceConstants.NT_TEMPLATE);
        queryMap.put("1_property.value", EventsConstants.EVENT_PAGE_TEMPLATE_PATH);
        queryMap.put("2_property", ReplicationStatus.NODE_PROPERTY_LAST_REPLICATION_ACTION);
        queryMap.put("2_property.operation", "not");
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllEventPages(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", GeneralConstants.CONTENT_ROOT_PATH);
        queryMap.put("type", JcrResourceConstants.CQ_PAGE_CONTENT);
        queryMap.put("property", JcrResourceConstants.NT_TEMPLATE);
        queryMap.put("property.value", EventsConstants.EVENT_PAGE_TEMPLATE_PATH);
        queryMap.put("p.limit", "-1");

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return prepareResult(query);
    }

    @Override
    public List<Node> getAllEventPagesWithEvent(Session session, String eventPath) {
        List<Node> eventPages = getAllEventPages(session);

        List<Node> result = new ArrayList<>();
        for (Node eventPage : eventPages) {
            String eventPagePath = ServiceUtils.getNodePath(eventPage);

            Map<String, String> queryMap = new HashMap<>();
            queryMap.put("path", eventPagePath);
            queryMap.put("type", JcrConstants.NT_UNSTRUCTURED);
            queryMap.put("group.p.or", "true");
            queryMap.put("group.1_property", JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY);
            queryMap.put("group.1_property.value", EventsConstants.EVENT_INFO_RESOURCE_TYPE);
            queryMap.put("group.2_property", JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY);
            queryMap.put("group.2_property.value", EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE);
            queryMap.put("property", EventsConstants.EVENT_PROPERTY);
            queryMap.put("property.value", eventPath);
            queryMap.put("p.limit", "-1");

            Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

            if (!query.getResult().getHits().isEmpty()) {
                result.add(eventPage);
            }
        }

        return result;
    }

    @Override
    public List<Node> getAllEventPagesWithEvent2(Session session, String eventPath) {
        throw new UnsupportedOperationException();
    }

    /**
     * Notes: Query Builder does not support anything like JOIN (as in SQL2 or similar to XPath).
     * So, implementing the required functionality using a single query is not very straightforward.
     * <p>
     * I try to use different Query Builder predicates, for example, combination of the following: `p.hits=full` and `p.nodedepth=X`.
     * It seems like this allows you to return not only the properties of the target nodes, but also of their child nodes.
     * The `X` is the number of levels you want the query to go down. I was hoping to use this to find the right pages (with the right template)
     * and then somehow connect that to the places where events are used (Event Info components and its descendants). But when I try this in Java code,
     * it doesn't work as expected — in the QueryBuilder response, I only get the main (target) nodes in the hits, not the child properties.
     * This works differently compared to using the Query Builder (JSON) Servlet, where everything works as expected.
     * <br/>
     * Also, I was try to use the following Query Builder predicate `property.depth=X`. This lets you check the properties (use them in search conditions)
     * of child nodes at a certain number of levels underneath (below), which doesn't help us much. Unfortunately,
     * it does not work the other way — it does not go up to parent nodes, which is exactly what we would need.
     * If you set the value for this predicate to something like 2, it adds a wildcard structure like `/&#42;/&#42;`.
     * I was hoping that if the value were negative, like -2, it would add something like `../../`, but sadly, that’s not how it works.
     * Too bad — that would’ve been cool.
     * <br/>
     * I was already thinking about just throwing an UnsupportedOperationException for this implementation. But I did not like that, because
     * it would mean that just because of one method, we would not be able to get the event report if we used this implementation.
     * And that slightly messed up the hierarchy of my implementations and the interface contract.
     * <br/>
     * Then I thought, maybe I should at least make some kind of implementation — also using two queries, but different from the one I already have.
     * Like, something that would simulate a JOIN. I wanted to make one query to get all the page nodes with the needed template, collect all their paths,
     * and use them in a single Query Builder query that searches for Event Info components only under those paths.
     * <br/>
     * But then I realized that when we specify a property in Query Builder, we’re actually specifying its relative path — not just the property name.
     * That means we can use `../` to access parent properties. So it turns out we can organize everything with just one query,
     * checking each parent node using `or`. But we will need to set a limit for how deep we search up the parent hierarchy
     * (which is defined in the field {@link EventsSearchServiceQueryBuilder#eventComponentMaxNestingLevel} and
     * configured in the corresponding OSGi configuration for this service {@link com.my.core.impl.service.search.EventsSearchServiceQueryBuilder.Configuration}).
     * <br/>
     * Of course, this isn’t a completely clean implementation, but it’s just the best I could come up with.
     * <p/>
     * Example of a target query in XPath format:
     * <code><pre>
     * /jcr:root/content//element(*, nt:unstructured)
     * [
     * (@sling:resourceType = 'epam-mentoring-2-2024/components/eventinfo'
     *  or @sling:resourceType = 'epam-mentoring-2-2024/components/eventinfowithimage')
     * and (../../@cq:template = '/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page'
     *  or ../../../@cq:template = '/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page')
     * and (@event)
     * ]
     * order by @event descending
     * </code></pre>
     */
    @Override
    public Map<String, Integer> getAllEventPagesWithUsedEvents(Session session) {
        Map<String, String> queryMap = new HashMap<>();
        queryMap.put("path", GeneralConstants.CONTENT_ROOT_PATH);
        queryMap.put("type", JcrConstants.NT_UNSTRUCTURED);
        queryMap.put("1_group.p.or", "true");
        queryMap.put("1_group.1_property", JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY);
        queryMap.put("1_group.1_property.value", EventsConstants.EVENT_INFO_RESOURCE_TYPE);
        queryMap.put("1_group.2_property", JcrResourceConstants.SLING_RESOURCE_TYPE_PROPERTY);
        queryMap.put("1_group.2_property.value", EventsConstants.EVENT_INFO_WITH_IMAGE_RESOURCE_TYPE);
        queryMap.put("property", EventsConstants.EVENT_PROPERTY);
        queryMap.put("property.operation", "exists");
        queryMap.put("orderby", "@" + EventsConstants.EVENT_PROPERTY);
        queryMap.put("orderby.sort", "desc");   // Added just for fun (practice) (:
        queryMap.put("p.limit", "-1");

        queryMap.put("2_group.p.or", "true");
        if (eventComponentMaxNestingLevel >= EVENT_COMPONENT_MIN_NESTING_LEVEL) {
            StringBuilder currentNestingPattern = new StringBuilder(EVENT_COMPONENT_MIN_NESTING_PATTERN);
            for (int i = 0; i <= eventComponentMaxNestingLevel; i++) {
                queryMap.put("2_group." + i + "_property", currentNestingPattern + JcrResourceConstants.NT_TEMPLATE);
                queryMap.put("2_group." + i + "_property.value", EventsConstants.EVENT_PAGE_TEMPLATE_PATH);

                if (eventComponentMaxNestingLevel > EVENT_COMPONENT_MIN_NESTING_LEVEL &&
                        i <= eventComponentMaxNestingLevel - 1) { // On the last iteration, we don't need to do this anymore.
                    currentNestingPattern.append("../");
                }
            }
        } else {
            queryMap.put("2_group.0_property", EVENT_COMPONENT_MIN_NESTING_PATTERN + JcrResourceConstants.NT_TEMPLATE);
            queryMap.put("2_group.0_property.value", EventsConstants.EVENT_PAGE_TEMPLATE_PATH);
        }

        Query query = getBuilder().createQuery(PredicateGroup.create(queryMap), session);

        return groupByStringProperty(prepareResult(query),
                                     node -> ServiceUtils.getNodeStringProperty(node, EventsConstants.EVENT_PROPERTY));
    }

    private List<Node> prepareResult(Query query) {
        List<Node> result = new ArrayList<>();
        for (Hit hit : query.getResult().getHits()) {
            try {
                result.add(hit.getNode());
            } catch(RepositoryException exception) {
                LOGGER.error(exception.getMessage());
                throw new ServiceException(exception.getMessage());
            }
        }
        return result;
    }

    public QueryBuilder getBuilder() {
        return builder;
    }

    @ObjectClassDefinition (
            name = "Events Search Service Query Builder Configuration",
            description = "Configuration for Events Search Service Query Builder."
    )
    @interface Configuration {

        @AttributeDefinition (
                name = "Event Component Max Nesting Level",
                description = "Some methods in the target service have a limit on how deep they search for items on a page " +
                        "(this applies to methods like `getAllEventPagesWithUsedEvents`). This value sets the maximum depth level on the page " +
                        "where the search will be done (items that are deeper than this level will not be found during the search). " +
                        "Default value: 2; Min value: 0 (page root container). If a negative value is entered, the minimum value will be used instead."
        )
        int eventComponentMaxNestingLevel() default 2;
    }
}
