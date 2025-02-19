(function () {
  const constants = EPAM.mentoring.events.constants.general;
  const messages = EPAM.mentoring.events.constants.messages;

  const dateTimeUtils = EPAM.mentoring.events.utils.dateTimeManager;
  const dialogStackManager = EPAM.mentoring.events.dialog.error.dialogStackManager;
  const errorHighlightManager = EPAM.mentoring.events.dialog.error.highlightManager;

  const MAX_EVENT_DURATION_DAYS = 3;

  const START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE =
    'The start datetime must be before the end datetime.';
  const END_DATE_MUST_BE_AFTER_START_DATE_ERROR_MESSAGE =
    'The end datetime must be after the start datetime.';
  const DIFFERENCE_BETWEEN_ERROR_MESSAGE = `The difference between the start and end dates must not exceed ${MAX_EVENT_DURATION_DAYS} days.`;

  const EVENT_PATH_RELATED_ERRORS_MESSAGES = [messages.EVENT_ALREADY_SELECTED_ERROR_MESSAGE];

  const registry = $(window).adaptTo(constants.FOUNDATION_REGISTRY);

  registry.register(constants.FOUNDATION_VALIDATION_VALIDATOR, {
    selector: '[data-validation=event-path-validation]',
    validate: function (element) {
      return validatePath(element);
    },
  });

  registry.register(constants.FOUNDATION_VALIDATION_VALIDATOR, {
    selector: '[data-validation=event-name-validation]',
    validate: function (element) {
      const $element = $(element);
      const value = $element.val();

      if (value.trim() === constants.EMPTY_STRING) {
        return 'The event name cannot be blank.';
      }
    },
  });

  $(document).on(constants.CHANGE_EVENT, 'coral-calendar[name="eventStartDate"]', function (event) {
    event.stopPropagation();
    const errorMessage = validateDateTime(this);

    $(this).trigger(constants.VALIDATION_COMPLETE_PROMISE_PROPERTY, [!errorMessage]);
  });

  $(document).on(constants.CHANGE_EVENT, 'coral-calendar[name=eventEndDate]', function (event) {
    event.stopPropagation();
    const errorMessage = validateDateTime(this);

    $(this).trigger(constants.VALIDATION_COMPLETE_PROMISE_PROPERTY, [!errorMessage]);
  });

  $(document).on(constants.CHANGE_EVENT, 'coral-clock[name=eventStartTime]', function (event) {
    event.stopPropagation();
    const errorMessage = validateDateTime(this);
  });

  $(document).on(constants.CHANGE_EVENT, 'coral-clock[name=eventEndTime]', function (event) {
    event.stopPropagation();
    const errorMessage = validateDateTime(this);
  });

  function validatePath(element) {
    const $element = $(element);
    const value = $element.val();

    if (value.trim() === constants.EMPTY_STRING) {
      return 'The event path cannot be blank.';
    }

    // TODO: Maybe add some additional validation, such as checking for prohibited characters.

    return validateDuplicationItemsByPath($element);
  }

  function validateDuplicationItemsByPath($element) {
    const value = $element.val();

    const multifieldItemId = $element.closest('coral-multifield-item').attr(constants.ID_ATTRIBUTE);
    const $multifield = $element.closest('coral-multifield');

    const $otherEventsPathFields = $multifield
      .find(`coral-multifield-item:not([id="${multifieldItemId}"])`)
      .find('input[name$="event"]');

    let isInvalid = false;
    for (const otherEventPathField of $otherEventsPathFields) {
      const $otherEventPathField = $(otherEventPathField);

      if ($otherEventPathField.val() === value) {
        let isTargetPathProcessed = false;
        for (const dialog of dialogStackManager.stack) {
          const dialogContent = dialog.querySelector('coral-dialog-content')?.innerText;
          if (dialogContent && dialogContent.includes(value)) {
            isTargetPathProcessed = true;
            break;
          }
        }

        if (!isTargetPathProcessed) {
          dialogStackManager.showErrorDialog(
            'Event Is Already Selected',
            `An event with the path '${value}' is already present in this event group!`
          );
        }

        isInvalid = true;
      }

      revalidateFieldIfInvalidByRelatedError($otherEventPathField, EVENT_PATH_RELATED_ERRORS_MESSAGES);
    }

    if (isInvalid) {
      return messages.EVENT_ALREADY_SELECTED_ERROR_MESSAGE;
    }
  }

  // TODO: Perform a core refactor of this method.
  function validateDateTime(element) {
    const $targetField = $(element);

    const nameAttribute = element.getAttribute(constants.NAME_ATTRIBUTE);
    const isTime = nameAttribute.includes('Time') ? true : false;
    const isEnd = nameAttribute.includes('End') ? true : false;

    const $container = $targetField.closest('.event-datetime-selection');

    const multifieldItemDiv = $targetField
      .closest('coral-multifield-item-content')
      .find('div > div')
      .get(constants.FIRST_INDEX);

    let $secondPartOfTargetField;
    let $relatedDateField;
    let $relatedTimeField;
    let compareFunction;
    let errorMessage;
    let dateTimeValue;
    if (isTime) {
      if (isEnd) {
        $secondPartOfTargetField = $container.find(`coral-calendar[name$="eventEndDate"]`);
        if ($secondPartOfTargetField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
            }
          }
          return;
        }
        $relatedDateField = $container.find(`coral-calendar[name$="eventStartDate"]`);
        if ($relatedDateField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
            }
          }
          return;
        }
        $relatedTimeField = $container.find(`coral-clock[name$="eventStartTime"]`);
        compareFunction = (end, start) => end < start;
        errorMessage = END_DATE_MUST_BE_AFTER_START_DATE_ERROR_MESSAGE;
      } else {
        $secondPartOfTargetField = $container.find(`coral-calendar[name$="eventStartDate"]`);
        if ($secondPartOfTargetField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
            }
          }
          return;
        }
        $relatedDateField = $container.find(`coral-calendar[name$="eventEndDate"]`);
        if ($relatedDateField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
            }
          }
          return;
        }
        $relatedTimeField = $container.find(`coral-clock[name$="eventEndTime"]`);
        compareFunction = (start, end) => start > end;
        errorMessage = START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE;
      }
      dateTimeValue = dateTimeUtils.formDateTime($secondPartOfTargetField.val(), $targetField.val());
    } else {
      if ($targetField.val().trim() === constants.EMPTY_STRING) {
        if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
          errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
          if (isValidAllOtherFieldsInDialogGeneralTab()) {
            errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
          }
        }
        return;
      }
      if (isEnd) {
        $secondPartOfTargetField = $container.find(`coral-clock[name$="eventEndTime"]`);
        $relatedDateField = $container.find(`coral-calendar[name$="eventStartDate"]`);
        if ($relatedDateField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
            }
          }
          return;
        }
        $relatedTimeField = $container.find(`coral-clock[name$="eventStartTime"]`);
        compareFunction = (end, start) => end < start;
        errorMessage = END_DATE_MUST_BE_AFTER_START_DATE_ERROR_MESSAGE;
      } else {
        $secondPartOfTargetField = $container.find(`coral-clock[name$="eventStartTime"]`);
        $relatedDateField = $container.find(`coral-calendar[name$="eventEndDate"]`);
        if ($relatedDateField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
            }
          }
          return;
        }
        $relatedTimeField = $container.find(`coral-clock[name$="eventEndTime"]`);
        compareFunction = (start, end) => start > end;
        errorMessage = START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE;
      }
      dateTimeValue = dateTimeUtils.formDateTime($targetField.val(), $secondPartOfTargetField.val());
    }

    const relatedDateTimeValue = dateTimeUtils.formDateTime($relatedDateField.val(), $relatedTimeField.val());

    if (dateTimeValue && relatedDateTimeValue) {
      if (compareFunction(dateTimeValue, relatedDateTimeValue)) {
        dialogStackManager.showErrorDialog('End Date earlier than Start Date', errorMessage);
        if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
          errorHighlightManager.errorHighlightMultifieldItem(multifieldItemDiv, errorMessage);
          errorHighlightManager.errorHighlightDialogTab(constants.GENERAL_DIALOG_TAB);
        }
        return errorMessage;
      }

      const errorFromDatesDifference = validateDifferenceBetweenDates(dateTimeValue, relatedDateTimeValue);
      if (errorFromDatesDifference) {
        if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
          errorHighlightManager.errorHighlightMultifieldItem(multifieldItemDiv, errorFromDatesDifference);
          errorHighlightManager.errorHighlightDialogTab(constants.GENERAL_DIALOG_TAB);
        }
        return errorFromDatesDifference;
      }

      if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
        errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
        if (isValidAllOtherFieldsInDialogGeneralTab()) {
          errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
        }
      }
    }
  }

  function validateDifferenceBetweenDates(firstDateStr, secondDateStr) {
    const DAY_IN_MILLISECONDS = 86_400_000; // 1000 ms * 60 sec * 60 min * 24 hr

    const firstDate = new Date(firstDateStr);
    const secondDate = new Date(secondDateStr);
    const diffInTime = Math.abs(secondDate.getTime() - firstDate.getTime());
    const diffInDays = diffInTime / DAY_IN_MILLISECONDS;

    if (diffInDays > MAX_EVENT_DURATION_DAYS) {
      dialogStackManager.showErrorDialog(
        'Invalid Date Range (Event Is Too Long)',
        DIFFERENCE_BETWEEN_ERROR_MESSAGE
      );
      return DIFFERENCE_BETWEEN_ERROR_MESSAGE;
    }
  }

  function revalidateFieldIfInvalidByRelatedError($field, relatedErrorsMessages) {
    const fieldValidation = $field.adaptTo(constants.FOUNDATION_VALIDATION);
    const fieldErrorMessage = fieldValidation.getValidationMessage();
    if (relatedErrorsMessages.includes(fieldErrorMessage)) {
      fieldValidation.checkValidity();
      fieldValidation.updateUI();
    }
  }

  function isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv) {
    const eventField = $(multifieldItemDiv).find('input[name$="event"]').adaptTo(constants.FOUNDATION_FIELD);
    return !eventField.isInvalid();
  }

  function isValidAllOtherFieldsInDialogGeneralTab(target) {
    const fields = ['input[name$="./title"]', 'input[name$="event"]', 'input[name$="eventName"]'];

    return fields.every((selector) => {
      return $(selector)
        .toArray()
        .every((field) => {
          const foundationField = $(field).adaptTo(constants.FOUNDATION_FIELD);
          return !foundationField.isInvalid();
        });
    });
  }
})();
