import java.text.SimpleDateFormat

def events = [
        [name: "Test Completed Event 1",    startDate: getDate(-20),    endDate: getDate(-18), rootPath: "/content/epam-mentoring-2-2024/epamevents/jcr:content"],
        [name: "Test Completed Event 2",    startDate: getDate(-15),    endDate: getDate(-12), rootPath: "/content/epam-mentoring-2-2024/epamevents/jcr:content"],
        [name: "Test Completed Event 3",    startDate: getDate(-9),     endDate: getDate(-8), rootPath: "/etc/epam-mentoring-2-2024/events"],
        [name: "Test Completed Event 4",    startDate: getDate(-9),     endDate: getDate(-6), rootPath: "/content/epam-mentoring-2-2024/epamevents/jcr:content"],
        [name: "Test Ongoing Event 1",      startDate: getDate(-2),     endDate: getDate(1), rootPath: "/content/epam-mentoring-2-2024/epamevents/jcr:content"],
        [name: "Test Ongoing Event 2",      startDate: getDate(-1),     endDate: getDate(1), rootPath: "/content/epam-mentoring-2-2024/epamevents/jcr:content"],
        [name: "Test Upcoming Event 1",     startDate: getDate(2),      endDate: getDate(4), rootPath: "/content/epam-mentoring-2-2024/epamevents/jcr:content"],
        [name: "Test Upcoming Event 2",     startDate: getDate(5),      endDate: getDate(7), rootPath: "/etc/epam-mentoring-2-2024/events"],
        [name: "Test Upcoming Event 3",     startDate: getDate(6),      endDate: getDate(9), rootPath: "/etc/epam-mentoring-2-2024/events"]
]

def eventPagesRootPath = "/content/epam-mentoring-2-2024"
def eventPageTemplate = "/conf/epam-mentoring-2-2024/settings/wcm/templates/event-page"

def eventPages = [
        [name: "activated_test_event_page",         title: "Activated Test Event Page",],
        [name: "deactivate_test_event_page",        title: "Deactivate Test Event Page"],
        [name: "never_activated_test_event_page",   title: "Never Activated Test Event Page"],
        [name: "test_event_page_1",                 title: "Test Event Page 1"],
        [name: "test_event_page_2",                 title: "Test Event Page 2"],
        [name: "test_event_page_3",                 title: "Test Event Page 3"]
]

def dateLogFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

try {
    events.each { eventData ->
        def newEvent = createEvent(eventData, dateLogFormatter)
        eventData.path = newEvent.path
    }

    eventPages.each { eventPageData ->
        def newEventPage = pageManager.create(eventPagesRootPath, eventPageData.name, eventPageTemplate, eventPageData.title)
        if (newEventPage) {
            println "Event page '${eventPageData.title}' successfully created under the path: '${newEventPage.path}'"

            if (eventPageData.name == "activated_test_event_page") {
                activate(newEventPage.path)
            } else if (eventPageData.name == "deactivate_test_event_page") {
                activate(newEventPage.path)
                deactivate(newEventPage.path)
            }
        }
    }

    save()
    println "Script executed successfully!"
} catch (Exception exception) {
    log.error("Script execution failed.", exception)
    println "An error occurred during script execution: ${exception}"
}

def createEvent(eventData, dateLogFormatter) {
    def rootNode = session.getNode(eventData.rootPath)
    def randomId = UUID.randomUUID().toString()
    def nodeName = eventData.name.replaceAll("\\s", "-").toLowerCase() + "-" + randomId
    def eventNode = rootNode.addNode(nodeName, "epm:event")
    eventNode.setProperty("name", eventData.name)
    eventNode.setProperty("startDate", eventData.startDate)
    eventNode.setProperty("endDate", eventData.endDate)

    println "Event successfully created under the path: ${rootNode.path}. Event properties: name='${nodeName}', " +
            "\tstartDate='${dateLogFormatter.format(eventData.startDate.time)}', " +
            "\tendDate='${dateLogFormatter.format(eventData.endDate.time)}'"

    return eventNode
}

static def getDate(int daysToAdd) {
    def calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, daysToAdd)
    return calendar
}
