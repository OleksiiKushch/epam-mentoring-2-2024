package com.my.core.impl.utils;

import com.my.core.impl.constants.Constants;
import org.apache.commons.lang.StringUtils;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import java.io.File;
import java.nio.file.Paths;

public class Utils {

    public static Node getOrCreateNode(Session session, String path) throws RepositoryException {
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
