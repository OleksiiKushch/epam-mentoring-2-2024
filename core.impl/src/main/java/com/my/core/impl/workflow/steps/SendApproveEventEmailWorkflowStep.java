package com.my.core.impl.workflow.steps;

import com.adobe.granite.workflow.WorkflowSession;
import com.adobe.granite.workflow.exec.WorkItem;
import com.adobe.granite.workflow.exec.WorkflowProcess;
import com.adobe.granite.workflow.metadata.MetaDataMap;
import com.adobe.acs.commons.email.EmailService;
import com.my.core.impl.constants.EventsConstants;
import com.my.core.impl.constants.GeneralConstants;
import org.apache.commons.lang3.StringUtils;
import org.apache.jackrabbit.api.security.user.Authorizable;
import org.apache.jackrabbit.api.security.user.UserManager;
import org.apache.sling.api.resource.ResourceResolver;
import org.jetbrains.annotations.NotNull;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component (
        service = WorkflowProcess.class,
        immediate = true,
        property = {
                GeneralConstants.WORKFLOW_PROCESS_LABEL_PROPERTY + GeneralConstants.EQUALS + "Send E-mail to User from Profile",
                Constants.SERVICE_VENDOR + GeneralConstants.EQUALS + EventsConstants.GENERAL_SERVICE_VENDOR,
                Constants.SERVICE_DESCRIPTION + GeneralConstants.EQUALS + "Custom EPAM Events workflow step for sending an e-mail to the user from their profile.",
        }
)
@Designate (ocd = SendApproveEventEmailWorkflowStep.Configuration.class)
public class SendApproveEventEmailWorkflowStep implements WorkflowProcess {

    private static final Logger LOGGER = LoggerFactory.getLogger(SendApproveEventEmailWorkflowStep.class);

    private static final String CANNOT_ADAPT_RESOURCE_RESOLVER_MSG = "Unable to adapt WorkflowSession to ResourceResolver.";
    private static final String CANNOT_ADAPT_USER_MANAGER_MSG = "Unable to adapt ResourceResolver to UserManager.";

    private static final String NO_COMMENT_MESSAGE = "No additional comments.";

    @Reference
    private EmailService emailService;

