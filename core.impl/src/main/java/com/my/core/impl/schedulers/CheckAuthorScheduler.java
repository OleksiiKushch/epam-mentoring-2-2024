package com.my.core.impl.schedulers;

import com.my.core.impl.constants.GeneralConstants;
import org.apache.sling.commons.scheduler.ScheduleOptions;
import org.apache.sling.commons.scheduler.Scheduler;
import org.apache.sling.settings.SlingSettingsService;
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

import java.time.LocalDateTime;

@Component (service = Runnable.class, immediate = true)
@Designate (ocd = CheckAuthorScheduler.Configuration.class)
public class CheckAuthorScheduler implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(CheckAuthorScheduler.class);

    private static final String UNSCHEDULE_LOG_MESSAGE = "The Check Author Scheduler was unscheduled (stopped and removed).";
    private static final String SCHEDULE_LOG_MESSAGE = "The Check Author Scheduler was schedule (added and started).";
    private static final String IS_NOT_AUTHOR_LOG_MESSAGE =
            "The Check Author Scheduler was not scheduled because the current run modes do not include the \"author\" run mode.";
    private static final String SCHEDULED_TASK_EXECUTED_LOG_MESSAGE = "The Check Author Scheduler executed at {}";

    @Reference
    private Scheduler scheduler;

    @Reference
    private SlingSettingsService slingSettingsService;

    @Activate
    @Modified
    protected void activate(Configuration configuration) {
        schedule(configuration);
    }

    @Deactivate
    protected void deactivate() {
        unSchedule();
    }

    private void unSchedule() {
        scheduler.unschedule(getSchedulerId());
        LOGGER.debug(UNSCHEDULE_LOG_MESSAGE);
    }

    private void schedule(Configuration configuration) {
        if (isAuthorRunMode()) {
            ScheduleOptions scheduleOptions = scheduler.EXPR(configuration.schedulerExpression());
            scheduleOptions.name(getSchedulerId());
            scheduleOptions.canRunConcurrently(false);
            scheduler.schedule(this, scheduleOptions);  // `this` here is a Scheduled Task (Runnable)
            LOGGER.debug(SCHEDULE_LOG_MESSAGE);
        } else {
            LOGGER.debug(IS_NOT_AUTHOR_LOG_MESSAGE);
        }
    }

    // Another option to get the run mode programmatically is to obtain a `ResourceResolver` using `ResourceResolverFactory` and adapt it to `RunMode`.
    // Then, use the `isActive` method to check whether the "author" run mode is active.
    // However, both of these solutions are generally not recommended because AEM as a Cloud Service does not support access to run modes at runtime.
    // It is better to use configuration files for the target run mode and the `ConfigurationPolicy.REQUIRE` property to achieve the same result
    // (executing only for a specific target run mode, in this case, "author").
    private boolean isAuthorRunMode() {
        return slingSettingsService.getRunModes().contains(GeneralConstants.AUTHOR_RUN_MODE);
    }

    private String getSchedulerId() {
        return CheckAuthorScheduler.class.getName();
    }

    @Override
    public void run() {
        LOGGER.info(SCHEDULED_TASK_EXECUTED_LOG_MESSAGE, LocalDateTime.now());
    }

    @ObjectClassDefinition (
            name="Check Author Scheduled Task Configuration",
            description = "A simple check of the date and time on the author instance for a cron-job-like (scheduled) task."
    )
    @interface Configuration {

        String SCHEDULER_EXPRESSION_DEFAULT_VALUE = "0 */3 * * * ?";

        @AttributeDefinition (
                name = "Cron-job expression",
                description = "Set the cron-job expression for scheduler execution. Default: at every 3rd minute.",
                defaultValue = SCHEDULER_EXPRESSION_DEFAULT_VALUE   // TODO: Investigate what the following property does, is it required?
        )
        String schedulerExpression() default SCHEDULER_EXPRESSION_DEFAULT_VALUE;
    }
}
