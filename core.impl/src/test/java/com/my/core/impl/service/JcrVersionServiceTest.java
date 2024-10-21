package com.my.core.impl.service;

import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.exception.JcrVersionServiceException;
import org.apache.commons.lang3.StringUtils;
import org.apache.jackrabbit.JcrConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.jcr.Node;
import javax.jcr.Property;
import javax.jcr.PropertyIterator;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.Value;
import javax.jcr.nodetype.NodeType;
import javax.jcr.nodetype.PropertyDefinition;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class JcrVersionServiceTest {

    private static final String VERSION_HISTORY_PROPERTY = "versionHistory";
    private static final String CURRENT_VERSION_PROPERTY = "currentVersion";
    private static final String JCR_TITLE_PROPERTY = "jcr:title";
    private static final String PAGES_PROPERTY = "pages";
    private static final String LIVE_RELATIONSHIP_MIXIN_TYPE = "cq:LiveRelationship";
    private static final String LIVE_SYNC_MIXIN_TYPE = "cq:LiveSync";

    private static final String VERSION_NAME = "a1";
    private static final String ROOT_PATH = "/var/versions";
    private static final String VERSION_HISTORY_UUID = "fff08639-8204-478a-a2fd-2e2acc912d81";
    private static final String VERSION_HISTORY_NODE_PAHT_BEFORE_RENAME =
            ROOT_PATH + GeneralConstants.SLASH + "0988d735-82a3-4164-831d-8adec7137b2f";
    private static final String VERSION_HISTORY_NODE_PAHT_AFTER_RENAME = ROOT_PATH + GeneralConstants.SLASH + VERSION_HISTORY_UUID;
    private static final String VERSIONED_NODE_PATH = "/content/we-retail/us/en/men/jcr:content";

    private static final String EXPECTED_PRIMARY_TYPE_PROPERTY_NAME = "vpp:jcr_primaryType";
    private static final String EXPECTED_CREATED_PROPERTY_NAME = "vpp:jcr_created";
    private static final String EXPECTED_MERGE_FAILED_PROPERTY_NAME = "vpp:jcr_mergeFailed";

    private static final String NODE_IS_NULL_ERROR_MESSAGE = "Node cannot be null.";
    private static final String VERSION_NAME_IS_EMPTY_ERROR_MESSAGE = "Version name cannot be empty.";
    private static final String VERSION_ALREADY_EXISTS_ERROR_MESSAGE =
            "Version node with name \"" + VERSION_NAME + "\" already exists.";
    private static final String REPOSITORY_EXCEPTION_ERROR_MESSAGE = "Something went wrong (repository exception).";
    private static final String EXPECTED_REPOSITORY_EXCEPTION_ERROR_MESSAGE =
            RepositoryException.class.getName() + GeneralConstants.COLON + StringUtils.SPACE + REPOSITORY_EXCEPTION_ERROR_MESSAGE;
    private static final String VERSION_HISTORY_DOES_NOT_EXIST_ERROR_MESSAGE =
            "No version history present for node (path: \"" + VERSIONED_NODE_PATH + "\").";
    private static final String VERSION_DOES_NOT_EXIST_ERROR_MESSAGE =
            "Version with name \"" + VERSION_NAME + "\" does not exist.";

    @InjectMocks
    private JcrVersionService testInstance;

    @Mock
    private JcrVersionService.Configuration configuration;

    @Mock
    private Node versionedNode;

    @Mock
    private Session session;
    @Mock
    private Node versionRootNode;
    @Mock
    private Property versionHistoryProperty;
    @Mock
    private Node versionHistoryNode;
    @Mock
    private Node versionNode;
    @Mock
    private PropertyIterator originalProperties;
    @Mock
    private PropertyIterator versionProperties;
    @Mock
    private Property property;
    @Mock
    private PropertyDefinition propertyDefinition;
    @Mock
    private Value propertyValue;
    @Mock
    private NodeType liveRelationshipMixinType;
    @Mock
    private NodeType liveSyncMixinType;

    private Value[] propertyValues;
    private NodeType[] mixinTypes;
    private NodeType[] emptyMixinTypes;

    @BeforeEach
    public void setUp() {
        propertyValues = new Value[] {};
        emptyMixinTypes = new NodeType[] {};
        mixinTypes = new NodeType[] { liveRelationshipMixinType, liveSyncMixinType };
    }

    @Test
    public void shouldNotCopyVersionHistoryProperty_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        when(property.getName()).thenReturn(VERSION_HISTORY_PROPERTY);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode, never()).setProperty(eq(VERSION_HISTORY_PROPERTY), Mockito.any(Value.class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotCopyCurrentVersionProperty_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        when(property.getName()).thenReturn(CURRENT_VERSION_PROPERTY);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode, never()).setProperty(eq(CURRENT_VERSION_PROPERTY), any(Value.class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotCopyMixinTypesPropertyInGeneral_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        when(property.getName()).thenReturn(JcrConstants.JCR_MIXINTYPES);
        when(versionedNode.getMixinNodeTypes()).thenReturn(emptyMixinTypes);    // just for skip

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode, never()).setProperty(eq(JcrConstants.JCR_MIXINTYPES), any(Value[].class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopyMixinTypesProperty_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        when(property.getName()).thenReturn(JcrConstants.JCR_MIXINTYPES);       // just for skip
        when(versionedNode.getMixinNodeTypes()).thenReturn(mixinTypes);
        when(liveRelationshipMixinType.getName()).thenReturn(LIVE_RELATIONSHIP_MIXIN_TYPE);
        when(liveSyncMixinType.getName()).thenReturn(LIVE_SYNC_MIXIN_TYPE);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode).addMixin(LIVE_RELATIONSHIP_MIXIN_TYPE);
        verify(versionNode).addMixin(LIVE_SYNC_MIXIN_TYPE);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopyPrimaryTypeProperty_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        prepareProtectedPropertyWithValue();
        when(property.getName()).thenReturn(JcrConstants.JCR_PRIMARYTYPE);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode).setProperty(EXPECTED_PRIMARY_TYPE_PROPERTY_NAME, propertyValue);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopySomeProtectedProperty_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        prepareProtectedPropertyWithValue();
        when(property.getName()).thenReturn(JcrConstants.JCR_CREATED);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode).setProperty(EXPECTED_CREATED_PROPERTY_NAME, propertyValue);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopySomeProtectedMultipleProperty_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        prepareProtectedMultiplePropertyWithValue();
        when(property.getName()).thenReturn(JcrConstants.JCR_MERGEFAILED);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode).setProperty(EXPECTED_MERGE_FAILED_PROPERTY_NAME, propertyValues);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopySomeProperty_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        preparePropertyWithValue();
        when(property.getName()).thenReturn(JCR_TITLE_PROPERTY);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode).setProperty(JCR_TITLE_PROPERTY, propertyValue);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopySomeMultipleProperty_whenCreateVersion() throws RepositoryException {
        prepareHappyPathForCreatingVersion();
        prepareMultiplePropertyWithValue();
        when(property.getName()).thenReturn(PAGES_PROPERTY);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionNode).setProperty(PAGES_PROPERTY, propertyValues);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCreateVersionHistoryNode_whenCreateVersion() throws RepositoryException {
        when(configuration.rootPath()).thenReturn(ROOT_PATH);
        testInstance.activate(configuration);
        when(versionedNode.getSession()).thenReturn(session);
        when(session.nodeExists(ROOT_PATH)).thenReturn(true);
        when(session.getNode(ROOT_PATH)).thenReturn(versionRootNode);
        when(versionRootNode.addNode(anyString(), eq(JcrConstants.NT_UNSTRUCTURED))).thenReturn(versionHistoryNode);
        when(versionHistoryNode.getIdentifier()).thenReturn(VERSION_HISTORY_UUID);
        when(versionHistoryNode.getPath()).thenReturn(VERSION_HISTORY_NODE_PAHT_BEFORE_RENAME);
        when(session.getNode(VERSION_HISTORY_NODE_PAHT_AFTER_RENAME)).thenReturn(versionHistoryNode);
        when(versionHistoryNode.addNode(VERSION_NAME, JcrConstants.NT_UNSTRUCTURED)).thenReturn(versionNode);
        when(versionedNode.getProperties()).thenReturn(originalProperties);
        when(versionedNode.getMixinNodeTypes()).thenReturn(mixinTypes);

        assertDoesNotThrow(() -> testInstance.createVersion(versionedNode, VERSION_NAME));

        verify(versionHistoryNode).addMixin(NodeType.MIX_REFERENCEABLE);
        verify(session).move(VERSION_HISTORY_NODE_PAHT_BEFORE_RENAME, VERSION_HISTORY_NODE_PAHT_AFTER_RENAME);
        verify(versionedNode).setProperty(VERSION_HISTORY_PROPERTY, versionHistoryNode);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldThrowException_whenCreateVersion_andNodeIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.createVersion(null, VERSION_NAME));

        assertNotNull(exception);
        assertEquals(NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCreateVersion_andVersionNameIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.createVersion(versionedNode, null));

        assertNotNull(exception);
        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCreateVersion_andVersionNameIsEmpty() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.createVersion(versionedNode, StringUtils.EMPTY));

        assertNotNull(exception);
        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCreateVersion_andVersionNameIsBlank() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.createVersion(versionedNode, StringUtils.SPACE));

        assertNotNull(exception);
        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCreateVersion_andOccursRepositoryException() throws RepositoryException {
        when(versionedNode.getSession()).thenThrow(new RepositoryException(REPOSITORY_EXCEPTION_ERROR_MESSAGE));

        Exception exception = assertThrows(JcrVersionServiceException.class, () ->
                testInstance.createVersion(versionedNode, VERSION_NAME));

        assertNotNull(exception);
        assertEquals(EXPECTED_REPOSITORY_EXCEPTION_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCreateVersion_andVersionWithPassedNameAlreadyExists() throws RepositoryException {
        when(configuration.rootPath()).thenReturn(ROOT_PATH);
        testInstance.activate(configuration);
        when(versionedNode.getSession()).thenReturn(session);
        when(session.nodeExists(ROOT_PATH)).thenReturn(true);
        when(session.getNode(ROOT_PATH)).thenReturn(versionRootNode);
        prepareVersionHistoryNode();
        when(versionHistoryNode.hasNode(VERSION_NAME)).thenReturn(true);

        Exception exception = assertThrows(JcrVersionServiceException.class, () ->
                testInstance.createVersion(versionedNode, VERSION_NAME));

        assertNotNull(exception);
        assertEquals(VERSION_ALREADY_EXISTS_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldNotRemoveVersionHistoryProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareOriginalPropertiesAndMakeEmptyVersionProperties();
        when(property.getName()).thenReturn(VERSION_HISTORY_PROPERTY);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(property, never()).remove();
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotRemoveCurrentVersionProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareOriginalPropertiesAndMakeEmptyVersionProperties();
        when(property.getName()).thenReturn(CURRENT_VERSION_PROPERTY);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(property, never()).remove();
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotRemovePrimaryTypeProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareOriginalPropertiesAndMakeEmptyVersionProperties();
        prepareProtectedProperty();
        when(property.getName()).thenReturn(JcrConstants.JCR_PRIMARYTYPE);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(property, never()).remove();
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotRemoveProtectedProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareOriginalPropertiesAndMakeEmptyVersionProperties();
        prepareProtectedProperty();
        when(property.getName()).thenReturn(JcrConstants.JCR_CREATED);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(property, never()).remove();
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotRemoveMixinTypesPropertyInGeneral_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareOriginalPropertiesAndMakeEmptyVersionProperties();
        prepareProtectedProperty();
        when(property.getName()).thenReturn(JcrConstants.JCR_MIXINTYPES);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(property, never()).remove();
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldRemoveMixinTypesProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        when(originalProperties.hasNext()).thenReturn(false);
        when(versionedNode.getMixinNodeTypes()).thenReturn(mixinTypes);
        when(liveRelationshipMixinType.getName()).thenReturn(LIVE_RELATIONSHIP_MIXIN_TYPE);
        when(liveSyncMixinType.getName()).thenReturn(LIVE_SYNC_MIXIN_TYPE);
        when(versionProperties.hasNext()).thenReturn(false);
        when(versionNode.getMixinNodeTypes()).thenReturn(emptyMixinTypes);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode).removeMixin(LIVE_RELATIONSHIP_MIXIN_TYPE);
        verify(versionedNode).removeMixin(LIVE_SYNC_MIXIN_TYPE);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldRemoveProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareOriginalPropertiesAndMakeEmptyVersionProperties();
        prepareProperty();
        when(property.getName()).thenReturn(JCR_TITLE_PROPERTY);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(property).remove();
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotCopyPrimaryTypeProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareVersionPropertiesAndMakeEmptyOriginalProperties();
        prepareProtectedProperty();
        when(property.getName()).thenReturn(JcrConstants.JCR_PRIMARYTYPE);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode, never()).setProperty(eq(JcrConstants.JCR_PRIMARYTYPE), Mockito.any(Value.class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotCopyProtectedProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareVersionPropertiesAndMakeEmptyOriginalProperties();
        prepareProtectedProperty();
        when(property.getName()).thenReturn(JcrConstants.JCR_CREATED);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode, never()).setProperty(eq(JcrConstants.JCR_CREATED), Mockito.any(Value.class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotCopyProtectedMultipleProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareVersionPropertiesAndMakeEmptyOriginalProperties();
        prepareProtectedProperty();
        when(property.getName()).thenReturn(JcrConstants.JCR_MERGEFAILED);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode, never()).setProperty(eq(JcrConstants.JCR_MERGEFAILED), Mockito.any(Value[].class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotCopyMixinTypesPropertyInGeneral_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareVersionPropertiesAndMakeEmptyOriginalProperties();
        prepareProtectedProperty();
        when(property.getName()).thenReturn(JcrConstants.JCR_MIXINTYPES);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode, never()).setProperty(eq(JcrConstants.JCR_MIXINTYPES), Mockito.any(Value[].class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotCopyVersionedProtectedProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareVersionPropertiesAndMakeEmptyOriginalProperties();
        prepareProperty();
        when(property.getName()).thenReturn(EXPECTED_CREATED_PROPERTY_NAME);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode, never()).setProperty(eq(EXPECTED_CREATED_PROPERTY_NAME), Mockito.any(Value.class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldNotCopyVersionedProtectedMultipleProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareVersionPropertiesAndMakeEmptyOriginalProperties();
        prepareProperty();
        when(property.getName()).thenReturn(EXPECTED_MERGE_FAILED_PROPERTY_NAME);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode, never()).setProperty(eq(EXPECTED_MERGE_FAILED_PROPERTY_NAME), Mockito.any(Value[].class));
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopyProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareVersionPropertiesAndMakeEmptyOriginalProperties();
        preparePropertyWithValue();
        when(property.getName()).thenReturn(JCR_TITLE_PROPERTY);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode).setProperty(JCR_TITLE_PROPERTY, propertyValue);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopyMultipleProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        prepareVersionPropertiesAndMakeEmptyOriginalProperties();
        prepareMultiplePropertyWithValue();
        when(property.getName()).thenReturn(PAGES_PROPERTY);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode).setProperty(PAGES_PROPERTY, propertyValues);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldCopyMixinTypesProperty_whenRestoreVersion() throws RepositoryException {
        prepareHappyPathForRestoreVersion();
        when(originalProperties.hasNext()).thenReturn(false);
        when(versionedNode.getMixinNodeTypes()).thenReturn(emptyMixinTypes);
        when(versionProperties.hasNext()).thenReturn(false);
        when(versionNode.getMixinNodeTypes()).thenReturn(mixinTypes);
        when(liveRelationshipMixinType.getName()).thenReturn(LIVE_RELATIONSHIP_MIXIN_TYPE);
        when(liveSyncMixinType.getName()).thenReturn(LIVE_SYNC_MIXIN_TYPE);

        assertDoesNotThrow(() -> testInstance.restoreVersion(versionedNode, VERSION_NAME));

        verify(versionedNode).addMixin(LIVE_RELATIONSHIP_MIXIN_TYPE);
        verify(versionedNode).addMixin(LIVE_SYNC_MIXIN_TYPE);
        verify(versionedNode).setProperty(CURRENT_VERSION_PROPERTY, VERSION_NAME);
        verify(session).save();
    }

    @Test
    public void shouldThrowException_restoreVersion_andNodeIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.restoreVersion(null, VERSION_NAME));

        assertNotNull(exception);
        assertEquals(NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_restoreVersion_andVersionNameIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.restoreVersion(versionedNode, null));

        assertNotNull(exception);
        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_restoreVersion_andVersionNameIsEmpty() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.restoreVersion(versionedNode, StringUtils.EMPTY));

        assertNotNull(exception);
        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_restoreVersion_andVersionNameIsBlank() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.restoreVersion(versionedNode, StringUtils.SPACE));

        assertNotNull(exception);
        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenRestoreVersion_andOccursRepositoryException() throws RepositoryException {
        when(versionedNode.getSession()).thenThrow(new RepositoryException(REPOSITORY_EXCEPTION_ERROR_MESSAGE));

        Exception exception = assertThrows(JcrVersionServiceException.class, () ->
                testInstance.restoreVersion(versionedNode, VERSION_NAME));

        assertNotNull(exception);
        assertEquals(EXPECTED_REPOSITORY_EXCEPTION_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenRestoreVersion_andVersionHistoryPropertyDoesNotExist() throws RepositoryException {
        when(versionedNode.getPath()).thenReturn(VERSIONED_NODE_PATH);
        when(versionedNode.hasProperty(VERSION_HISTORY_PROPERTY)).thenReturn(false);

        Exception exception = assertThrows(JcrVersionServiceException.class, () ->
                testInstance.restoreVersion(versionedNode, VERSION_NAME));

        assertNotNull(exception);
        assertEquals(VERSION_HISTORY_DOES_NOT_EXIST_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenRestoreVersion_andVersionDoesNotExist() throws RepositoryException {
        when(versionedNode.getSession()).thenReturn(session);
        prepareVersionHistoryNode();
        when(versionHistoryNode.hasNode(VERSION_NAME)).thenReturn(false);

        Exception exception = assertThrows(JcrVersionServiceException.class, () ->
                testInstance.restoreVersion(versionedNode, VERSION_NAME));

        assertNotNull(exception);
        assertEquals(VERSION_DOES_NOT_EXIST_ERROR_MESSAGE, exception.getMessage());
    }

    private void prepareHappyPathForCreatingVersion() throws RepositoryException {
        when(configuration.rootPath()).thenReturn(ROOT_PATH);
        testInstance.activate(configuration);
        when(versionedNode.getSession()).thenReturn(session);
        when(session.nodeExists(ROOT_PATH)).thenReturn(true);
        when(session.getNode(ROOT_PATH)).thenReturn(versionRootNode);
        prepareVersionHistoryNode();
        when(versionHistoryNode.addNode(VERSION_NAME, JcrConstants.NT_UNSTRUCTURED)).thenReturn(versionNode);
        when(versionedNode.getProperties()).thenReturn(originalProperties);
        when(originalProperties.hasNext()).thenReturn(true).thenReturn(false);
        when(originalProperties.nextProperty()).thenReturn(property);
        when(versionedNode.getMixinNodeTypes()).thenReturn(emptyMixinTypes);
    }

    private void prepareHappyPathForRestoreVersion() throws RepositoryException {
        when(versionedNode.getSession()).thenReturn(session);
        prepareVersionHistoryNode();
        when(versionHistoryNode.hasNode(VERSION_NAME)).thenReturn(true);
        when(versionedNode.getProperties()).thenReturn(originalProperties);
        when(versionHistoryNode.getNode(VERSION_NAME)).thenReturn(versionNode);
        when(versionNode.getProperties()).thenReturn(versionProperties);
    }

    private void prepareOriginalPropertiesAndMakeEmptyVersionProperties() throws RepositoryException {
        when(originalProperties.hasNext()).thenReturn(true).thenReturn(false);
        when(originalProperties.nextProperty()).thenReturn(property);
        when(versionedNode.getMixinNodeTypes()).thenReturn(emptyMixinTypes);
        when(versionProperties.hasNext()).thenReturn(false);
        when(versionNode.getMixinNodeTypes()).thenReturn(emptyMixinTypes);
    }

    private void prepareVersionPropertiesAndMakeEmptyOriginalProperties() throws RepositoryException {
        when(versionProperties.hasNext()).thenReturn(true).thenReturn(false);
        when(versionProperties.nextProperty()).thenReturn(property);
        when(versionNode.getMixinNodeTypes()).thenReturn(emptyMixinTypes);
        when(originalProperties.hasNext()).thenReturn(false);
        when(versionedNode.getMixinNodeTypes()).thenReturn(emptyMixinTypes);
    }

    private void prepareVersionHistoryNode() throws RepositoryException {
        when(versionedNode.hasProperty(VERSION_HISTORY_PROPERTY)).thenReturn(true);
        when(versionedNode.getProperty(VERSION_HISTORY_PROPERTY)).thenReturn(versionHistoryProperty);
        when(versionHistoryProperty.getString()).thenReturn(VERSION_HISTORY_UUID);
        when(session.getNodeByIdentifier(VERSION_HISTORY_UUID)).thenReturn(versionHistoryNode);
    }

    private void prepareProtectedProperty() throws RepositoryException {
        when(property.getDefinition()).thenReturn(propertyDefinition);
        when(propertyDefinition.isProtected()).thenReturn(true);
    }

    private void prepareProtectedPropertyWithValue() throws RepositoryException {
        prepareProtectedProperty();
        when(property.isMultiple()).thenReturn(false);
        when(property.getValue()).thenReturn(propertyValue);
    }

    private void prepareProtectedMultipleProperty() throws RepositoryException {
        when(property.getDefinition()).thenReturn(propertyDefinition);
        when(propertyDefinition.isProtected()).thenReturn(true);
    }

    private void prepareProtectedMultiplePropertyWithValue() throws RepositoryException {
        prepareProtectedMultipleProperty();
        when(property.isMultiple()).thenReturn(true);
        when(property.getValues()).thenReturn(propertyValues);
    }

    private void prepareProperty() throws RepositoryException {
        when(property.getDefinition()).thenReturn(propertyDefinition);
        when(propertyDefinition.isProtected()).thenReturn(false);
    }

    private void preparePropertyWithValue() throws RepositoryException {
        prepareProperty();
        when(property.isMultiple()).thenReturn(false);
        when(property.getValue()).thenReturn(propertyValue);
    }

    private void prepareMultipleProperty() throws RepositoryException {
        when(property.getDefinition()).thenReturn(propertyDefinition);
        when(propertyDefinition.isProtected()).thenReturn(false);
    }

    private void prepareMultiplePropertyWithValue() throws RepositoryException {
        prepareMultipleProperty();
        when(property.isMultiple()).thenReturn(true);
        when(property.getValues()).thenReturn(propertyValues);
    }
}