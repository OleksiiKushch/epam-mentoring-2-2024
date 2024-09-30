package com.my.core.impl.utils;

import com.my.core.impl.constants.Constants;
import org.apache.commons.lang.StringUtils;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.io.File;
import java.nio.file.Paths;

public class JcrUtils {

    private static final String SESSION_IS_NULL_ERROR_MESSAGE = "Session cannot be null.";
    private static final String NODE_IS_NULL_ERROR_MESSAGE = "Node cannot be null.";
    private static final String PATH_IS_EMPTY_ERROR_MESSAGE = "Path cannot be empty.";
    private static final String NAME_IS_EMPTY_ERROR_MESSAGE = "Name cannot be empty.";

    public static Node getOrCreateNode(Session session, String path) throws RepositoryException {
        ValidationUtils.notNull(session, SESSION_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notEmptyString(path, PATH_IS_EMPTY_ERROR_MESSAGE);
        return session.nodeExists(path) ? session.getNode(path) : createNodeByPath(session, path);
    }

    private static Node createNodeByPath(Session session, String path) throws RepositoryException {
        Node currentNode = session.getRootNode();
        for (String segment : StringUtils.split(path, Constants.SLASH)) {
            if (currentNode.hasNode(segment)) {
                currentNode = currentNode.getNode(segment);
            } else {
                currentNode = currentNode.addNode(segment);
            }
        }
        session.save();
        return currentNode;
    }

    public static Node renameNode(Session session, Node node, String name) throws RepositoryException {
        ValidationUtils.notNull(session, SESSION_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notNull(node, NODE_IS_NULL_ERROR_MESSAGE);
        ValidationUtils.notEmptyString(name, NAME_IS_EMPTY_ERROR_MESSAGE);

        String currentPath = node.getPath();
        String newPath = getNewPath(currentPath, name);
        session.move(currentPath, newPath);
        session.save();
        return session.getNode(newPath);
    }

    private static String getNewPath(String currentPath, String newNameOfLastSegment) {
        return Paths.get(currentPath)
                .getParent()
                .resolve(newNameOfLastSegment)
                .toString()
                .replace(File.separator, Constants.SLASH);
    }
}
