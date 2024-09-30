package com.my.core.service;

import javax.jcr.Node;
import javax.jcr.RepositoryException;

public interface VersionService {

    void createVersion(Node node, String versionName) throws RepositoryException;

    void restoreVersion(Node node, String versionName) throws RepositoryException;
}
