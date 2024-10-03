package com.my.core.impl.utils;

import com.my.core.impl.constants.Constants;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.jcr.Node;
import javax.jcr.Property;
import javax.jcr.RepositoryException;
import javax.jcr.Session;
import javax.jcr.Value;
import javax.jcr.nodetype.NodeType;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith (MockitoExtension.class)
class JcrUtilsTest {

    private static final String SESSION_IS_NULL_ERROR_MESSAGE = "Session cannot be null.";
    private static final String PATH_IS_EMPTY_ERROR_MESSAGE = "Path cannot be empty.";
    private static final String NODE_IS_NULL_ERROR_MESSAGE = "Node cannot be null.";
    private static final String NAME_IS_EMPTY_ERROR_MESSAGE = "Name cannot be empty.";
    private static final String PROPERTY_IS_NULL_ERROR_MESSAGE = "Property cannot be null.";

    private static final String VALID_PATH = "/var/my";
    private static final String OLD_NAME = "old-name";
    private static final String VALID_NAME = "valid-name";
    private static final String VALID_PROPERTY_NAME = "namespace:propertyName";
    private static final String DEFAULT_NAMESPACE = "namespace";
    private static final String PATH_SEGMENT_1 = "var";
    private static final String PATH_SEGMENT_2 = "my";
    private static final String MIXIN_TYPE = "mixinType";

    @Mock
    private Session session;
    @Mock
    private Node node;
    @Mock
    private Node newNode;
    @Mock
    private Property property;
    @Mock
    private Property multipleProperty;
    @Mock
    private Value value;
    @Mock
    private Value anotherValue;
    @Mock
    private NodeType mixinType;

    private Value[] values;
    private NodeType[] mixinTypes;

    @BeforeEach
    public void setUp() {
        values = new Value[] { value, anotherValue };
        mixinTypes = new NodeType[] { mixinType };
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenSessionIsNull_forGetOrCreateNode() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.getOrCreateNode(null, VALID_PATH));

        assertEquals(SESSION_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenPathIsEmpty_forGetOrCreateNode() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.getOrCreateNode(session, StringUtils.EMPTY));

        assertEquals(PATH_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldNotThrowAnyException_whenValidArgumentsProvided_forGetOrCreateNode() throws RepositoryException {
        when(session.nodeExists(VALID_PATH)).thenReturn(true);
        when(session.getNode(VALID_PATH)).thenReturn(node);

        assertDoesNotThrow(() -> JcrUtils.getOrCreateNode(session, VALID_PATH));
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenSessionIsNull_forRenameNode() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.renameNode(null, node, VALID_NAME));

        assertEquals(SESSION_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenNodeIsNull_forRenameNode() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.renameNode(session, null, VALID_NAME));

        assertEquals(NODE_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenNameIsEmpty_forRenameNode() {
        Exception exception = assertThrows(IllegalArgumentException.class, () ->
                JcrUtils.renameNode(session, node, StringUtils.EMPTY));

        assertEquals(NAME_IS_EMPTY_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldNotThrowAnyException_whenValidArgumentsProvided_forRenameNode() throws RepositoryException {
        when(node.getPath()).thenReturn(VALID_PATH + Constants.SLASH + OLD_NAME);
        when(session.getNode(VALID_PATH + Constants.SLASH + VALID_NAME)).thenReturn(newNode);

        assertDoesNotThrow(() -> JcrUtils.renameNode(session, node, VALID_NAME));
    }

    @Test
    public void shouldSuccessfullyCreateNodeByPath() throws RepositoryException {
        when(session.getRootNode()).thenReturn(node);
        when(node.hasNode(PATH_SEGMENT_1)).thenReturn(false);
        when(node.addNode(PATH_SEGMENT_1)).thenReturn(node);
        when(node.hasNode(PATH_SEGMENT_2)).thenReturn(true);
        when(node.getNode(PATH_SEGMENT_2)).thenReturn(node);

        Node resultNode = JcrUtils.createNodeByPath(session, VALID_PATH);
        assertNotNull(resultNode);
    }

    @Test
    public void shouldThrowIllegalArgumentException_whenPropertyIsNull_forGetNamespace() {
        Exception exception = assertThrows(IllegalArgumentException.class,
                                           () -> JcrUtils.getNamespace(null));

        assertEquals(PROPERTY_IS_NULL_ERROR_MESSAGE, exception.getMessage());
    }

    @Test
    public void shouldReturnDefaultNamespace_whenValidProperty_forGetNamespace() throws RepositoryException {
        when(property.getName()).thenReturn(VALID_PROPERTY_NAME);

        String namespace = JcrUtils.getNamespace(property);

        assertEquals(DEFAULT_NAMESPACE, namespace);
    }

    @Test
    public void shouldCopyProperty_whenSingleValue() throws RepositoryException {
        when(property.isMultiple()).thenReturn(false);
        when(property.getValue()).thenReturn(value);

        assertDoesNotThrow(() -> JcrUtils.copyProperty(property, VALID_PROPERTY_NAME, node));
        verify(node).setProperty(VALID_PROPERTY_NAME, value);
    }

    @Test
    public void shouldCopyMultipleValuesProperty_whenMultipleValue() throws RepositoryException {
        when(multipleProperty.isMultiple()).thenReturn(true);
        when(multipleProperty.getValues()).thenReturn(values);

        assertDoesNotThrow(() -> JcrUtils.copyProperty(multipleProperty, VALID_PROPERTY_NAME, node));
        verify(node).setProperty(VALID_PROPERTY_NAME, values);
    }

    @Test
    public void shouldAddMixinTypes_toNode() throws RepositoryException {
        when(mixinType.getName()).thenReturn(MIXIN_TYPE);
        NodeType[] mixinTypes = {mixinType};
        when(node.getMixinNodeTypes()).thenReturn(mixinTypes);

        assertDoesNotThrow(() -> JcrUtils.copyMixinTypes(node, newNode));

        verify(newNode).addMixin(MIXIN_TYPE);
    }

    @Test
    public void shouldRemoveMixinTypes_fromNode() throws RepositoryException {
        when(mixinType.getName()).thenReturn(MIXIN_TYPE);
        when(node.getMixinNodeTypes()).thenReturn(mixinTypes);

        assertDoesNotThrow(() -> JcrUtils.removeMixinTypes(node));

        verify(node).removeMixin(MIXIN_TYPE);
    }
}