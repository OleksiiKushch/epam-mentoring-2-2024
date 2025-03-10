package com.my.core.impl.schedulers;

import com.my.core.impl.jobs.LogEventsReportJob;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.JobManager;
import org.apache.sling.event.jobs.ScheduledJobInfo;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

@Component (service = LogEventsReportScheduler.class, immediate = true)
@Designate (ocd = LogEventsReportScheduler.Configuration.class)
public class LogEventsReportScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogEventsReportScheduler.class);

    private static final String SCHEDULED_JOB_LOG_MSG = "Job (topic: {}) has been scheduled successfully (scheduler cron expression: {}).";
    private static final String FAILED_SCHEDULED_JOB_LOG_MSG = "Cannot schedule job (topic: {}).";
    private static final String UNSCHEDULED_JOB_LOG_MSG = "Job (id: {}, topic: {}) has been unscheduled (stopped).";

    @Reference
    private JobManager jobManager;

    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        String schedulerCronExpression = configuration.schedulerExpression();
        ScheduledJobInfo scheduledJobInfo = jobManager.createJob(LogEventsReportJob.TOPIC)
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
        Job job = jobManager.getJob(LogEventsReportJob.TOPIC, null);
        if (Objects.nonNull(job)) {
            jobManager.stopJobById(job.getId());
            LOGGER.debug(UNSCHEDULED_JOB_LOG_MSG, job.getId(), LogEventsReportJob.TOPIC);
        }
        // TODO: For some reason, the current implementation of `jobManager.getJob` by topic doesn't work (returns `null`).
        //  As a result, the scheduled job is not unscheduled.
        //  Maybe save `ScheduledJobInfo` as a field and use the `unschedule` method here
        //  instead of getting it via `JobManager` and the `stopJobById` method.
    }

    @ObjectClassDefinition (
            name="Log Events Report Scheduled Job Configuration",
            description = "Configuration for Log Events Report Scheduled Job."
    )
    public static @interface Configuration {

        @AttributeDefinition (
                name = "Cron-job expression",
                description = "Set the cron-job expression for scheduler execution. Default: at every 5rd minute.",
                defaultValue = "0 */5 * * * ?"
        )
        String schedulerExpression();
    }
}
