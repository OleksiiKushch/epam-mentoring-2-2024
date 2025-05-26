package com.my.core.impl.service;

import com.adobe.granite.jmx.annotation.AnnotatedStandardMBean;
import com.day.cq.commons.jcr.JcrConstants;
import com.day.cq.tagging.InvalidTagFormatException;
import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagException;
import com.day.cq.tagging.TagManager;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.JcrUtils;
import com.my.core.impl.utils.SecurityHelper;
import com.my.core.service.TagManagerMBean;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import javax.management.DynamicMBean;
import javax.management.NotCompliantMBeanException;
import java.util.Objects;

@Component (
        service = DynamicMBean.class,
        immediate = true,
        property = {
                // TODO: Do we need to set up the package for the interface or the implementation here?
                "jmx.objectname=com.my.core.service:type=Tag Manager"
        }
)
public class DefaultTabManagerMBean extends AnnotatedStandardMBean implements TagManagerMBean {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultTabManagerMBean.class);

    private static final String CANNOT_GET_TAG_MANAGER_MSG = "Unable to obtain TagManager instance.";
    private static final String CANNOT_ADAPT_TAG_TO_NODE_MSG = "Unable to adapt tag to node by path: '%s'";
    private static final String TAG_NOT_FOUND_MSG = "Tag not found at path: '%s'";
    private static final String REQIERED_FIELD_CANNOT_BE_BLANK_MSG = "Field '%s' is a required and cannot be blank.";
    private static final String SUCCESSFULLY_CREATED_TAG_MSG = "Successfully created tag by path: '%s' (%s)";
    private static final String FAILED_TO_CREATE_TAG_MSG = "Failed to create tag by path: '%s' (%s); Error message: %s";
    private static final String SUCCESSFULLY_DELETED_TAG_MSG = "Successfully deleted tag (and all sub-tags) by path: '%s'";
    private static final String SUCCESSFULLY_MERGED_TAGS_MSG = "Successfully merged tags by the following paths: '%s' and '%s'";
    private static final String FAILED_TO_MERGE_TAGS_MSG = "Failed to merge tags by the following paths: '%s' and '%s'; Error message: %s";
    private static final String SUCCESSFULLY_MOVED_TAG_MSG = "Successfully moved tag from '%s' to '%s'.";
    private static final String TARGET_AND_DESTINATION_MOVE_PATHES_ARE_MATCH_MSG = "The tag was not moved because the source (target) path and the destination path are the same.";
    private static final String FAILED_TO_MOVE_TAG_MSG = "Failed to move tag from '%s' to '%s'; Error message: %s";
    private static final String SUCCESSFULLY_EDITED_TAG_MSG = "Successfully edit tag by path: '%s'.";
    private static final String UPDATED_PROPERTIES_MSG = "Updated properties:";
    private static final String UPDATED_PROPERTY_MSG = "%s ('%s' -> '%s');";
    private static final String NOTHING_TO_UPDATE_MSG = "Nothing to update (edit) in the tag (path: '%s'); all properties already have the values you specified.";
    private static final String FAILED_TO_EDIT_TAG_MSG = "Failed to edit tag by path: '%s'; Error message: %s";
    private static final String PATH_FIELD_NAME = "path";
    private static final String PATH1_FIELD_NAME = "path1";
    private static final String PATH2_FIELD_NAME = "path2";
    private static final String TARGET_TAG_PATH_FIELD_NAME = "targetTagPath";
    private static final String DESTINATION_PATH_FIELD_NAME = "destinationPath";

    @Reference
    private ResourceResolverFactory resourceResolverFactory;

    public DefaultTabManagerMBean() throws NotCompliantMBeanException {
        super(TagManagerMBean.class);
    }

    @Override
    public String createTag(String path, String title, String description) {
        String result;

        if (StringUtils.isBlank(path)) {
            result = String.format(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, PATH_FIELD_NAME);
            LOGGER.warn(result);
            return result;
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                LOGGER.error(CANNOT_GET_TAG_MANAGER_MSG);
                return CANNOT_GET_TAG_MANAGER_MSG;
            }

            if (StringUtils.isEmpty(title)) {
                String[] segments = path.split(GeneralConstants.SLASH);
                title = segments[segments.length - 1];
            }

            try {
                tagManager.createTag(path, title, description);
                result = String.format(SUCCESSFULLY_CREATED_TAG_MSG, path, title);
                LOGGER.info(result);
            } catch (InvalidTagFormatException exception) {
                result = String.format(FAILED_TO_CREATE_TAG_MSG, path, title, exception.getMessage());
                LOGGER.error(result, exception);
            }

            return result;
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage(), exception);
            return exception.getMessage();
        }
    }

    @Override
    public String deleteTag(String path) {
        String result;

        if (StringUtils.isBlank(path)) {
            result = String.format(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, PATH_FIELD_NAME);
            LOGGER.warn(result);
            return result;
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                LOGGER.error(CANNOT_GET_TAG_MANAGER_MSG);
                return CANNOT_GET_TAG_MANAGER_MSG;
            }

            Tag tag = tagManager.resolve(path);
            if (Objects.nonNull(tag)) {
                tagManager.deleteTag(tag);
                result = String.format(SUCCESSFULLY_DELETED_TAG_MSG, path);
                LOGGER.info(result);
            } else {
                result = String.format(TAG_NOT_FOUND_MSG, path);
                LOGGER.warn(result);
            }

            return result;
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage(), exception);
            return exception.getMessage();
        }
    }

    @Override
    public String mergeTag(String path1, String path2) {
        String result;

        if (StringUtils.isBlank(path1)) {
            result = String.format(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, PATH1_FIELD_NAME);
            LOGGER.warn(result);
            return result;
        }

        if (StringUtils.isBlank(path2)) {
            result = String.format(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, PATH2_FIELD_NAME);
            LOGGER.warn(result);
            return result;
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                LOGGER.error(CANNOT_GET_TAG_MANAGER_MSG);
                return CANNOT_GET_TAG_MANAGER_MSG;
            }

            Tag tag1 = tagManager.resolve(path1);
            if (Objects.isNull(tag1)) {
                result = String.format(TAG_NOT_FOUND_MSG, path1);
                LOGGER.warn(result);
                return result;
            }

            Tag tag2 = tagManager.resolve(path2);
            if (Objects.isNull(tag2)) {
                result = String.format(TAG_NOT_FOUND_MSG, path2);
                LOGGER.warn(result);
                return result;
            }

            try {
                tagManager.mergeTag(tag1, tag2);
                result = String.format(SUCCESSFULLY_MERGED_TAGS_MSG, path1, path2);
                LOGGER.info(result);
            } catch (TagException exception) {
                result = String.format(FAILED_TO_MERGE_TAGS_MSG, path1, path2, exception.getMessage());
                LOGGER.error(result, exception);
            }

            return result;
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage(), exception);
            return exception.getMessage();
        }
    }

    @Override
    public String moveTag(String targetTagPath, String destinationPath) {
        String result;

        if (StringUtils.isBlank(targetTagPath)) {
            result = String.format(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, TARGET_TAG_PATH_FIELD_NAME);
            LOGGER.warn(result);
            return result;
        }

        if (StringUtils.isBlank(destinationPath)) {
            result = String.format(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, DESTINATION_PATH_FIELD_NAME);
            LOGGER.warn(result);
            return result;
        }

        if (targetTagPath.equals(destinationPath)) {
            LOGGER.warn(TARGET_AND_DESTINATION_MOVE_PATHES_ARE_MATCH_MSG);
            return TARGET_AND_DESTINATION_MOVE_PATHES_ARE_MATCH_MSG;
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                LOGGER.error(CANNOT_GET_TAG_MANAGER_MSG);
                return CANNOT_GET_TAG_MANAGER_MSG;
            }

            Tag tag = tagManager.resolve(targetTagPath);
            if (Objects.isNull(tag)) {
                result = String.format(TAG_NOT_FOUND_MSG, targetTagPath);
                LOGGER.warn(result);
                return result;
            }

            try {
                tagManager.moveTag(tag, destinationPath);
                result = String.format(SUCCESSFULLY_MOVED_TAG_MSG, targetTagPath, destinationPath);
                LOGGER.info(result);
            } catch (InvalidTagFormatException | TagException exception) {
                result = String.format(FAILED_TO_MOVE_TAG_MSG, targetTagPath, destinationPath, exception.getMessage());
                LOGGER.error(result, exception);
            }

            return result;
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage(), exception);
            return exception.getMessage();
        }
    }

    @Override
    public String editTag(String targetTagPath, String newTitle, String newDescription) {
        String result;

        if (StringUtils.isBlank(targetTagPath)) {
            result = String.format(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, TARGET_TAG_PATH_FIELD_NAME);
            LOGGER.warn(result);
            return result;
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                LOGGER.error(CANNOT_GET_TAG_MANAGER_MSG);
                return CANNOT_GET_TAG_MANAGER_MSG;
            }

            Tag tag = tagManager.resolve(targetTagPath);
            if (Objects.isNull(tag)) {
                result = String.format(TAG_NOT_FOUND_MSG, targetTagPath);
                LOGGER.warn(result);
                return result;
            }

            Node tagNode = tag.adaptTo(Node.class);
            if (Objects.isNull(tagNode)) {
                result = String.format(CANNOT_ADAPT_TAG_TO_NODE_MSG, targetTagPath);
                LOGGER.error(result);
                return result;
            }

            try {
                String updatedPropertiesResult = UPDATED_PROPERTIES_MSG;
                String oldTitle = JcrUtils.getPropertyOrEmptyString(tagNode, JcrConstants.JCR_TITLE);
                if (!oldTitle.equals(newTitle)) {
                    tagNode.setProperty(JcrConstants.JCR_TITLE, newTitle);
                    updatedPropertiesResult += StringUtils.SPACE +
                            String.format(UPDATED_PROPERTY_MSG, JcrConstants.JCR_TITLE, oldTitle, newTitle);
                }

                String oldDescription = JcrUtils.getPropertyOrEmptyString(tagNode, JcrConstants.JCR_DESCRIPTION);
                if (!oldDescription.equals(newDescription)) {
                    tagNode.setProperty(JcrConstants.JCR_DESCRIPTION, newDescription);
                    updatedPropertiesResult += StringUtils.SPACE +
                            String.format(UPDATED_PROPERTY_MSG, JcrConstants.JCR_DESCRIPTION, oldDescription, newDescription);
                }

                if (UPDATED_PROPERTIES_MSG.equals(updatedPropertiesResult)) {
                    result = String.format(NOTHING_TO_UPDATE_MSG, targetTagPath);
                    LOGGER.warn(result);
                } else {
                    tagNode.getSession().save();
                    result = String.format(SUCCESSFULLY_EDITED_TAG_MSG, targetTagPath) + StringUtils.SPACE + updatedPropertiesResult;
                    LOGGER.info(result);
                }
            } catch (RepositoryException exception) {
                result = String.format(FAILED_TO_EDIT_TAG_MSG, targetTagPath, exception.getMessage());
                LOGGER.error(result, exception);
            }

            return result;
        } catch (LoginException exception) {
            LOGGER.error(exception.getMessage(), exception);
            return exception.getMessage();
        }
    }
}
