createNamespace('EPAM.mentoring.events.constants');

EPAM.mentoring.events.constants.general = {
  EMPTY_STRING: '',
  FIRST_INDEX: 0,

  DATE_TIME_SEPARATOR: 'T',
  ZULU_TIME: 'Z', // same as `+00:00` (UTC)
  SECONDS_MILLISECONDS_ZERO_STUB: ':00.000',

  CLASS_SELECTOR: '.',

  CHANGE_EVENT: 'change',
  CLICK_EVENT: 'click',

  NAME_ATTRIBUTE: 'name',
  ID_ATTRIBUTE: 'id',

  PROPERTY_SLING_HINT_DELIMITER: '@',
  SLING_TYPE_HINT: this.PROPERTY_SLING_HINT_DELIMITER + 'TypeHint',

  DATE_TYPE: 'Date',

  JQ_XHR_RESPONSE_NOT_FOUND: 'Not Found',

  FOUNDATION_REGISTRY: 'foundation-registry',
  FOUNDATION_FIELD: 'foundation-field',
  FOUNDATION_VALIDATION: 'foundation-validation',
  FOUNDATION_VALIDATION_VALIDATOR: 'foundation.validation.validator',
  FOUNDATION_FORM_SUBMIT: 'foundation.form.submit',

  FOUNDATION_CONTENTLOADED_EVENT: 'foundation-contentloaded',

  JCR_PRIMARY_TYPE: 'jcr:primaryType',

  EPM_EVENT: 'epm:event',

  VALIDATION_COMPLETE_PROMISE_PROPERTY: 'validationComplete',
  INITIAL_VALUE: 'initial-value',

  GENERAL_DIALOG_TAB: 'General',
};
