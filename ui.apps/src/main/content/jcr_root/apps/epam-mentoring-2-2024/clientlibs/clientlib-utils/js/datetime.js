class DateTimeManager {

  #constants = EPAM.mentoring.events.constants.general;

  extractDateFromDatetime(datetime) {
    const constants = this.#constants;
    return datetime.toISOString().split(constants.DATE_TIME_SEPARATOR)[constants.FIRST_INDEX];
  }

  extractTimeFromDatetime(datetime) {
    return datetime.toISOString().slice(11, 16);
  }

  formDateTime(dateValue, timeValue) {
    const constants = this.#constants;
    return `${dateValue}${constants.DATE_TIME_SEPARATOR}${timeValue}${constants.SECONDS_MILLISECONDS_ZERO_STUB}${constants.ZULU_TIME}`;
  }

  isValidDate(datetime) {
    return datetime instanceof Date && !isNaN(datetime.getTime());
  }

}

createNamespace('EPAM.mentoring.events.utils');

EPAM.mentoring.events.utils.dateTimeManager = new DateTimeManager();