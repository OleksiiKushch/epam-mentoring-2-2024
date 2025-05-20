/**
 * TODO: Automatically run this script on build.
 *
 * Expected result (it includes only content from /content/epam-mentoring-2-2024/testevents and /etc/epam-mentoring-2-2024/events):
 *
 * Number of unconfigured Event Info components and its descendants: 31 ([some-test-page template structure locked: 3] + [event-page template initial: 1] + [activated: 3] + [deactivated: 1] + [never activated: 3] + [some test: 3] + [with nesting: 12] + [test1: 2] + [test2: 1] + [test3: 2] + [test4: 0])
 * Number of COMPLETED Events: 7 (5 updated in this script and 2 additional "unused" from content (their date is not updated by the script and they are always completed))
 * Number of ONGOING Events: 4
 * Number of UPCOMING Events: 5
 * Number of ACTIVATED pages based on the Event Page template: 1
 * Number of DEACTIVATED pages based on the Event Page template: 1
 * Number of NEVER ACTIVATED pages based on the Event Page template: 6 (1 "never activated event page", 1 "with nesting event page" and 4 additional test event pages)
 * Number of pages based on the Event Page template and with the following Event (ID):
 *      0 - /content/epam-mentoring-2-2024/testevents/jcr:content/unused-event-2-661d9a7f-5b4e-40e9-9719-ae1af0c11316
 *      4 - /etc/epam-mentoring-2-2024/events/test-ongoing-event-4-990a0b74-1898-451e-af09-c3134cd18749 (nesting level 2)
 *      0 - /content/epam-mentoring-2-2024/testevents/jcr:content/unused-event-1-f1d71fc9-5106-4bb2-8bff-f97714b87700
 *      4 - /content/epam-mentoring-2-2024/testevents/jcr:content/upcoming-event-2-60f582b8-423c-4a50-9be1-95e697326e24
 *      3 - /content/epam-mentoring-2-2024/testevents/jcr:content/upcoming-event-3-f6898102-3bb3-4fcd-8ddb-b675245c509e
 *      3 - /content/epam-mentoring-2-2024/testevents/jcr:content/upcoming-event-1-2a4e4d2f-d128-4f5c-b0e4-e7f1fd6eaf46 (nesting level 1)
 *      3 - /content/epam-mentoring-2-2024/testevents/jcr:content/completed-event-1-8b6ddf1a-e40d-414e-8465-486de24793d9 (nesting level 2)
 *      2 - /etc/epam-mentoring-2-2024/events/test-upcoming-event-5-6fb86141-175c-4544-a884-0cae4aad20a6 (nesting level 3) (used once on non-event page [some_test_page])
 *      2 - /content/epam-mentoring-2-2024/testevents/jcr:content/completed-event-4-3bf92500-9fa3-459d-a52f-3cee615c6cce (nesting level 3)
 *      3 - /content/epam-mentoring-2-2024/testevents/jcr:content/ongoing-event-1-4dd955a0-20e2-434a-9a0e-7b69dcf0bc50
 *      3 - /etc/epam-mentoring-2-2024/events/test-ongoing-event-3-9c7845b0-3588-4f53-8094-a8a72e401e88 (nesting level 1) (used once on non-event page [some_test_page])
 *      3 - /content/epam-mentoring-2-2024/testevents/jcr:content/completed-event-2-03d94034-e180-4035-a519-22c878bf6f5a (nesting level 1)
 *      2 - /etc/epam-mentoring-2-2024/events/test-completed-event-5-de2f27fb-ba4d-42fd-9f3e-2805e10ff1d2 (used once on non-event page [some_test_page])
 *      2 - /content/epam-mentoring-2-2024/testevents/jcr:content/ongoing-event-2-c2b9dba4-f1a3-4663-b785-507930d25bdc (nesting level 3)
 *      3 - /content/epam-mentoring-2-2024/testevents/jcr:content/completed-event-3-462de6f4-4016-4016-8d56-06c6463dd969
 *      3 - /etc/epam-mentoring-2-2024/events/test-upcoming-event-4-f48c8443-8844-4d94-88ce-357e5015000e (nesting level 2)
 */

import java.text.SimpleDateFormat

dateLogFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

eventsGeneralRootPath = "/content/epam-mentoring-2-2024/testevents/jcr:content/"
eventsAdditionalRootPath = "/etc/epam-mentoring-2-2024/events/"

