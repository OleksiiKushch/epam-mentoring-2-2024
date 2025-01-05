(function () {
  const EMPTY_STRING = '';

  const MAX_EVENT_DURATION_DAYS = 3;

  const FOUNDATION_VALIDATION_VALIDATOR = 'foundation.validation.validator';

  const START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE = 'The start date must be before the end date.';
  const END_DATE_MUST_BE_AFTER_START_DATE_ERROR_MESSAGE = 'The end date must be after the start date.';
  const DIFFERENCE_BETWEEN_ERROR_MESSAGE = `The difference between the start and end dates must not exceed ${MAX_EVENT_DURATION_DAYS} days.`;
  const RELATED_DATES_ERROR_MESSAGES = [
    START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE,
    END_DATE_MUST_BE_AFTER_START_DATE_ERROR_MESSAGE,
    DIFFERENCE_BETWEEN_ERROR_MESSAGE,
  ];

  const registry = $(window).adaptTo('foundation-registry');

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

      if (value.trim() === EMPTY_STRING) {
        return 'The name cannot be blank.';
      }
    },
  });

  registry.register(FOUNDATION_VALIDATION_VALIDATOR, {
    selector: '[data-validation=event-startDate-validation]',
    validate: function (element) {
      return validateDate(
        element,
        'coral-datepicker[name$="eventEndDate"]',
        (start, end) => start > end,
        START_DATE_MUST_BE_BEFORE_END_DATE_ERROR_MESSAGE
      );
    },
  });

  registry.register(FOUNDATION_VALIDATION_VALIDATOR, {
    selector: '[data-validation=event-endDate-validation]',
    validate: function (element) {
      return validateDate(
        element,
        'coral-datepicker[name$="eventStartDate"]',
        (end, start) => end < start,
        END_DATE_MUST_BE_AFTER_START_DATE_ERROR_MESSAGE
      );
    },
  });

  function validatePath(element) {
    const $element = $(element);
    const value = $element.val();

    if (value.trim() === EMPTY_STRING) {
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
      .find('input[name$="eventPath"]');

    let isInvalid = false;
    $otherEventsPathFields.each(function () {
      const $otherEventPathField = $(this);

      if ($otherEventPathField.val() === value) {
        let isTargetPathProcessed = false;
        for (const dialog of dialogStack) {
          const dialogContent = dialog.querySelector('coral-dialog-content')?.innerText;
          if (dialogContent && dialogContent.includes(value)) {
            isTargetPathProcessed = true;
            break;
          }
        }

        if (!isTargetPathProcessed) {
          showErrorDialog(
            'Event Is Already Selected',
            `An event with the path '${value}' is already present in this event group!`
          );
        }

        isInvalid = true;
      }

      // Maybe also instantly error-highlight the related date picker.

      const otherEventPathFieldValidation = $otherEventPathField.adaptTo('foundation-validation');
      if (!otherEventPathFieldValidation.getValidity().isValid()) {
        otherEventPathFieldValidation.checkValidity();
        otherEventPathFieldValidation.updateUI();
      }
    });

    if (isInvalid) {
      return EVENT_ALREADY_SELECTED_ERROR_MESSAGE;
    }
  }

  function validateDate(element, relatedDateSelector, compareFn, errorMessage) {
    const $element = $(element);
    const value = $element.val();

    const $container = $element.closest('div');
    const $relatedDatePicker = $container.find(relatedDateSelector);

    if ($relatedDatePicker.length) {
      const relatedDateValue = $relatedDatePicker.val();

      if (value && relatedDateValue) {
        if (compareFn(value, relatedDateValue)) {
          return errorMessage;
        }

        const errorFromDatesDifference = validateDifferenceBetweenDates(value, relatedDateValue);
        if (errorFromDatesDifference) {
          return errorFromDatesDifference;
        }

        // Maybe also instantly error-highlight the related date picker.

        const relatedDatePickerValidation = $relatedDatePicker.adaptTo('foundation-validation');
        const relatedDatePickerValidationErrorMessage = relatedDatePickerValidation.getValidationMessage();
        if (RELATED_DATES_ERROR_MESSAGES.includes(relatedDatePickerValidationErrorMessage)) {
          relatedDatePickerValidation.checkValidity();
          relatedDatePickerValidation.updateUI();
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
      showErrorDialog('Invalid Date Range', DIFFERENCE_BETWEEN_ERROR_MESSAGE);
      return DIFFERENCE_BETWEEN_ERROR_MESSAGE;
    }
  }
})();