    private String senderEmail;
    private String approveEventEmailSubject;
    private String approvedEventEmailTemplatePath;
    private String rejectedEventEmailTemplatePath;

    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        this.senderEmail = configuration.senderEmail();
        this.approveEventEmailSubject = configuration.approveEventEmailSubject();
        this.approvedEventEmailTemplatePath = configuration.approvedEventEmailTemplatePath();
        this.rejectedEventEmailTemplatePath = configuration.rejectedEventEmailTemplatePath();
    }

    @Override
    public void execute(WorkItem workItem, WorkflowSession workflowSession, MetaDataMap metaDataMap) {
        ResourceResolver resourceResolver = workflowSession.adaptTo(ResourceResolver.class);
        if (Objects.isNull(resourceResolver)) {
            LOGGER.error(CANNOT_ADAPT_RESOURCE_RESOLVER_MSG);
            return;
        }

        UserManager userManager = resourceResolver.adaptTo(UserManager.class);
        if (Objects.isNull(userManager)) {
            LOGGER.error(CANNOT_ADAPT_USER_MANAGER_MSG);
            return;
        }

        MetaDataMap workflowMetaDataMap = workItem.getWorkflowData().getMetaDataMap();

        String resultStatus = workflowMetaDataMap.get(EventsConstants.EVENT_RESULT_STATUS_PROPERTY, String.class);
        String emailTemplatePath = getEmailTemplatePath(resultStatus);
        if (StringUtils.isEmpty(emailTemplatePath)) {
            LOGGER.error("");
            return;
        }

        String subject = getSubject(metaDataMap);
        if (StringUtils.isEmpty(subject)) {
            LOGGER.error("");
            return;
        }

        Authorizable sender = getSender(metaDataMap, userManager);
        if (Objects.isNull(sender)) {
            LOGGER.error("");
            return;
        }

        String senderEmail = getUserEmail(sender);
        if (StringUtils.isEmpty(senderEmail)) {
            LOGGER.error("");
            return;
        }

        String senderName = getUserName(sender);
        if (StringUtils.isEmpty(senderName)) {
            LOGGER.warn("");
        }

        String approverId = workflowMetaDataMap.get(EventsConstants.EVENT_USER_ID_PROPERTY, String.class);
        Authorizable approver;
        try {
            approver = userManager.getAuthorizable(approverId);
        } catch (RepositoryException exception) {
            LOGGER.error("");
            return;
        }
        String approverEmail = getApproverEmail(approver, approverId);


        String comment = getComment(workflowMetaDataMap);
        String eventPath = workItem.getWorkflowData().getPayload().toString();
        if (StringUtils.isEmpty(eventPath)) {
            LOGGER.error("");
            return;
        }

        String[] recipientIds = metaDataMap.get(EventsConstants.WORKFLOW_STEP_RECIPIENTS_PROPERTY, String[].class);
        try {
            for (String recipientId : recipientIds) {
                Authorizable recipient = userManager.getAuthorizable(recipientId);
                if (Objects.isNull(recipient)) {
                    LOGGER.error("");
                    break;
                }

                String recipientEmail = getUserEmail(recipient);
                if (StringUtils.isEmpty(recipientEmail)) {
                    LOGGER.error("");
                    break;
                }

                // TODO: Maybe use a DTO to group all email parameters.
                Map<String, String> emailParams = new HashMap<>();
                emailParams.put(EventsConstants.EMAIL_SUBJECT_PARAM, subject);
                emailParams.put(EventsConstants.EMAIL_SENDER_EMAIL_PARAM, senderEmail);
                emailParams.put(EventsConstants.EMAIL_SENDER_NAME_PARAM, senderName);
                emailParams.put(EventsConstants.EMAIL_RECIPIENT_NAME_PARAM, getUserName(recipient));
                emailParams.put(EventsConstants.EMAIL_APPROVER_EMAIL_PARAM, approverEmail);
                emailParams.put(EventsConstants.EMAIL_COMMENT_PARAM, comment);
                emailParams.put(EventsConstants.EMAIL_EVENT_PATH_PARAM, eventPath);
                // TODO: Maybe add additional information about the event, for example, which properties were modified.

                List<String> failureList = emailService.sendEmail(emailTemplatePath, emailParams, recipientEmail);

                if (failureList.isEmpty()) {
                    LOGGER.info("");
                } else {
                    LOGGER.error("");
                }
            }
        } catch (RepositoryException exception) {
            LOGGER.error("");
        }
    }

    private Authorizable getSender(MetaDataMap metaDataMap, UserManager userManager) {
        String senderId = metaDataMap.get(EventsConstants.WORKFLOW_STEP_SENDER_ID_PROPERTY, String.class);
        if (StringUtils.isEmpty(senderId)) {
            LOGGER.debug("");
            senderId = senderEmail;
        }

        try {
            return userManager.getAuthorizable(senderId);
        } catch (RepositoryException exception) {
            LOGGER.error("");
        }

        return null;
    }

    private static @NotNull String getUserName(Authorizable authorizable) {
        try {
            String givenName = authorizable.getProperty(GeneralConstants.USER_PROFILE_GIVEN_NAME_PROPERTY)[GeneralConstants.FIRST_INDEX].getString();
            String familyName = authorizable.getProperty(GeneralConstants.USER_PROFILE_FAMILY_NAME_PROPERTY)[GeneralConstants.FIRST_INDEX].getString();
            return givenName + StringUtils.SPACE + familyName;
        } catch (RepositoryException exception) {
            LOGGER.error("");
        }
        return StringUtils.EMPTY;
    }

    private static @NotNull String getUserEmail(Authorizable authorizable) {
        try {
            if (authorizable.hasProperty(GeneralConstants.USER_PROFILE_EMAIL_PROPERTY)) {
                return authorizable.getProperty(GeneralConstants.USER_PROFILE_EMAIL_PROPERTY)[GeneralConstants.FIRST_INDEX].getString();
            }
        } catch (RepositoryException exception) {
            LOGGER.error("");
        }
        return StringUtils.EMPTY;
    }

    private @NotNull String getSubject(MetaDataMap metaDataMap) {
        String result = metaDataMap.get(EventsConstants.WORKFLOW_STEP_SUBJECT_PROPERTY, String.class);
        if (StringUtils.isEmpty(result)) {
            LOGGER.debug("Subject not set in workflow step dialog; using value from OSGi configuration.");
            return approveEventEmailSubject;
        }
        return result;
    }

    private @NotNull String getEmailTemplatePath(String resultStatus) {
        if (EventsConstants.APPROVED_STATUS.equals(resultStatus)) {
            return approvedEventEmailTemplatePath;
        } else if (EventsConstants.REJECTED_STATUS.equals(resultStatus)) {
            return rejectedEventEmailTemplatePath;
        } else {
            return StringUtils.EMPTY;
        }
    }

    private @NotNull String getComment(MetaDataMap workflowMetaDataMap) {
        String result = workflowMetaDataMap.get(EventsConstants.EVENT_RESULT_COMMENT_PROPERTY, String.class);
        if (StringUtils.isEmpty(result)) {
            return NO_COMMENT_MESSAGE;
        }
        return result;
    }

    private @NotNull String getApproverEmail(Authorizable approver, String defaultValue) {
        if (Objects.isNull(approver)) {
            LOGGER.warn("");
            return defaultValue;
        }

        String result = getUserEmail(approver);
        if (StringUtils.isEmpty(result)) {
            LOGGER.warn("");
            return defaultValue;
        }

        return result;
    }

    @ObjectClassDefinition (
            name = "Send Approve Event E-mail Workflow Step Configuration",
            description = "Configuration for Send Approve Event Email Workflow Step."
    )
    @interface Configuration {

        @AttributeDefinition (
                name = "Sender E-mail",
                description = "Sender e-mail for the target EPAM event approval e-mail."
        )
        String senderEmail() default "eepm.events.notification@test.com";

        @AttributeDefinition (
                name = "Approve Event E-mail Subject",
                description = "Subject of the target EPAM event approval e-mail."
        )
        String approveEventEmailSubject() default "Notification: EPAM Event Modification Result Status";

        @AttributeDefinition (
                name = "Approved Event E-mail Template Path",
                description = "Path in the JCR repository to APPROVED EPAM event e-mail template."
        )
        String approvedEventEmailTemplatePath() default "/etc/notification/email/epam-mentoring-2-2024/event-approved.html";

        @AttributeDefinition (
                name = "Rejected Event Email Template Path",
                description = "Path in the JCR repository to REJECTED EPAM event e-mail template."
        )
        String rejectedEventEmailTemplatePath() default "/etc/notification/email/epam-mentoring-2-2024/event-rejected.html";
    }
}
