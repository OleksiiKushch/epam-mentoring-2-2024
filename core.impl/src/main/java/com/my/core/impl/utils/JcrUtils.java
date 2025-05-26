package com.my.core.impl.utils;

import com.my.core.impl.constants.GeneralConstants;
import org.apache.commons.lang3.StringUtils;

import javax.jcr.Node;
import javax.jcr.Property;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.Value;
import javax.jcr.nodetype.NodeType;
import javax.jcr.observation.Event;
import java.io.File;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

public final class JcrUtils {

    private static final String SESSION_IS_NULL_ERROR_MESSAGE = "Session cannot be null.";
    private static final String NODE_IS_NULL_ERROR_MESSAGE = "Node cannot be null.";
    private static final String SOURCE_NODE_IS_NULL_ERROR_MESSAGE = "Source node cannot be null.";
    private static final String TARGET_NODE_IS_NULL_ERROR_MESSAGE = "Target node cannot be null.";
    private static final String PROPERTY_IS_NULL_ERROR_MESSAGE = "Property cannot be null.";
    private static final String PATH_IS_EMPTY_ERROR_MESSAGE = "Path cannot be empty.";
    private static final String NAME_IS_EMPTY_ERROR_MESSAGE = "Name cannot be empty.";
    private static final String PROPERTY_NAME_IS_EMPTY_ERROR_MESSAGE = "Property name cannot be empty.";

    public static final Map<Integer, String> eventTypeNames = Map.of(
            Event.NODE_ADDED, "Added",
            Event.NODE_REMOVED, "Removed",
            Event.PROPERTY_CHANGED, "Changed Property"
    );

    private JcrUtils() {}

    public static Node getOrCreateNode(Session session, String path) throws RepositoryException {
        ValidationUtils.notNull(session, SESSION_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notEmptyString(path, PATH_IS_EMPTY_ERROR_MESSAGE);
        return session.nodeExists(path) ? session.getNode(path) : createNodeByPath(session, path);
    }

    private static Node createNodeByPath(Session session, String path) throws RepositoryException {
        Node currentNode = session.getRootNode();
        for (String segment : StringUtils.split(path, GeneralConstants.SLASH)) {
            if (currentNode.hasNode(segment)) {
                currentNode = currentNode.getNode(segment);
            } else {
                currentNode = currentNode.addNode(segment);
            }
        }
        return currentNode;
    }

    public static Node renameNode(Session session, Node node, String name) throws RepositoryException {
        ValidationUtils.notNull(session, SESSION_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notNull(node, NODE_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notEmptyString(name, NAME_IS_EMPTY_ERROR_MESSAGE);

        String currentPath = node.getPath();
        String newPath = getNewPath(currentPath, name);
        session.move(currentPath, newPath);
        return session.getNode(newPath);
    }

    private static String getNewPath(String currentPath, String newNameOfLastSegment) {
        return Paths.get(currentPath)
                .getParent()
                .resolve(newNameOfLastSegment)
                .toString()
                .replace(File.separator, GeneralConstants.SLASH);
    }

    public static String getNamespace(Property property) throws RepositoryException {
        ValidationUtils.notNull(property, PROPERTY_IS_NULL_ERROR_MESSAGE);
        if (property.getName().contains(GeneralConstants.COLON)) {
            return Arrays.stream(property.getName().split(GeneralConstants.COLON))
                    .findFirst().orElse(StringUtils.EMPTY);
        }
        return StringUtils.EMPTY;
    }

    public static void copyProperty(Property property, String propertyName, Node target) throws RepositoryException {
        ValidationUtils.notNull(property, PROPERTY_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notNull(target, TARGET_NODE_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notEmptyString(propertyName, PROPERTY_NAME_IS_EMPTY_ERROR_MESSAGE);

        if (property.isMultiple()) {
            target.setProperty(propertyName, property.getValues());
        } else {
            target.setProperty(propertyName, property.getValue());
        }
    }

    public static void copyMixinTypes(Node source, Node target) throws RepositoryException {
        ValidationUtils.notNull(source, SOURCE_NODE_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notNull(target, TARGET_NODE_IS_NULL_ERROR_MESSAGE);
        for (NodeType mixinType : source.getMixinNodeTypes()) {
            target.addMixin(mixinType.getName());
        }
    }

    public static void removeMixinTypes(Node node) throws RepositoryException {
        ValidationUtils.notNull(node, NODE_IS_NULL_ERROR_MESSAGE);
        for (NodeType mixinType : node.getMixinNodeTypes()) {
            node.removeMixin(mixinType.getName());
        }
    }

    public static String getPropertyOrEmptyString(Node node, String strProperty) throws RepositoryException {
        ValidationUtils.notNull(node, NODE_IS_NULL_ERROR_MESSAGE);
        Property property = node.getProperty(strProperty);
        if (Objects.isNull(property))
            return StringUtils.EMPTY;

        Value value = property.getValue();
        if (Objects.isNull(value))
            return StringUtils.EMPTY;

        return value.getString();
    }
}
