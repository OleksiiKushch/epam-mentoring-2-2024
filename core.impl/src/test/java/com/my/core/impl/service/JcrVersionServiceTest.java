package com.my.core.impl.service;

import org.apache.commons.lang.StringUtils;
import org.apache.jackrabbit.JcrConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.jcr.Node;
import javax.jcr.Property;
import javax.jcr.PropertyIterator;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.Value;
import javax.jcr.nodetype.NodeType;
import javax.jcr.nodetype.PropertyDefinition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class JcrVersionServiceTest {

    private static final String NODE_IS_NULL_ERROR_MESSAGE = "Node cannot be null.";
    private static final String VERSION_NAME_IS_EMPTY_ERROR_MESSAGE = "Version name cannot be empty.";

    private static final String VERSION_HISTORY_PROPERTY = "versionHistory";
    private static final String CURRENT_VERSION_PROPERTY = "currentVersion";
    private static final String JCR_TITLE_PROPERTY = "jcr:title";
    private static final String PAGES_PROPERTY = "pages";
    private static final String LIVE_RELATIONSHIP_MIXIN_TYPE = "cq:LiveRelationship";
    private static final String LIVE_SYNC_MIXIN_TYPE = "cq:LiveSync";

    private static final String BLANK_STRING = "   ";
    private static final String VERSION_NAME = "a1";
    private static final String ROOT_PATH = "/var/versions";
    private static final String VERSION_HISTORY_UUID = "fff08639-8204-478a-a2fd-2e2acc912d81";

    private static final String EXPECTED_PRIMARY_TYPE_PROPERTY_NAME = "vpp:jcr_primaryType";
    private static final String EXPECTED_CREATED_PROPERTY_NAME = "vpp:jcr_created";
    private static final String EXPECTED_MERGE_FAILED_PROPERTY_NAME = "vpp:jcr_mergeFailed";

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
    private PropertyIterator properties;
    @Mock
    private Property currentVersionProperty;
    @Mock
    private Property mixinTypesProperty;
    @Mock
    private Property primaryTypeProperty;
    @Mock
    private Property someSingleProtectedProperty;
    @Mock
    private Property someMultipleProtectedProperty;
    @Mock
    private Property singleProperty;
    @Mock
    private Property multipleProperty;
    @Mock
    private PropertyDefinition versionHistoryPropertyDefinition;
    @Mock
    private PropertyDefinition currentVersionPropertyDefinition;
    @Mock
    private PropertyDefinition mixinTypesPropertyDefinition;
    @Mock
    private PropertyDefinition primaryTypePropertyDefinition;
    @Mock
    private PropertyDefinition someSingleProtectedPropertyDefinition;
    @Mock
    private PropertyDefinition someMultipleProtectedPropertyDefinition;
    @Mock
    private PropertyDefinition singlePropertyDefinition;
    @Mock
    private PropertyDefinition multiplePropertyDefinition;
    @Mock
    private Value versionHistoryPropertyValue;
    @Mock
    private Value currentVersionPropertyValue;
    @Mock
    private Value primaryTypePropertyValue;
    @Mock
    private Value someSingleProtectedPropertyValue;
    @Mock
    private Value singlePropertyValue;
    @Mock
    private NodeType liveRelationshipMixinType;
    @Mock
    private NodeType liveSyncMixinType;

    private Value[] mixinTypesPropertyValues;
    private Value[] someMultipleProtectedPropertyValues;
    private Value[] multiplePropertyValues;
    private NodeType[] mixinTypes;

    @BeforeEach
    public void setUp() {
        mixinTypesPropertyValues = new Value[] {};
        someMultipleProtectedPropertyValues = new Value[] {};
        multiplePropertyValues = new Value[] {};
        mixinTypes = new NodeType[] { liveRelationshipMixinType, liveSyncMixinType };
    }

    @Test
    public void shouldCreateVersion() throws RepositoryException {
        when(configuration.rootPath()).thenReturn(ROOT_PATH);
        testInstance.activate(configuration);
        when(versionedNode.getSession()).thenReturn(session);
        when(session.nodeExists(ROOT_PATH)).thenReturn(true);
        when(session.getNode(ROOT_PATH)).thenReturn(versionRootNode);
        when(versionedNode.hasProperty(VERSION_HISTORY_PROPERTY)).thenReturn(true);
        when(versionedNode.getProperty(VERSION_HISTORY_PROPERTY)).thenReturn(versionHistoryProperty);
        when(versionHistoryProperty.getString()).thenReturn(VERSION_HISTORY_UUID);
        when(session.getNodeByIdentifier(VERSION_HISTORY_UUID)).thenReturn(versionHistoryNode);
        when(versionHistoryNode.addNode(VERSION_NAME, JcrConstants.NT_UNSTRUCTURED)).thenReturn(versionNode);
        when(versionedNode.getProperties()).thenReturn(properties);
        when(properties.hasNext()).thenReturn(true, true, true, true, true, true, true).thenReturn(false);
        when(properties.nextProperty())
                .thenReturn(versionHistoryProperty)
                .thenReturn(currentVersionProperty)
                .thenReturn(mixinTypesProperty)
                .thenReturn(primaryTypeProperty)
                .thenReturn(someSingleProtectedProperty)
                .thenReturn(someMultipleProtectedProperty)
                .thenReturn(singleProperty)
                .thenReturn(multipleProperty);
        when(versionHistoryProperty.getDefinition()).thenReturn(versionHistoryPropertyDefinition);
        when(versionHistoryPropertyDefinition.isProtected()).thenReturn(false);
        when(versionHistoryProperty.isMultiple()).thenReturn(false);
        when(versionHistoryProperty.getName()).thenReturn(VERSION_HISTORY_PROPERTY);
        when(versionHistoryProperty.getValue()).thenReturn(versionHistoryPropertyValue);
        when(currentVersionProperty.getDefinition()).thenReturn(currentVersionPropertyDefinition);
        when(currentVersionPropertyDefinition.isProtected()).thenReturn(false);
        when(versionHistoryProperty.isMultiple()).thenReturn(false);
        when(currentVersionProperty.getName()).thenReturn(CURRENT_VERSION_PROPERTY);
        when(currentVersionProperty.getValue()).thenReturn(currentVersionPropertyValue);
        when(mixinTypesProperty.getDefinition()).thenReturn(mixinTypesPropertyDefinition);
        when(mixinTypesPropertyDefinition.isProtected()).thenReturn(true);
        when(versionHistoryProperty.isMultiple()).thenReturn(true);
        when(mixinTypesProperty.getName()).thenReturn(JcrConstants.JCR_MIXINTYPES);
        when(mixinTypesProperty.getValues()).thenReturn(mixinTypesPropertyValues);
        when(primaryTypeProperty.getDefinition()).thenReturn(primaryTypePropertyDefinition);
        when(primaryTypePropertyDefinition.isProtected()).thenReturn(true);
        when(versionHistoryProperty.isMultiple()).thenReturn(false);
        when(primaryTypeProperty.getName()).thenReturn(JcrConstants.JCR_PRIMARYTYPE);
        when(primaryTypeProperty.getValue()).thenReturn(primaryTypePropertyValue);
        when(someSingleProtectedProperty.getDefinition()).thenReturn(someSingleProtectedPropertyDefinition);
        when(someSingleProtectedPropertyDefinition.isProtected()).thenReturn(true);
        when(versionHistoryProperty.isMultiple()).thenReturn(false);
        when(someSingleProtectedProperty.getName()).thenReturn(JcrConstants.JCR_CREATED);
        when(someSingleProtectedProperty.getValue()).thenReturn(someSingleProtectedPropertyValue);
        when(someMultipleProtectedProperty.getDefinition()).thenReturn(someMultipleProtectedPropertyDefinition);
        when(someMultipleProtectedPropertyDefinition.isProtected()).thenReturn(true);
        when(versionHistoryProperty.isMultiple()).thenReturn(true);
        when(someMultipleProtectedProperty.getName()).thenReturn(JcrConstants.JCR_MERGEFAILED);
        when(someMultipleProtectedProperty.getValues()).thenReturn(someMultipleProtectedPropertyValues);
        when(singleProperty.getDefinition()).thenReturn(singlePropertyDefinition);
        when(singlePropertyDefinition.isProtected()).thenReturn(false);
        when(versionHistoryProperty.isMultiple()).thenReturn(false);
        when(singleProperty.getName()).thenReturn(JCR_TITLE_PROPERTY);
        when(singleProperty.getValue()).thenReturn(singlePropertyValue);
        when(multipleProperty.getDefinition()).thenReturn(multiplePropertyDefinition);
        when(multiplePropertyDefinition.isProtected()).thenReturn(false);
        when(versionHistoryProperty.isMultiple()).thenReturn(true);
        when(multipleProperty.getName()).thenReturn(PAGES_PROPERTY);
        when(multipleProperty.getValues()).thenReturn(multiplePropertyValues);
        when(versionedNode.getMixinNodeTypes()).thenReturn(mixinTypes);
        when(liveRelationshipMixinType.getName()).thenReturn(LIVE_RELATIONSHIP_MIXIN_TYPE);
        when(liveSyncMixinType.getName()).thenReturn(LIVE_SYNC_MIXIN_TYPE);

        testInstance.createVersion(versionedNode, VERSION_NAME);

        verify(versionNode, never()).setProperty(VERSION_HISTORY_PROPERTY, versionHistoryPropertyValue);
        verify(versionNode, never()).setProperty(CURRENT_VERSION_PROPERTY, currentVersionPropertyValue);
        verify(versionNode, never()).setProperty(JcrConstants.JCR_MIXINTYPES, mixinTypesPropertyValues);
        verify(versionNode).setProperty(EXPECTED_PRIMARY_TYPE_PROPERTY_NAME, primaryTypePropertyValue);
        verify(versionNode).setProperty(EXPECTED_CREATED_PROPERTY_NAME, someSingleProtectedPropertyValue);
        verify(versionNode).setProperty(EXPECTED_MERGE_FAILED_PROPERTY_NAME, someMultipleProtectedPropertyValues);
        verify(versionNode).setProperty(JCR_TITLE_PROPERTY, singlePropertyValue);
        verify(versionNode).setProperty(PAGES_PROPERTY, multiplePropertyValues);
        verify(versionNode).addMixin(LIVE_RELATIONSHIP_MIXIN_TYPE);
        verify(versionNode).addMixin(LIVE_SYNC_MIXIN_TYPE);
        verify(session).save();
    }

    @Test
    public void shouldThrowException_whenNodeIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.createVersion(null, VERSION_NAME));

        assertEquals(NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenVersionNameIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.createVersion(versionedNode, null));

        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenVersionNameIsEmpty() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.createVersion(versionedNode, StringUtils.EMPTY));

        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenVersionNameIsBlank() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                testInstance.createVersion(versionedNode, BLANK_STRING));

        assertEquals(VERSION_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }


}