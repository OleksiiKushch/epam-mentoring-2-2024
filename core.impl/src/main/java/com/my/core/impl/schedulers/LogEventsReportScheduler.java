package com.my.core.impl.schedulers;

import com.my.core.impl.jobs.LogEventsReportJob;
import org.apache.sling.event.jobs.JobManager;
import org.apache.sling.event.jobs.ScheduledJobInfo;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

@Component (
        service = LogEventsReportScheduler.class,
        immediate = true,
        configurationPolicy = ConfigurationPolicy.REQUIRE
)
@Designate (ocd = LogEventsReportScheduler.Configuration.class)
public class LogEventsReportScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogEventsReportScheduler.class);

    private static final String SCHEDULED_JOB_LOG_MSG = "Job (topic: {}) has been scheduled successfully (scheduler cron expression: {}).";
    private static final String FAILED_SCHEDULED_JOB_LOG_MSG = "Cannot schedule job (topic: {}).";
    private static final String UNSCHEDULED_JOB_LOG_MSG = "Job (topic: {}) has been unscheduled (stopped).";

    @Reference
    private JobManager jobManager;

    private ScheduledJobInfo scheduledJobInfo;

    // Without `ConfigurationPolicy.REQUIRE`, the activate method is called twice: first with the default configuration
    // and second with the prepared configuration from a file in the project. As a result, two scheduled jobs are created.
    // After deactivation, only the second one will be stopped.
    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        String schedulerCronExpression = configuration.schedulerExpression();
        scheduledJobInfo = jobManager.createJob(LogEventsReportJob.TOPIC)
                .schedule()
                .cron(schedulerCronExpression)
                .add();
        if (Objects.nonNull(scheduledJobInfo)) {
            LOGGER.debug(SCHEDULED_JOB_LOG_MSG, LogEventsReportJob.TOPIC, schedulerCronExpression);
        } else {
            LOGGER.debug(FAILED_SCHEDULED_JOB_LOG_MSG, LogEventsReportJob.TOPIC);
        }
    }

    @Deactivate
    protected void deactivate() {
        if (Objects.nonNull(scheduledJobInfo)) {
            scheduledJobInfo.unschedule();
            LOGGER.debug(UNSCHEDULED_JOB_LOG_MSG, LogEventsReportJob.TOPIC);
        }
    }

    @ObjectClassDefinition (
            name="Log Events Report Scheduled Job Configuration",
            description = "Configuration for Log Events Report Scheduled Job."
    )
    @interface Configuration {

        String SCHEDULER_EXPRESSION_DEFAULT_VALUE = "0 */5 * * * ?";

        @AttributeDefinition (
                name = "Cron-job expression",
                description = "Set the cron-job expression for scheduler execution. Default: at every 5rd minute.",
                defaultValue = SCHEDULER_EXPRESSION_DEFAULT_VALUE
        )
        String schedulerExpression() default SCHEDULER_EXPRESSION_DEFAULT_VALUE;
    }
}
