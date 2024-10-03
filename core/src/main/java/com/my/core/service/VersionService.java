package com.my.core.service;

import javax.jcr.Node;

public interface VersionService {

    void createVersion(Node node, String versionName);

    void restoreVersion(Node node, String versionName);
}
