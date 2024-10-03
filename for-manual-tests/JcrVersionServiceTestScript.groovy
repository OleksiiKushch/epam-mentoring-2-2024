/**
 * Script for manually testing the functionality of JcrVersionService.
 */

import com.my.core.service.VersionService

VersionService versionService = getService(VersionService);

def nodePath1 = "/content/we-retail/us/en/men/jcr:content"
def nodePath2 = "/content/we-retail/us/en/men/jcr:content/root/responsivegrid/product_grid"
Node node = getNode(nodePath2)
versionService.createVersion(node, "a1")
// versionService.restoreVersion(node, "a1")