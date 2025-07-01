def dispatcherFlushAgentPath = "/etc/replication/agents.publish/flush"

try {
    activate(dispatcherFlushAgentPath)
    save()
} catch (Exception exception) {
    log.error("Script execution failed.", exception)
    println "An error occurred during script execution: ${exception}"
}