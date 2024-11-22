package com.my.core.impl.utils;

import com.my.core.impl.constants.GeneralConstants;
import org.apache.commons.lang3.StringUtils;
import org.apache.jackrabbit.JcrConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.jcr.NamespaceRegistry;
import javax.jcr.Node;
import javax.jcr.Property;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.Value;
import javax.jcr.nodetype.NodeType;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class JcrUtilsTest {

    private static final String SESSION_IS_NULL_ERROR_MESSAGE = "Session cannot be null.";
    private static final String PATH_IS_EMPTY_ERROR_MESSAGE = "Path cannot be empty.";
    private static final String NODE_IS_NULL_ERROR_MESSAGE = "Node cannot be null.";
    private static final String NAME_IS_EMPTY_ERROR_MESSAGE = "Name cannot be empty.";
    private static final String PROPERTY_IS_NULL_ERROR_MESSAGE = "Property cannot be null.";
    private static final String PROPERTY_NAME_IS_EMPTY_ERROR_MESSAGE = "Property name cannot be empty.";
    private static final String SOURCE_NODE_IS_NULL_ERROR_MESSAGE = "Source node cannot be null.";
    private static final String TARGET_NODE_IS_NULL_ERROR_MESSAGE = "Target node cannot be null.";

    private static final String VALID_PATH = "/var/my";
    private static final String PATH_SEGMENT_1 = "var";
    private static final String PATH_SEGMENT_2 = "my";
    private static final String OLD_NAME = "old-name";
    private static final String NEW_NAME = "new-name";
    private static final String OLD_PATH = VALID_PATH + GeneralConstants.SLASH + OLD_NAME;
    private static final String NEW_PATH = VALID_PATH + GeneralConstants.SLASH + NEW_NAME;
    private static final String PROPERTY_WITHOUT_NAMESPACE = "pages";
    private static final String JCR_TITLE_PROPERTY = "jcr:title";
    private static final String LIVE_RELATIONSHIP_MIXIN_TYPE = "cq:LiveRelationship";
    private static final String LIVE_SYNC_MIXIN_TYPE = "cq:LiveSync";

    @Mock
    private Session session;
    @Mock
    private Node node;
    @Mock
    private Node rootNode;
    @Mock
    private Node firstSegmentNode;
    @Mock
    private Node newNode;
    @Mock
    private Node targetNode;
    @Mock
    private Property property;
    @Mock
    private Property multipleProperty;
    @Mock
    private Value value;
    @Mock
    private NodeType liveRelationshipMixinType;
    @Mock
    private NodeType liveSyncMixinType;

    private Value[] values;
    private NodeType[] mixinTypes;
    private NodeType[] emptyMixinTypes;

    @BeforeEach
    public void setUp() {
        values = new Value[] { value };
        mixinTypes = new NodeType[] { liveRelationshipMixinType, liveSyncMixinType };
        emptyMixinTypes = new NodeType[] {};
    }

    @Test
    public void shouldGetOrCreateNode_whenNodeExists() throws RepositoryException {
        when(session.nodeExists(VALID_PATH)).thenReturn(true);
        when(session.getNode(VALID_PATH)).thenReturn(node);

        Node actualResult = JcrUtils.getOrCreateNode(session, VALID_PATH);

        assertEquals(node, actualResult);
    }

    @Test
    public void shouldGetOrCreateNode_whenNodeDoesNotExist() throws RepositoryException {
        when(session.nodeExists(VALID_PATH)).thenReturn(false);
        when(session.getRootNode()).thenReturn(rootNode);
        when(rootNode.hasNode(PATH_SEGMENT_1)).thenReturn(false);
        when(rootNode.addNode(PATH_SEGMENT_1)).thenReturn(firstSegmentNode);
        when(firstSegmentNode.hasNode(PATH_SEGMENT_2)).thenReturn(true);
        when(firstSegmentNode.getNode(PATH_SEGMENT_2)).thenReturn(node);

        Node actualResult = JcrUtils.getOrCreateNode(session, VALID_PATH);

        assertEquals(node, actualResult);
    }

    @Test
    public void shouldThrowException_whenGetOrCreateNode_andSessionIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.getOrCreateNode(null, VALID_PATH));

        assertNotNull(exception);
        assertEquals(SESSION_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenGetOrCreateNode_andPathIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.getOrCreateNode(session, null));

        assertNotNull(exception);
        assertEquals(PATH_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenGetOrCreateNode_andPathIsEmpty() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.getOrCreateNode(session, StringUtils.EMPTY));

        assertNotNull(exception);
        assertEquals(PATH_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenGetOrCreateNode_andPathIsBlank() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.getOrCreateNode(session, StringUtils.SPACE));

        assertNotNull(exception);
        assertEquals(PATH_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldRenameNode() throws RepositoryException {
        when(node.getPath()).thenReturn(OLD_PATH);
        when(session.getNode(NEW_PATH)).thenReturn(newNode);

        Node actualResult = JcrUtils.renameNode(session, node, NEW_NAME);

        assertEquals(newNode, actualResult);
        verify(session).move(OLD_PATH, NEW_PATH);
    }

    @Test
    public void shouldThrowException_whenRenameNode_andSessionIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.renameNode(null, node, NEW_NAME));

        assertNotNull(exception);
        assertEquals(SESSION_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenRenameNode_andNodeIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.renameNode(session, null, NEW_NAME));

        assertNotNull(exception);
        assertEquals(NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenRenameNode_andNameIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.renameNode(session, node, null));

        assertNotNull(exception);
        assertEquals(NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenRenameNode_andNameIsEmpty() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.renameNode(session, node, StringUtils.EMPTY));

        assertNotNull(exception);
        assertEquals(NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenRenameNode_andNameIsBlank() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.renameNode(session, node, StringUtils.SPACE));

        assertNotNull(exception);
        assertEquals(NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldReturnNamespace() throws RepositoryException {
        when(property.getName()).thenReturn(JcrConstants.JCR_PRIMARYTYPE);

        String actualResult = JcrUtils.getNamespace(property);

        assertEquals(NamespaceRegistry.PREFIX_JCR, actualResult);
    }

    @Test
    public void shouldReturnEmptyLine_whenPropertyWithoutNamespace() throws RepositoryException {
        when(property.getName()).thenReturn(PROPERTY_WITHOUT_NAMESPACE);

        String actualResult = JcrUtils.getNamespace(property);

        assertEquals(NamespaceRegistry.NAMESPACE_EMPTY, actualResult);
    }

    @Test
    public void shouldThrowException_whenGetNamespace_andPropertyIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.getNamespace(null));

        assertNotNull(exception);
        assertEquals(PROPERTY_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldCopyProperty_whenSingleValue() throws RepositoryException {
        when(property.isMultiple()).thenReturn(false);
        when(property.getValue()).thenReturn(value);

        assertDoesNotThrow(() -> JcrUtils.copyProperty(property, JCR_TITLE_PROPERTY, node));

        verify(node).setProperty(JCR_TITLE_PROPERTY, value);
    }

    @Test
    public void shouldCopyMultipleValuesProperty_whenMultipleValue() throws RepositoryException {
        when(multipleProperty.isMultiple()).thenReturn(true);
        when(multipleProperty.getValues()).thenReturn(values);

        assertDoesNotThrow(() -> JcrUtils.copyProperty(multipleProperty, PROPERTY_WITHOUT_NAMESPACE, node));

        verify(node).setProperty(PROPERTY_WITHOUT_NAMESPACE, values);
    }

    @Test
    public void shouldThrowException_whenCopyProperty_andPropertyIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.copyProperty(null, JCR_TITLE_PROPERTY, node));

        assertNotNull(exception);
        assertEquals(PROPERTY_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCopyProperty_andPropertyNameIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.copyProperty(property, null, node));

        assertNotNull(exception);
        assertEquals(PROPERTY_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCopyProperty_andPropertyNameIsEmpty() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.copyProperty(property, StringUtils.EMPTY, node));

        assertNotNull(exception);
        assertEquals(PROPERTY_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCopyProperty_andPropertyNameIsBlank() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.copyProperty(property, StringUtils.SPACE, node));

        assertNotNull(exception);
        assertEquals(PROPERTY_NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCopyProperty_andTargetNodeIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.copyProperty(property, JCR_TITLE_PROPERTY, null));

        assertNotNull(exception);
        assertEquals(TARGET_NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldCopyMixinTypes() throws RepositoryException {
        when(liveRelationshipMixinType.getName()).thenReturn(LIVE_RELATIONSHIP_MIXIN_TYPE);
        when(liveSyncMixinType.getName()).thenReturn(LIVE_SYNC_MIXIN_TYPE);
        when(node.getMixinNodeTypes()).thenReturn(mixinTypes);

        assertDoesNotThrow(() -> JcrUtils.copyMixinTypes(node, targetNode));

        verify(targetNode).addMixin(LIVE_RELATIONSHIP_MIXIN_TYPE);
        verify(targetNode).addMixin(LIVE_SYNC_MIXIN_TYPE);
    }

    @Test
    public void shouldDoNothing_whenCopyMixinTypes_andItsEmpty() throws RepositoryException {
        when(node.getMixinNodeTypes()).thenReturn(emptyMixinTypes);

        assertDoesNotThrow(() -> JcrUtils.copyMixinTypes(node, targetNode));

        verify(targetNode, never()).addMixin(anyString());
    }

    @Test
    public void shouldThrowException_whenCopyMixinTypes_andSourceNodeIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.copyMixinTypes(null, targetNode));

        assertNotNull(exception);
        assertEquals(SOURCE_NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowException_whenCopyMixinTypes_andTargetNodeIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.copyMixinTypes(node, null));

        assertNotNull(exception);
        assertEquals(TARGET_NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldRemoveMixinTypes() throws RepositoryException {
        when(liveRelationshipMixinType.getName()).thenReturn(LIVE_RELATIONSHIP_MIXIN_TYPE);
        when(liveSyncMixinType.getName()).thenReturn(LIVE_SYNC_MIXIN_TYPE);
        when(node.getMixinNodeTypes()).thenReturn(mixinTypes);

        assertDoesNotThrow(() -> JcrUtils.removeMixinTypes(node));

        verify(node).removeMixin(LIVE_RELATIONSHIP_MIXIN_TYPE);
        verify(node).removeMixin(LIVE_SYNC_MIXIN_TYPE);
    }

    @Test
    public void shouldDoNothing_whenRemoveMixinTypes_andItsEmpty() throws RepositoryException {
        when(node.getMixinNodeTypes()).thenReturn(emptyMixinTypes);

        assertDoesNotThrow(() -> JcrUtils.removeMixinTypes(node));

        verify(node, never()).removeMixin(anyString());
    }

    @Test
    public void shouldThrowException_whenRemoveMixinTypes_andNodeIsNull() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.removeMixinTypes(null));

        assertNotNull(exception);
        assertEquals(NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }
}