def events = [
        [startDate: getDate(-20),   endDate: getDate(-18),  rootPath: eventsGeneralRootPath,    nodeName: "completed-event-1-8b6ddf1a-e40d-414e-8465-486de24793d9"],
        [startDate: getDate(-15),   endDate: getDate(-12),  rootPath: eventsGeneralRootPath,    nodeName: "completed-event-2-03d94034-e180-4035-a519-22c878bf6f5a"],
        [startDate: getDate(-9),    endDate: getDate(-8),   rootPath: eventsGeneralRootPath,    nodeName: "completed-event-3-462de6f4-4016-4016-8d56-06c6463dd969"],
        [startDate: getDate(-9),    endDate: getDate(-6),   rootPath: eventsGeneralRootPath,    nodeName: "completed-event-4-3bf92500-9fa3-459d-a52f-3cee615c6cce"],
        [startDate: getDate(-8),    endDate: getDate(-6),   rootPath: eventsAdditionalRootPath, nodeName: "test-completed-event-5-de2f27fb-ba4d-42fd-9f3e-2805e10ff1d2",    name: "Test Completed Event 5"],
        [startDate: getDate(-2),    endDate: getDate(1),    rootPath: eventsGeneralRootPath,    nodeName: "ongoing-event-1-4dd955a0-20e2-434a-9a0e-7b69dcf0bc50"],
        [startDate: getDate(-1),    endDate: getDate(1),    rootPath: eventsGeneralRootPath,    nodeName: "ongoing-event-2-c2b9dba4-f1a3-4663-b785-507930d25bdc"],
        [startDate: getDate(-1),    endDate: getDate(1),    rootPath: eventsAdditionalRootPath, nodeName: "test-ongoing-event-3-9c7845b0-3588-4f53-8094-a8a72e401e88",      name: "Test Ongoing Event 3"],
        [startDate: getDate(-1),    endDate: getDate(2),    rootPath: eventsAdditionalRootPath, nodeName: "test-ongoing-event-4-990a0b74-1898-451e-af09-c3134cd18749",      name: "Test Ongoing Event 4"],
        [startDate: getDate(2),     endDate: getDate(4),    rootPath: eventsGeneralRootPath,    nodeName: "upcoming-event-1-2a4e4d2f-d128-4f5c-b0e4-e7f1fd6eaf46"],
        [startDate: getDate(5),     endDate: getDate(7),    rootPath: eventsGeneralRootPath,    nodeName: "upcoming-event-2-60f582b8-423c-4a50-9be1-95e697326e24"],
        [startDate: getDate(6),     endDate: getDate(9),    rootPath: eventsGeneralRootPath,    nodeName: "upcoming-event-3-f6898102-3bb3-4fcd-8ddb-b675245c509e"],
        [startDate: getDate(11),    endDate: getDate(13),   rootPath: eventsAdditionalRootPath, nodeName: "test-upcoming-event-4-f48c8443-8844-4d94-88ce-357e5015000e",     name: "Test Upcoming Event 4"],
        [startDate: getDate(21),    endDate: getDate(24),   rootPath: eventsAdditionalRootPath, nodeName: "test-upcoming-event-5-6fb86141-175c-4544-a884-0cae4aad20a6",     name: "Test Upcoming Event 5"]
]

def activatedEventPagesPath = ["/content/epam-mentoring-2-2024/testevents/activated_event_page/jcr:content"]
def deactivatedEventPagesPath = ["/content/epam-mentoring-2-2024/testevents/deactivated_event_page/jcr:content"]

try {
    events.each { eventData ->
        updateEventData(eventData)
    }

    (activatedEventPagesPath + deactivatedEventPagesPath).each { pagePath ->
        def pageNode = session.getNode(pagePath)
        if (!pageNode.hasProperty("cq:lastReplicationAction")) {
            if (activatedEventPagesPath.contains(pagePath)) {
                activate(pagePath)
                println "Page activated (path: ${pagePath}). No previous activation history found."
            } else if (deactivatedEventPagesPath.contains(pagePath)) {
                activate(pagePath)
                println "Page activated as part of deactivation process (path: ${pagePath}). No previous activation history found."
                deactivate(pagePath)
                println "Page deactivated (path: ${pagePath}). No previous activation history found."
            } else {
                println "Page remains activated (path: ${pagePath}). No changes were needed."
            }
        } else {
            def lastReplicationAction = pageNode.getProperty("cq:lastReplicationAction").getString()
            if (lastReplicationAction == "Activate") {
                if (deactivatedEventPagesPath.contains(pagePath)) {
                    deactivate(pagePath)
                    println "Page deactivated (path: ${pagePath}). Previously activated."
                } else {
                    println "Page remains activated (path: ${pagePath}). No changes were needed."
                }
            } else if (lastReplicationAction == "Deactivate") {
                if (activatedEventPagesPath.contains(pagePath)) {
                    activate(pagePath)
                    println "Page activated (path: ${pagePath}). Previously deactivated."
                } else {
                    println "Page remains deactivated (path: ${pagePath}). No changes were needed."
                }
            }
        }
    }

    save()
    println "Script executed successfully!"
} catch (Exception exception) {
    log.error("Script execution failed.", exception)
    println "An error occurred during script execution: ${exception}"
}

def updateEventData(eventData) {
    def operationMessage = "updated"
    def path = eventData.rootPath + eventData.nodeName;
    if (eventData.rootPath == eventsAdditionalRootPath && !session.nodeExists(path)) {
        operationMessage = "created"
        def rootNode = session.getNode(eventsAdditionalRootPath)
        def eventNode = rootNode.addNode(eventData.nodeName, "epm:event")
        eventNode.setProperty("name", eventData.name)
        setDateProperties(eventNode, eventData)
    } else {
        def eventNode = session.getNode(path)
        setDateProperties(eventNode, eventData)
    }

    println "Event successfully ${operationMessage} (path: ${path}). Event properties: " +
            "\tstartDate='${dateLogFormatter.format(eventData.startDate.time)}', " +
            "\tendDate='${dateLogFormatter.format(eventData.endDate.time)}'"
}

def static setDateProperties(eventNode, eventData) {
    eventNode.setProperty("startDate", eventData.startDate)
    eventNode.setProperty("endDate", eventData.endDate)
}

static def getDate(int daysToAdd) {
    def calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, daysToAdd)
    return calendar
}
