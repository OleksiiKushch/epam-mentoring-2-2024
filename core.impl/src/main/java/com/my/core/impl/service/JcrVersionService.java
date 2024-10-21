package com.my.core.impl.service;

import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.exception.JcrVersionServiceException;
import com.my.core.impl.utils.JcrUtils;
import com.my.core.impl.utils.ValidationUtils;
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
import java.util.List;
import java.util.UUID;

@Component (
        service = VersionService.class,
        immediate = true
)
@Designate (ocd = JcrVersionService.Configuration.class)
public class JcrVersionService implements VersionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(JcrVersionService.class);

    private static final String NODE_IS_NULL_ERROR_MESSAGE = "Node cannot be null.";
    private static final String VERSION_NAME_IS_EMPTY_ERROR_MESSAGE = "Version name cannot be empty.";

    private static final String VERSION_ALREADY_EXISTS_ERROR_MESSAGE = "Version node with name \"%s\" already exists.";
    private static final String VERSION_HISTORY_DOES_NOT_EXIST_ERROR_MESSAGE = "No version history present for node (path: \"%s\").";
    private static final String VERSION_DOES_NOT_EXIST_ERROR_MESSAGE = "Version with name \"%s\" does not exist.";

    private static final String PROPERTY_IS_PROTECTED_LOG_MESSAGE =
            "Property with name \"{}\" is protected. Saved (copied) just as a backup and with name \"{}\".";

    private static final String VERSIONED_PROTECTED_PROPERTY_NAMESPACE = "vpp";
    private static final String VERSION_HISTORY_PROPERTY = "versionHistory";
    private static final String CURRENT_VERSION_PROPERTY = "currentVersion";
    private static final List<String> VERSIONING_RELATED_PROPERTIES = List.of(VERSION_HISTORY_PROPERTY, CURRENT_VERSION_PROPERTY);

    private String rootPath;

    @Activate
    protected void activate(Configuration configuration) {
        this.rootPath = configuration.rootPath();
    }

    @Override
    public void createVersion(Node node, String versionName) {
        validateArguments(node, versionName);
        try {
            Session session = node.getSession();
            Node versionsRootNode = JcrUtils.getOrCreateNode(session, rootPath);
            Node versionHistoryNode;
            if (node.hasProperty(VERSION_HISTORY_PROPERTY)) {
                versionHistoryNode = getVersionHistoryNode(session, node);
                if (versionHistoryNode.hasNode(versionName)) {
                    throwException(fromErrorMessage(VERSION_ALREADY_EXISTS_ERROR_MESSAGE, versionName));
                }
            } else {
                versionHistoryNode = createVersionHistoryNode(session, versionsRootNode);
                node.setProperty(VERSION_HISTORY_PROPERTY, versionHistoryNode);
            }
            createVersionNode(node, versionName, versionHistoryNode);
            node.setProperty(CURRENT_VERSION_PROPERTY, versionName);
            session.save();
        } catch (RepositoryException exception) {
            wrapCheckedException(exception);
        }
    }

    private Node createVersionHistoryNode(Session session, Node versionsRootNode) throws RepositoryException {
        Node versionHistoryNode = versionsRootNode.addNode(getTempUniqueName(), JcrConstants.NT_UNSTRUCTURED);
        versionHistoryNode.addMixin(NodeType.MIX_REFERENCEABLE);
        return JcrUtils.renameNode(session, versionHistoryNode, versionHistoryNode.getIdentifier());
    }

    private String getTempUniqueName() {
        return UUID.randomUUID().toString();
    }

    private void createVersionNode(Node versionedNode, String versionName, Node versionHistoryNode) throws RepositoryException {
        Node versionNode = versionHistoryNode.addNode(versionName, JcrConstants.NT_UNSTRUCTURED);
        copyPropertiesToVersionNode(versionedNode, versionNode);
    }

    private void copyPropertiesToVersionNode(Node source, Node target) throws RepositoryException {
        PropertyIterator properties = source.getProperties();
        while (properties.hasNext()) {
            Property property = properties.nextProperty();
            String propertyName = property.getName();
            if (VERSIONING_RELATED_PROPERTIES.contains(propertyName) || JcrConstants.JCR_MIXINTYPES.equals(propertyName)) {
                continue;
            }
            if (property.getDefinition().isProtected()) {
                String versionedProtectedPropertyName = getVersionedProtectedPropertyName(propertyName);
                JcrUtils.copyProperty(property, versionedProtectedPropertyName, target);
                LOGGER.debug(PROPERTY_IS_PROTECTED_LOG_MESSAGE, propertyName, versionedProtectedPropertyName);
            } else {
                JcrUtils.copyProperty(property, propertyName, target);
            }
        }
        JcrUtils.copyMixinTypes(source, target);
    }

    private String getVersionedProtectedPropertyName(String currentName) {
        return VERSIONED_PROTECTED_PROPERTY_NAMESPACE + GeneralConstants.COLON + currentName.replace(GeneralConstants.COLON, GeneralConstants.UNDERSCORE);
    }

    @Override
    public void restoreVersion(Node node, String versionName) {
        validateArguments(node, versionName);
        try {
            Session session = node.getSession();
            Node versionHistoryNode;
            if (node.hasProperty(VERSION_HISTORY_PROPERTY)) {
                versionHistoryNode = getVersionHistoryNode(session, node);
                if (!versionHistoryNode.hasNode(versionName)) {
                    throwException(fromErrorMessage(VERSION_DOES_NOT_EXIST_ERROR_MESSAGE, versionName));
                }
                removeOriginalProperties(node);
                copyPropertiesToOriginalNode(versionHistoryNode.getNode(versionName), node);
                node.setProperty(CURRENT_VERSION_PROPERTY, versionName);
                session.save();
            } else {
                throwException(fromErrorMessage(VERSION_HISTORY_DOES_NOT_EXIST_ERROR_MESSAGE, node.getPath()));
            }
        } catch (RepositoryException exception) {
            wrapCheckedException(exception);
        }
    }

    private void removeOriginalProperties(Node originalNode) throws RepositoryException {
        PropertyIterator properties = originalNode.getProperties();
        while (properties.hasNext()) {
            Property property = properties.nextProperty();
            if (!VERSIONING_RELATED_PROPERTIES.contains(property.getName()) && !property.getDefinition().isProtected()) {
                property.remove();
            }
        }
        JcrUtils.removeMixinTypes(originalNode);
    }

    private void copyPropertiesToOriginalNode(Node source, Node target) throws RepositoryException {
        PropertyIterator properties = source.getProperties();
        while (properties.hasNext()) {
            Property property = properties.nextProperty();
            String propertyName = property.getName();
            if (!property.getDefinition().isProtected() &&
                    !VERSIONED_PROTECTED_PROPERTY_NAMESPACE.equals(JcrUtils.getNamespace(property))) {
                JcrUtils.copyProperty(property, propertyName, target);
            }
        }
        JcrUtils.copyMixinTypes(source, target);
    }

    private Node getVersionHistoryNode(Session session, Node node) throws RepositoryException {
        return session.getNodeByIdentifier(node.getProperty(VERSION_HISTORY_PROPERTY).getString());
    }

    private void validateArguments(Node node, String versionName) {
        ValidationUtils.notNull(node, NODE_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notEmptyString(versionName, VERSION_NAME_IS_EMPTY_ERROR_MESSAGE);
    }

    private String fromErrorMessage(String message, Object... args) {
        return String.format(message, args);
    }

    private void throwException(String errorMessage) {
        LOGGER.error(errorMessage);
        throw new JcrVersionServiceException(errorMessage);
    }

    private void wrapCheckedException(Exception exception) {
        LOGGER.error(exception.getMessage());
        throw new JcrVersionServiceException(exception);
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
