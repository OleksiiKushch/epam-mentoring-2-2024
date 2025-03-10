package com.my.core.impl.jobs;

import com.my.core.impl.constants.GeneralConstants;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

@Component (
        service = JobConsumer.class,
        immediate = true,
        property = {
                Constants.SERVICE_DESCRIPTION + GeneralConstants.EQUALS + "Log Current Date Time Job",
                JobConsumer.PROPERTY_TOPICS + GeneralConstants.EQUALS + LogCurrentDateTimeJob.TOPIC
        }
)
public class LogCurrentDateTimeJob implements JobConsumer {

    public static final String TOPIC = "logCurrentDateTime/job";

    private static final Logger LOGGER = LoggerFactory.getLogger(LogCurrentDateTimeJob.class);

    public static final String TOPIC = "logCurrentDateTime/job";

    private static final String LOG_CURRENT_DATE_TIME_MESSAGE =
            "Executing LogCurrentDateTimeJob. Triggered successfully by User ID: {}; Timestamp: {}";
    private static final String EXCEPTION_LOG_MESSAGE = "Something went wrong. Exception: {}";

    @Override
    public JobResult process(Job job) {
        try {
            String userIdWhoRunJob = job.getProperty(GeneralConstants.USER_ID_PROPERTY, String.class);
            LOGGER.info(LOG_CURRENT_DATE_TIME_MESSAGE, userIdWhoRunJob, LocalDateTime.now());
            // Here can be some additional logic that can throw an exception and cause a failure. (currently, this try-catch block is useless)
            return JobConsumer.JobResult.OK;
        } catch (Exception exception) {
            LOGGER.error(EXCEPTION_LOG_MESSAGE, exception.getMessage(), exception);
            return JobResult.FAILED;
        }
    }
}
