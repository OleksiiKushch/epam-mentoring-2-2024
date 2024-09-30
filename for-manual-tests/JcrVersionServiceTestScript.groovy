import javax.jcr.Session
import javax.jcr.Node

import com.my.core.service.VersionService

def bundleContext = binding.variables.bundleContext
VersionService versionService = bundleContext.getService(bundleContext.getServiceReference(VersionService.class.name))

def nodePath1 = "/content/we-retail/us/en/men/jcr:content"
def nodePath2 = "/content/we-retail/us/en/men/jcr:content/root/responsivegrid/product_grid"
Node node = resourceResolver.adaptTo(Session.class).getNode(nodePath2)
versionService.createVersion(node, "a1")
// versionService.restoreVersion(node, "a1")