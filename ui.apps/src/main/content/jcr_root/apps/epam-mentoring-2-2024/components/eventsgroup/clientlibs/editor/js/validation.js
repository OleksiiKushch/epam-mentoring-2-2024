(function () {
  const constants = EPAM.mentoring.events.constants.general;
  const messages = EPAM.mentoring.events.constants.messages;

  const FIRST_INDEX = 0;

  const MAX_EVENT_DURATION_DAYS = 3;

  const FOUNDATION_VALIDATION_VALIDATOR = 'foundation.validation.validator';

  const START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE =
    'The start datetime must be before the end datetime.';
  const END_DATE_MUST_BE_AFTER_START_DATE_ERROR_MESSAGE =
    'The end datetime must be after the start datetime.';
  const DIFFERENCE_BETWEEN_ERROR_MESSAGE = `The difference between the start and end dates must not exceed ${MAX_EVENT_DURATION_DAYS} days.`;

  const EVENT_PATH_RELATED_ERRORS_MESSAGES = [messages.EVENT_ALREADY_SELECTED_ERROR_MESSAGE];

  const registry = $(window).adaptTo(EPAM.mentoring.events.constants.general.FOUNDATION_REGISTRY);

  registry.register(FOUNDATION_VALIDATION_VALIDATOR, {
    selector: '[data-validation=event-path-validation]',
    validate: function (element) {
      return validatePath(element);
    },
  });

  registry.register(FOUNDATION_VALIDATION_VALIDATOR, {
    selector: '[data-validation=event-name-validation]',
    validate: function (element) {
      const $element = $(element);
      const value = $element.val();

      if (value.trim() === constants.EMPTY_STRING) {
        return 'The name cannot be blank.';
      }
    },
  });

  $(document).on('change', 'coral-calendar[name=eventStartDate]', function (event) {
    event.stopPropagation();
    const errorMessage = validateDateTime(this);
  });

  $(document).on('change', 'coral-calendar[name=eventEndDate]', function (event) {
    event.stopPropagation();
    const errorMessage = validateDateTime(this);
  });

  $(document).on('change', 'coral-clock[name=eventStartTime]', function (event) {
    event.stopPropagation();
    const errorMessage = validateDateTime(this);
  });

  $(document).on('change', 'coral-clock[name=eventEndTime]', function (event) {
    event.stopPropagation();
    const errorMessage = validateDateTime(this);
  });

  function validatePath(element) {
    const $element = $(element);
    const value = $element.val();

    if (value.trim() === constants.EMPTY_STRING) {
      return 'The path cannot be blank.';
    }

    // TODO: Maybe add some additional validation, such as checking for prohibited characters.

    return validateDuplicationItemsByPath($element);
  }

  function validateDuplicationItemsByPath($element) {
    const value = $element.val();

    const multifieldItemId = $element.closest('coral-multifield-item').attr('id');
    const $multifield = $element.closest('coral-multifield');

    const $otherEventsPathFields = $multifield
      .find(`coral-multifield-item:not([id="${multifieldItemId}"])`)
      .find('input[name$="event"]');

    let isInvalid = false;
    for (const otherEventPathField of $otherEventsPathFields) {
      const $otherEventPathField = $(otherEventPathField);

      if ($otherEventPathField.val() === value) {
        let isTargetPathProcessed = false;
        for (const dialog of EPAM.mentoring.events.dialog.dialogStack) {
          const dialogContent = dialog.querySelector('coral-dialog-content')?.innerText;
          if (dialogContent && dialogContent.includes(value)) {
            isTargetPathProcessed = true;
            break;
          }
        }

        if (!isTargetPathProcessed) {
          EPAM.mentoring.events.dialog.showErrorDialog(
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

  function validateDateTime(element) {
    const $targetField = $(element);

    const nameAttribute = element.getAttribute('name');
    const isTime = nameAttribute.includes('Time') ? true : false;
    const isEnd = nameAttribute.includes('End') ? true : false;

    const $container = $targetField.closest('.event-datetime-selection');

    const multifieldItemDiv = $targetField
      .closest('coral-multifield-item-content')
      [FIRST_INDEX].querySelector('div > div');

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
            removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              removeErrorHighlightingOfDialogTab('General');
            }
          }
          return;
        }
        $relatedDateField = $container.find(`coral-calendar[name$="eventStartDate"]`);
        if ($relatedDateField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              removeErrorHighlightingOfDialogTab('General');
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
            removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              removeErrorHighlightingOfDialogTab('General');
            }
          }
          return;
        }
        $relatedDateField = $container.find(`coral-calendar[name$="eventEndDate"]`);
        if ($relatedDateField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              removeErrorHighlightingOfDialogTab('General');
            }
          }
          return;
        }
        $relatedTimeField = $container.find(`coral-clock[name$="eventEndTime"]`);
        compareFunction = (start, end) => start > end;
        errorMessage = START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE;
      }
      dateTimeValue = formDateTime($secondPartOfTargetField, $targetField);
    } else {
      if ($targetField.val().trim() === constants.EMPTY_STRING) {
        if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
          removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
          if (isValidAllOtherFieldsInDialogGeneralTab()) {
            removeErrorHighlightingOfDialogTab('General');
          }
        }
        return;
      }
      if (isEnd) {
        $secondPartOfTargetField = $container.find(`coral-clock[name$="eventEndTime"]`);
        $relatedDateField = $container.find(`coral-calendar[name$="eventStartDate"]`);
        if ($relatedDateField.val().trim() === constants.EMPTY_STRING) {
          if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
            removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              removeErrorHighlightingOfDialogTab('General');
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
            removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
            if (isValidAllOtherFieldsInDialogGeneralTab()) {
              removeErrorHighlightingOfDialogTab('General');
            }
          }
          return;
        }
        $relatedTimeField = $container.find(`coral-clock[name$="eventEndTime"]`);
        compareFunction = (start, end) => start > end;
        errorMessage = START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE;
      }
      dateTimeValue = formDateTime($targetField, $secondPartOfTargetField);
    }

    const relatedDateTimeValue = formDateTime($relatedDateField, $relatedTimeField);

    if (dateTimeValue && relatedDateTimeValue) {
      if (compareFunction(dateTimeValue, relatedDateTimeValue)) {
        EPAM.mentoring.events.dialog.showErrorDialog('End Date earlier than Start Date', errorMessage);
        if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
          errorHighlightMultifieldItem(multifieldItemDiv, errorMessage);
          errorHighlightDialogTab('General');
        }
        return errorMessage;
      }

      const errorFromDatesDifference = validateDifferenceBetweenDates(dateTimeValue, relatedDateTimeValue);
      if (errorFromDatesDifference) {
        if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
          errorHighlightMultifieldItem(multifieldItemDiv, errorFromDatesDifference);
          errorHighlightDialogTab('General');
        }
        return errorFromDatesDifference;
      }

      if (isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv)) {
        removeErrorHighlightingOfMultifieldItem(multifieldItemDiv);
        if (isValidAllOtherFieldsInDialogGeneralTab()) {
          removeErrorHighlightingOfDialogTab('General');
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
      EPAM.mentoring.events.dialog.showErrorDialog(
        'Invalid Date Range (Event Is Too Long)',
        DIFFERENCE_BETWEEN_ERROR_MESSAGE
      );
      return DIFFERENCE_BETWEEN_ERROR_MESSAGE;
    }
  }

  function formDateTime($dateField, $timeField) {
    const dateValue = $dateField.val();
    const timeValue = $timeField.val();
    return `${dateValue}${constants.DATE_TIME_SEPARATOR}${timeValue}${constants.SECONDS_MILLISECONDS_ZERO_STUB}${constants.ZULU_TIME}`;
  }

  function revalidateFieldIfInvalidByRelatedError($field, relatedErrorsMessages) {
    const fieldValidation = $field.adaptTo('foundation-validation');
    const fieldErrorMessage = fieldValidation.getValidationMessage();
    if (relatedErrorsMessages.includes(fieldErrorMessage)) {
      fieldValidation.checkValidity();
      fieldValidation.updateUI();
    }
  }

  function errorHighlightMultifieldItem(multifieldItemDiv, errorMessage) {
    const alertIcon = new Coral.Icon().set({
      icon: 'alert',
      size: 'S',
    });
    alertIcon.classList.add('coral-Form-fielderror');

    const tooltip = new Coral.Tooltip().set({
      content: {
        innerHTML: errorMessage,
      },
      variant: 'error',
      placement: 'bottom',
      target: alertIcon,
    });

    multifieldItemDiv.append(alertIcon);
    multifieldItemDiv.append(tooltip);
  }

  function removeErrorHighlightingOfMultifieldItem(multifieldItemDiv) {
    $(multifieldItemDiv).children('coral-icon, coral-tooltip').remove();
  }

  function errorHighlightDialogTab(tabName) {
    $(document)
      .find('coral-dialog coral-tab')
      .get()
      .forEach((tab) => {
        const label = tab.querySelector('coral-tab-label');
        if (label && label.textContent.trim() === tabName) {
          tab.classList.add('is-invalid');
          tab.setAttribute('aria-invalid', 'true');
          tab.setAttribute('invalid', '');
          const icon = tab.querySelector('coral-icon');
          if (icon) {
            icon.removeAttribute('hidden');
          }
        }
      });
  }

  function removeErrorHighlightingOfDialogTab(tabName) {
    $(document)
      .find('coral-dialog coral-tab')
      .get()
      .forEach((tab) => {
        const label = tab.querySelector('coral-tab-label');
        if (label && label.textContent.trim() === tabName) {
          tab.classList.remove('is-invalid');
          tab.removeAttribute('aria-invalid');
          tab.removeAttribute('invalid');
          const icon = tab.querySelector('coral-icon');
          if (icon) {
            icon.setAttribute('hidden', '');
          }
        }
      });
  }

  function isValidAllOtherFieldsWithMultifieldItemLevelAlert(multifieldItemDiv) {
    return !$(multifieldItemDiv).find('input[name$="event"]').adaptTo('foundation-field').isInvalid();
  }

  function isValidAllOtherFieldsInDialogGeneralTab(target) {
    return (
      !$($.find('input[name$="./title"]')[FIRST_INDEX]).adaptTo('foundation-field').isInvalid() &&
      Array.from($.find('input[name$="event"]')).every(
        (field) => !$(field).adaptTo('foundation-field').isInvalid()
      ) &&
      Array.from($.find('input[name$="eventName"]')).every(
        (field) => !$(field).adaptTo('foundation-field').isInvalid()
      )
    );
  }
})();
