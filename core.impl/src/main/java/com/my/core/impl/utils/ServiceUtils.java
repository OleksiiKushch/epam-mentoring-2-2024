package com.my.core.impl.utils;

import org.osgi.framework.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;

public class ServiceUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceUtils.class);

    private ServiceUtils() {}

    public static String getNodePath(Node node) {
        try {
            return node.getPath();
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }

    public static String getNodeStringProperty(Node node, String propertyName) {
        try {
            return node.getProperty(propertyName)
                    .getValue()
                    .getString();
        } catch (RepositoryException exception) {
            LOGGER.error(exception.getMessage());
            throw new ServiceException(exception.getMessage());
        }
    }
}
