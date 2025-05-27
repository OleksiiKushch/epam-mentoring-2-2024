package com.my.core.impl.service;

import com.adobe.granite.jmx.annotation.AnnotatedStandardMBean;
import com.day.cq.commons.jcr.JcrConstants;
import com.day.cq.tagging.InvalidTagFormatException;
import com.day.cq.tagging.Tag;
import com.day.cq.tagging.TagException;
import com.day.cq.tagging.TagManager;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import com.my.core.impl.utils.SecurityHelper;
import com.my.core.service.TagManagerMBean;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.LoginException;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ResourceResolverFactory;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.management.DynamicMBean;
import javax.management.NotCompliantMBeanException;
import java.util.Objects;

@Component (
        service = DynamicMBean.class,
        immediate = true,
        property = {
                "jmx.objectname=com.my.core.service:type=TagManager"
        }
)
public class DefaultTabManagerMBean extends AnnotatedStandardMBean implements TagManagerMBean {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultTabManagerMBean.class);

    private static final String CANNOT_GET_TAG_MANAGER_MSG = "Unable to obtain TagManager instance.";
    private static final String CANNOT_ADAPT_TAG_TO_NODE_MSG = "Unable to adapt tag to node by path: '%s'";
    private static final String CANNOT_ADAPT_TAG_TO_RESOURCE_MSG = "Unable to adapt tag to resource by path: '%s'";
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
        if (StringUtils.isBlank(path)) {
            return logAndReturnWarnResultMessage(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, PATH_FIELD_NAME);
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                return logAndReturnErrorResultMessage(CANNOT_GET_TAG_MANAGER_MSG);
            }

            if (StringUtils.isEmpty(title)) {
                String[] segments = path.split(GeneralConstants.SLASH);
                title = segments[segments.length - 1];
            }

            try {
                tagManager.createTag(path, title, description);
                return logAndReturnInfoResultMessage(SUCCESSFULLY_CREATED_TAG_MSG, path, title);
            } catch (InvalidTagFormatException exception) {
                return logAndReturnExceptionWithMessage(exception, FAILED_TO_CREATE_TAG_MSG, path, title, exception.getMessage());
            }
        } catch (LoginException exception) {
            return logAndReturnExceptionMessage(exception);
        }
    }

    @Override
    public String deleteTag(String path) {
        if (StringUtils.isBlank(path)) {
            return logAndReturnWarnResultMessage(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, PATH_FIELD_NAME);
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                return logAndReturnErrorResultMessage(CANNOT_GET_TAG_MANAGER_MSG);
            }

            Tag tag = tagManager.resolve(path);
            if (Objects.nonNull(tag)) {
                tagManager.deleteTag(tag);
                return logAndReturnInfoResultMessage(SUCCESSFULLY_DELETED_TAG_MSG, path);
            } else {
                return logAndReturnWarnResultMessage(TAG_NOT_FOUND_MSG, path);
            }
        } catch (LoginException exception) {
            return logAndReturnExceptionMessage(exception);
        }
    }

    @Override
    public String mergeTag(String path1, String path2) {
        if (StringUtils.isBlank(path1)) {
            return logAndReturnWarnResultMessage(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, PATH1_FIELD_NAME);
        }

        if (StringUtils.isBlank(path2)) {
            return logAndReturnWarnResultMessage(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, PATH2_FIELD_NAME);
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                return logAndReturnErrorResultMessage(CANNOT_GET_TAG_MANAGER_MSG);
            }

            Tag tag1 = tagManager.resolve(path1);
            if (Objects.isNull(tag1)) {
                return logAndReturnWarnResultMessage(TAG_NOT_FOUND_MSG, path1);
            }

            Tag tag2 = tagManager.resolve(path2);
            if (Objects.isNull(tag2)) {
                return logAndReturnWarnResultMessage(TAG_NOT_FOUND_MSG, path2);
            }

            try {
                tagManager.mergeTag(tag1, tag2);
                return logAndReturnInfoResultMessage(SUCCESSFULLY_MERGED_TAGS_MSG, path1, path2);
            } catch (TagException exception) {
                return logAndReturnExceptionWithMessage(exception, FAILED_TO_MERGE_TAGS_MSG, path1, path2, exception.getMessage());
            }
        } catch (LoginException exception) {
            return logAndReturnExceptionMessage(exception);
        }
    }

    // TODO: This implementation slightly different from the one in Touch UI (localhost:4502/aem/tags).
    //  If the destination path does not include a new tag name (i.e., it ends at a parent tag), the system will attempt to append the target tag's name as the next segment of the destination path.
    //  Examples:
    //  If you have the tags:
    //  > `category-tag/subcategory1-tag/tag-name`
    //  > `category-tag/subcategory2-tag`
    //  and you try to move `category-tag/subcategory1-tag/tag-name` to `category-tag/subcategory2-tag`, the system will automatically append `/tag-name` to the destination path, resulting in `category-tag/subcategory2-tag/tag-name`.
    //  Maybe also repeating this implementation and automatically adding the corresponding segment at the end of the destination path.
    @Override
    public String moveTag(String targetTagPath, String destinationPath) {
        if (StringUtils.isBlank(targetTagPath)) {
            return logAndReturnWarnResultMessage(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, TARGET_TAG_PATH_FIELD_NAME);
        }

        if (StringUtils.isBlank(destinationPath)) {
            return logAndReturnWarnResultMessage(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, DESTINATION_PATH_FIELD_NAME);
        }

        if (targetTagPath.equals(destinationPath)) {
            return logAndReturnWarnResultMessage(TARGET_AND_DESTINATION_MOVE_PATHES_ARE_MATCH_MSG);
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                return logAndReturnErrorResultMessage(CANNOT_GET_TAG_MANAGER_MSG);
            }

            Tag tag = tagManager.resolve(targetTagPath);
            if (Objects.isNull(tag)) {
                return logAndReturnWarnResultMessage(TAG_NOT_FOUND_MSG, targetTagPath);
            }

            try {
                tagManager.moveTag(tag, destinationPath);
                return logAndReturnInfoResultMessage(SUCCESSFULLY_MOVED_TAG_MSG, targetTagPath, destinationPath);
            } catch (InvalidTagFormatException | TagException exception) {
                return logAndReturnExceptionWithMessage(exception, FAILED_TO_MOVE_TAG_MSG, targetTagPath, destinationPath, exception.getMessage());
            }
        } catch (LoginException exception) {
            return logAndReturnExceptionMessage(exception);
        }
    }

    @Override
    public String editTag(String targetTagPath, String newTitle, String newDescription) {
        if (StringUtils.isBlank(targetTagPath)) {
            return logAndReturnWarnResultMessage(REQIERED_FIELD_CANNOT_BE_BLANK_MSG, TARGET_TAG_PATH_FIELD_NAME);
        }

        try (ResourceResolver resourceResolver = SecurityHelper.getServiceResourceResolver(resourceResolverFactory, EventsConstants.TAG_MANAGER_SERVICE_USER)) {
            TagManager tagManager = resourceResolver.adaptTo(TagManager.class);
            if (Objects.isNull(tagManager)) {
                return logAndReturnErrorResultMessage(CANNOT_GET_TAG_MANAGER_MSG);
            }

            Tag tag = tagManager.resolve(targetTagPath);
            if (Objects.isNull(tag)) {
                return logAndReturnWarnResultMessage(TAG_NOT_FOUND_MSG, targetTagPath);
            }

            Resource tagResource = tag.adaptTo(Resource.class);
            if (Objects.isNull(tagResource)) {
                return logAndReturnErrorResultMessage(CANNOT_ADAPT_TAG_TO_RESOURCE_MSG, targetTagPath);
            }

            try {
                String updatedPropertiesResult = UPDATED_PROPERTIES_MSG;
                updatedPropertiesResult += updatePropertyIfChanged(tagResource, JcrConstants.JCR_TITLE, newTitle);
                updatedPropertiesResult += updatePropertyIfChanged(tagResource, JcrConstants.JCR_DESCRIPTION, newDescription);

                if (UPDATED_PROPERTIES_MSG.equals(updatedPropertiesResult)) {
                    return logAndReturnWarnResultMessage(NOTHING_TO_UPDATE_MSG, targetTagPath);
                } else {
                    return logAndReturnInfoResultMessage(String.format(SUCCESSFULLY_EDITED_TAG_MSG, targetTagPath) + StringUtils.SPACE + updatedPropertiesResult);
                }
            } catch (PersistenceException exception) {
                return logAndReturnExceptionWithMessage(exception, FAILED_TO_EDIT_TAG_MSG, targetTagPath, exception.getMessage());
            }
        } catch (LoginException exception) {
            return logAndReturnExceptionMessage(exception);
        }
    }

    private String updatePropertyIfChanged(Resource resource, String propertyName, String newValue) throws PersistenceException {
        ModifiableValueMap properties = resource.adaptTo(ModifiableValueMap.class);
        if (Objects.isNull(properties))
            return StringUtils.EMPTY;

        String oldValue = properties.get(propertyName, StringUtils.EMPTY);
        if (!Objects.equals(oldValue, newValue)) {
            properties.put(propertyName, newValue);
            resource.getResourceResolver().commit();
            return StringUtils.SPACE + String.format(UPDATED_PROPERTY_MSG, propertyName, oldValue, newValue);
        }
        return StringUtils.EMPTY;
    }

    private String logAndReturnInfoResultMessage(String message, Object... args) {
        String result = String.format(message, args);
        LOGGER.info(result);
        return result;
    }

    private String logAndReturnWarnResultMessage(String message, Object... args) {
        String result = String.format(message, args);
        LOGGER.warn(result);
        return result;
    }

    private String logAndReturnErrorResultMessage(String message, Object... args) {
        String result = String.format(message, args);
        LOGGER.error(result);
        return result;
    }

    private String logAndReturnExceptionWithMessage(Exception exception, String message, Object... args) {
        String result = String.format(message, args);
        LOGGER.error(result, exception);
        return result;
    }

    private String logAndReturnExceptionMessage(Exception exception) {
        LOGGER.error(exception.getMessage(), exception);
        return exception.getMessage();
    }
}
