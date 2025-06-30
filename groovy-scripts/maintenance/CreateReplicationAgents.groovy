def path = "/etc/replication/agents.author/publish/jcr:content"
def node = session.getNode(path)

if (node != null && node.hasProperty("enabled")) {
    node.setProperty("enabled", false)
    session.save()
    println "Replication agent at ${path} has been disabled."
} else if (node != null) {
    node.setProperty("enabled", false)
    session.save()
    println "Property 'enabled' was not present but has been added and set to false at ${path}."
} else {
    println "Node not found at ${path}."
}

def agentName = "publish0"
def agentsPath = "/etc/replication/agents.author"
def agentRoot = getNode(agentsPath)

def agentPage = agentRoot.hasNode(agentName) ? agentRoot.getNode(agentName) : agentRoot.addNode(agentName, "cq:Page")

def contentNode = agentPage.hasNode("jcr:content") ? agentPage.getNode("jcr:content") : agentPage.addNode("jcr:content", "nt:unstructured")

contentNode.setProperty("sling:resourceType", "cq/replication/components/agent")
contentNode.setProperty("cq:template", "/libs/cq/replication/templates/agent")
contentNode.setProperty("enabled", "true")
contentNode.setProperty("transportUser", "admin")
contentNode.setProperty("transportPassword", "{DES}8aadb625ced91ac483390ebc10640cdf")
contentNode.setProperty("serializationType", "durbo")
contentNode.setProperty("retryDelay", "60000")
contentNode.setProperty("logLevel", "error")
contentNode.setProperty("triggerReceive", "false")
contentNode.setProperty("triggerModified", "false")
contentNode.setProperty("queueBatchMode", "false")
contentNode.setProperty("transportUri", "http://localhost:4503/bin/receive?sling:authRequestLogin=1")
contentNode.setProperty("jcr:title", agentName)
contentNode.setProperty("jcr:description", "Agent that replicates")

session.save()
println "Replication agent '${agentName}' created under ${agentsPath}"
