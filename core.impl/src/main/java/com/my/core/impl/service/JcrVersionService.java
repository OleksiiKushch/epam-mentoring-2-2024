package com.my.core.impl.service;

import com.my.core.impl.exception.VersionServiceException;
import com.my.core.impl.utils.Utils;
import com.my.core.service.VersionService;
import org.apache.jackrabbit.JcrConstants;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.Property;
import javax.jcr.PropertyIterator;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.nodetype.NodeType;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component (
        service = VersionService.class,
        immediate = true
)
@Designate (ocd = JcrVersionService.Configuration.class)
public class JcrVersionService implements VersionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JcrVersionService.class);

    private static final String VERSION_ALREADY_EXISTS_ERROR_MESSAGE = "Version node with name \"%s\" already exists.";
    private static final String VERSION_HISTORY_DOES_NOT_EXIST_ERROR_MESSAGE = "No version history present for node (path: \"%s\").";
    private static final String VERSION_DOES_NOT_EXIST_ERROR_MESSAGE = "Version with name \"%s\" does not exist.";
    private static final String PROPERTY_IS_PROTECTED_LOG_MESSAGE = "Property with name \"{}\" is protected. Cannot be copied for version.";
    private static final String PROPERTY_IS_MULTIPLE_LOG_MESSAGE = "Property with name \"{}\" is multiple.";

    private static final String VERSION_HISTORY_PROPERTY = "versionHistory";
    private static final String CURRENT_VERSION_PROPERTY = "currentVersion";
    private static final List<String> VERSIONING_RELATED_PROPERTIES = List.of(VERSION_HISTORY_PROPERTY, CURRENT_VERSION_PROPERTY);

    private String rootPath;

    @Activate
    protected void activate(Configuration configuration) {
        this.rootPath = configuration.rootPath();
    }

    @Override
    public void createVersion(Node node, String versionName) throws RepositoryException {
        // TODO: validate node
        Session session = node.getSession();
        Node versionsRootNode = Utils.getOrCreateNode(session, rootPath);
        Node versionHistoryNode;
        if (node.hasProperty(VERSION_HISTORY_PROPERTY)) {
            versionHistoryNode = getVersionHistoryNode(session, node);
            if (versionHistoryNode.hasNode(versionName)) {
                String errorMessage = String.format(VERSION_ALREADY_EXISTS_ERROR_MESSAGE, versionName);
                LOGGER.error(errorMessage);
                throw new VersionServiceException(errorMessage);
            }
        } else {
            versionHistoryNode = createVersionHistoryNode(session, node, versionsRootNode);
            node.setProperty(VERSION_HISTORY_PROPERTY, versionHistoryNode);
        }
        Node versionNode = versionHistoryNode.addNode(versionName, JcrConstants.NT_UNSTRUCTURED);
        copyProperties(node, versionNode);
        node.setProperty(CURRENT_VERSION_PROPERTY, versionName);
        session.save();
    }

    private Node createVersionHistoryNode(Session session, Node versionedNode, Node versionsRootNode) throws RepositoryException {
        Node tempNode = versionsRootNode.addNode(getTempUniqueName(versionedNode), JcrConstants.NT_UNSTRUCTURED);
        tempNode.addMixin(NodeType.MIX_REFERENCEABLE);
        session.save();
        return Utils.renameNode(session, tempNode, tempNode.getIdentifier());
    }

    private String getTempUniqueName(Node node) throws RepositoryException {
        return Integer.toString(node.getPath().hashCode());
    }

    private void copyProperties(Node source, Node target) throws RepositoryException {
        PropertyIterator properties = source.getProperties();
        while (properties.hasNext()) {
            Property property = properties.nextProperty();
            String propertyName = property.getName();
            // TODO: primary type should be copied as well, but should have a different name
            //  (to avoid collisions with primary type of the version node)
            if (VERSIONING_RELATED_PROPERTIES.contains(propertyName)) {
                continue;
            }
            if (property.getDefinition().isProtected()) {
                LOGGER.debug(PROPERTY_IS_PROTECTED_LOG_MESSAGE, propertyName);
                continue;
            }
            if (property.isMultiple()) {
                LOGGER.debug(PROPERTY_IS_MULTIPLE_LOG_MESSAGE, propertyName);
                target.setProperty(propertyName, property.getValues());
            } else {
                target.setProperty(propertyName, property.getValue());
            }
        }
    }

    @Override
    public void restoreVersion(Node node, String versionName) throws RepositoryException {
        // TODO: validate node
        Session session = node.getSession();
        Node versionHistoryNode;
        if (node.hasProperty(VERSION_HISTORY_PROPERTY)) {
            versionHistoryNode = getVersionHistoryNode(session, node);
            if (!versionHistoryNode.hasNode(versionName)) {
                String errorMessage = String.format(VERSION_DOES_NOT_EXIST_ERROR_MESSAGE, versionName);
                LOGGER.error(errorMessage);
                throw new VersionServiceException(errorMessage);
            }
            copyPropertiesToOriginal(node, versionHistoryNode.getNode(versionName));
            node.setProperty(CURRENT_VERSION_PROPERTY, versionName);
            session.save();
        } else {
            String errorMessage = String.format(VERSION_HISTORY_DOES_NOT_EXIST_ERROR_MESSAGE, node.getPath());
            LOGGER.error(errorMessage);
            throw new VersionServiceException(errorMessage);
        }
    }

    private void copyPropertiesToOriginal(Node original, Node version) throws RepositoryException {
        Set<String> versionProperties = new HashSet<>();
        PropertyIterator properties = version.getProperties();
        while (properties.hasNext()) {
            Property property = properties.nextProperty();
            if (property.getDefinition().isProtected()) {
                // TODO: add debug log
                continue;
            }
            String propertyName = property.getName();
            if (property.isMultiple()) {
                // TODO: add debug log
                original.setProperty(propertyName, property.getValues());
            } else {
                // TODO: add debug log
                original.setProperty(propertyName, property.getValue());
            }
            versionProperties.add(propertyName);
        }

        properties = original.getProperties();
        while (properties.hasNext()) {
            Property property = properties.nextProperty();
            if (!versionProperties.contains(property.getName())
                    && !property.getDefinition().isProtected()
                    && !VERSIONING_RELATED_PROPERTIES.contains(property.getName())) {
                property.remove();
            }
        }
    }

    /**
     * Verify node type ...
     */
    private void validateTargetNode(Node node) throws RepositoryException {
        String nodeType = node.getPrimaryNodeType().getName();
        if (!nodeType.equals(JcrConstants.NT_UNSTRUCTURED) && !nodeType.equals("cq:PageContent")) {
            throw new IllegalArgumentException("Unsupported node type: " + nodeType);
        }
    }

    private Node getVersionHistoryNode(Session session, Node node) throws RepositoryException {
        return session.getNodeByIdentifier(node.getProperty(VERSION_HISTORY_PROPERTY).getString());
    }

    @ObjectClassDefinition (
            name = "Versioning Service Configuration",
            description = "Configuration for JCR Version Service."
    )
    @interface Configuration {

        @AttributeDefinition (
                name = "Root Path",
                description = "Root path in the JCR repository where versions will be stored."
        )
        String rootPath() default "/var/versions";
    }
}
