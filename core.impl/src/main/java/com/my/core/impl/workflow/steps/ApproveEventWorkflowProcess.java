package com.my.core.impl.workflow.steps;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowData;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

@Component (
        service = WorkflowProcess.class,
        immediate = true,
        property = {
                GeneralConstants.WORKFLOW_PROCESS_LABEL_PROPERTY + GeneralConstants.EQUALS + "Approve Event",
                Constants.SERVICE_VENDOR + GeneralConstants.EQUALS + EventsConstants.GENERAL_SERVICE_VENDOR,
                Constants.SERVICE_DESCRIPTION + GeneralConstants.EQUALS + "Custom EPAM Events workflow step for set event approved / rejected status.",
        }
)
public class ApproveEventWorkflowProcess implements WorkflowProcess {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApproveEventWorkflowProcess.class);

    private static final String EVENT_APPROVED_MSG = "Event at path '{}' marked as {}.";
    private static final String INVALID_PAYLOAD_TYPE_MSG = "Workflow payload type is invalid. Expected JCR_PATH, but got: '{}'";
    private static final String CANNOT_ADAPT_RESOURCE_RESOLVER_MSG = "Unable to adapt WorkflowSession to ResourceResolver.";
    private static final String CANNOT_GET_EVENT_RESOURCE_MSG = "Unable to retrieve event resource at path: '{}'";
    private static final String CANNOT_ADAPT_EVENT_TO_PROPERTIES_MSG = "Unable to adapt event resource to ModifiableValueMap at path: '{}'";
    private static final String INVALID_WORKFLOW_ARGUMENT_MSG = "Workflow step argument is invalid. Expected '{}' or '{}', but got: '{}'";
    private static final String FAILED_TO_COMMIT_EVENT_RESOURCE_MSG = "Failed to commit changes to event resource at path: '{}'; Error message: {}";

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap) {
        WorkflowData workflowData = workItem.getWorkflowData();
        String payloadType = workflowData.getPayloadType();
        if (!GeneralConstants.WORKFLOW_JCR_PATH_PAYLOAD_TYPE.equals(payloadType)) {
            LOGGER.error(INVALID_PAYLOAD_TYPE_MSG, payloadType);
            return;
        }

        String eventPath = workflowData.getPayload().toString();

        ResourceResolver resourceResolver = workflowSession.adaptTo(ResourceResolver.class);
        if (Objects.isNull(resourceResolver)) {
            LOGGER.error(CANNOT_ADAPT_RESOURCE_RESOLVER_MSG);
            return;
        }

        Resource eventResource = resourceResolver.getResource(eventPath);
        if (Objects.isNull(eventResource)) {
            LOGGER.error(CANNOT_GET_EVENT_RESOURCE_MSG, eventPath);
            return;
        }

        ModifiableValueMap properties = eventResource.adaptTo(ModifiableValueMap.class);
        if (Objects.isNull(properties)) {
            LOGGER.error(CANNOT_ADAPT_EVENT_TO_PROPERTIES_MSG, eventPath);
            return;
        }

        String result = metaDataMap.get(GeneralConstants.WORKFLOW_PROCESS_ARGUMENTS_PROPERTY, GeneralConstants.STRING_PROPERTY_TYPE);
        if (EventsConstants.APPROVED_STATUS.equals(result) || EventsConstants.REJECTED_STATUS.equals(result)) {
            properties.put(EventsConstants.STATUS_PROPERTY, result);
            MetaDataMap workflowMetaDataMap = workItem.getWorkflowData().getMetaDataMap();
            workflowMetaDataMap.put(EventsConstants.EVENT_RESULT_STATUS_PROPERTY, result);
            // TODO: It is not necessary to save this and you can get the comment as follows (via `workItem`):
            //  `workItem.getMetaDataMap().get("comment", String.class);`
            String resultComment = workItem.getMetaDataMap().get(GeneralConstants.WORKFLOW_STEP_COMMENT_PROPERTY, String.class);
            workflowMetaDataMap.put(EventsConstants.EVENT_RESULT_COMMENT_PROPERTY, resultComment);
        } else {
            LOGGER.error(INVALID_WORKFLOW_ARGUMENT_MSG, EventsConstants.APPROVED_STATUS, EventsConstants.REJECTED_STATUS, result);
            return;
        }

        try {
            eventResource.getResourceResolver().commit();
            LOGGER.info(EVENT_APPROVED_MSG, eventPath, result);
        } catch (PersistenceException exception) {
            LOGGER.error(FAILED_TO_COMMIT_EVENT_RESOURCE_MSG, eventPath, exception.getMessage());
        }
    }
}
