// TODO: Create UI tests to cover the following validation functionality (maybe use Selenium or something similar).
(function () {
  const constants = EPAM.mentoring.events.constants.general;
  const messages = EPAM.mentoring.events.constants.messages;

  const dateTimeUtils = EPAM.mentoring.events.utils.dateTimeManager;
  const dialogStackManager = EPAM.mentoring.events.dialog.error.dialogStackManager;
  const errorHighlightManager = EPAM.mentoring.events.dialog.error.highlightManager;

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

  // TODO: Fix bug. If you upload an incorrect event (e.g., one with a date validation error, such as an event being more than 3 days old),
  //  then upload the same event as second, the bug will be reproduced. A modal window with an error will be displayed,
  //  but after closing it, a gray screen will remain (as if another modal error window is still active).
  //  This can be fixed, for example, by pressing the ESC key on the keyboard.
  function validateDateTime(element) {
    const $element = $(element);
    const attributeName = element.getAttribute(constants.NAME_ATTRIBUTE);
    const isTime = attributeName.includes('Time');
    const isEnd = attributeName.includes('End');

    const $container = $element.closest('.event-datetime-selection');
    const multifieldItemDiv = $element
      .closest('coral-multifield-item-content')
      .find('div > div')
      .get(constants.FIRST_INDEX);

    let targetSuffix = isEnd ? 'End' : 'Start';
    let relatedSuffix = isEnd ? 'Start' : 'End';

    const $targetDateField = $container.find(`coral-calendar[name$="event${targetSuffix}Date"]`);
    const $targetTimeField = $container.find(`coral-clock[name$="event${targetSuffix}Time"]`);
    const $relatedDateField = $container.find(`coral-calendar[name$="event${relatedSuffix}Date"]`);
    const $relatedTimeField = $container.find(`coral-clock[name$="event${relatedSuffix}Time"]`);

    if (!hasValue($targetDateField) || !hasValue($relatedDateField)) {
      removeHighlighting(multifieldItemDiv);
      return;
    }

    const target = dateTimeUtils.formDateTime(
      $targetDateField.val(),
      isTime ? $element.val() : $targetTimeField.val()
    );
    const related = dateTimeUtils.formDateTime($relatedDateField.val(), $relatedTimeField.val());

    const comparisonErrorMessage = validateDateComparison(target, related, isEnd);
    if (comparisonErrorMessage) {
      dialogStackManager.showErrorDialog('End Date earlier than Start Date', comparisonErrorMessage);
      return highlight(multifieldItemDiv, comparisonErrorMessage);
    }

    const differenceErrorMessage = validateDifferenceBetweenDates(target, related);
    if (differenceErrorMessage) {
      dialogStackManager.showErrorDialog('Invalid Date Range (Event Is Too Long)', differenceErrorMessage);
      return highlight(multifieldItemDiv, differenceErrorMessage);
    }

    removeHighlighting(multifieldItemDiv);
  }

  function hasValue($field) {
    return $field.val().trim() !== constants.EMPTY_STRING;
  }

  function validateDateComparison(target, related, isEnd) {
    if (isEnd && target <= related) {
      return 'The end datetime must be after the start datetime.';
    } else if (!isEnd && target >= related) {
      return 'The start datetime must be before the end datetime.';
    }
  }

  function removeHighlighting(multifieldItemDiv) {
    if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
      errorHighlightManager.removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
      if (isValidAllOtherFieldsInDialogGeneralTab()) {
        errorHighlightManager.removeErrorHighlightingOfDialogTab(constants.GENERAL_DIALOG_TAB);
      }
    }
  }

  function highlight(multifieldItemDiv, errorMessage) {
    if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
      errorHighlightManager.errorHighlightMultifieldItem(multifieldItemDiv, errorMessage);
      errorHighlightManager.errorHighlightDialogTab(constants.GENERAL_DIALOG_TAB);
    }
    return errorMessage;
  }

  function validateDifferenceBetweenDates(firstDateStr, secondDateStr) {
    const MAX_EVENT_DURATION_DAYS = 3;
    const DAY_IN_MILLISECONDS = 86_400_000; // 1000 ms * 60 sec * 60 min * 24 hr

    const firstDate = new Date(firstDateStr);
    const secondDate = new Date(secondDateStr);
    const diffInTime = Math.abs(secondDate.getTime() - firstDate.getTime());
    const diffInDays = diffInTime / DAY_IN_MILLISECONDS;

    if (diffInDays > MAX_EVENT_DURATION_DAYS) {
      return `The difference between the start and end dates must not exceed ${MAX_EVENT_DURATION_DAYS} days.`;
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
