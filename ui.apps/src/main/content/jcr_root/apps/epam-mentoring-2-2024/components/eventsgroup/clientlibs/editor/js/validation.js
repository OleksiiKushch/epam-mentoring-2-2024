(function () {
  const EMPTY_STRING = '';

  const FOUNDATION_VALIDATION_VALIDATOR = 'foundation.validation.validator';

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
        'The start date must be before the end date.'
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
        'The end date must be after the start date.'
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
    for (const otherEventPathField of $otherEventsPathFields) {
      const $otherEventPathField = $(otherEventPathField);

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

      // Revalidate all related fields and mark them as valid if they are invalid and the related (target) field is already valid.
      // This is necessary because if one related field is invalid, the other is also considered invalid. Likewise, if one field is valid, the other should be valid too.
      // Important: If a field has both related errors and individual (non-related) errors, such as spelling or formatting mistakes specific to that field, this logic should only apply to related errors.
      // Revalidation should happen only if the current error is related. In this case, all event path validations are related or affected , so we can revalidate the related field if it's just invalid.
      // TODO: Create test cases for when there is one invalid field displayed on the UI (an already selected event with a repeated path)
      //  and we change the related field to fix this error, but specify another existing path.
      //  As a result, the initial error highlighting should disappear, and a new one should appear on the updated field.
      //  Notes: This test requires three items (events). The item with the initial error should be the third,
      //  the related item should be the first, and the path set for the related field should come from the second item.
      //  This test also demonstrates why we need to revalidate all fields. It might seem that we could simply exit as soon as the first duplication is found
      //  (using `return ERROR_MESSAGE;` instead of `isInvalid = true;`), and revalidate before checking for duplication (`if ($otherEventPathField.val() === value) {`).
      //  The behavior in most cases would seem fine (even if similar errors already exist in the dialog, and we are fixing the initial error by providing a unique path).
      //  However, in this particular case, it will not clear the initial error.
      revalidateFieldIfInvalid($otherEventPathField);

      // Maybe also instantly error-highlight the related (other) event path field.
      // It currently highlights only after submission (when all fields are revalidated).
    }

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

        // Revalidate the related date picker (event start / end date field) and make it valid if it's invalid and
        // the related (target) field is already valid. This is necessary because if one related field is invalid,
        // the other is also considered invalid. Likewise, if one field is valid, the other should be valid too.
        // Important: If a field has both related errors and individual (non-related) errors, such as spelling
        // or formatting mistakes specific to that field, this logic should only apply to related errors.
        // Revalidation should happen only if the current error is related.
        // In this case, all date picker validations are related, so we can revalidate the related field if it's just invalid.
        revalidateFieldIfInvalid($relatedDatePicker);

        // Maybe also instantly error-highlight the related date picker (event start / end date field).
        // It currently highlights only after submission (when all fields are revalidated).
      }
    }
  }

  function validateDifferenceBetweenDates(firstDateStr, secondDateStr) {
    const DAY_IN_MILLISECONDS = 86_400_000; // 1000 ms * 60 sec * 60 min * 24 hr
    const MAX_EVENT_DURATION_DAYS = 3;
    const ERROR_MESSAGE = `The difference between the start and end dates must not exceed ${MAX_EVENT_DURATION_DAYS} days.`;

    const firstDate = new Date(firstDateStr);
    const secondDate = new Date(secondDateStr);
    const diffInTime = Math.abs(secondDate.getTime() - firstDate.getTime());
    const diffInDays = diffInTime / DAY_IN_MILLISECONDS;

    if (diffInDays > MAX_EVENT_DURATION_DAYS) {
      showErrorDialog('Invalid Date Range', ERROR_MESSAGE);
      return ERROR_MESSAGE;
    }
  }

  function revalidateFieldIfInvalid($field) {
    const fieldValidation = $field.adaptTo('foundation-validation');
    if (!fieldValidation.getValidity().isValid()) {
      fieldValidation.checkValidity();
      fieldValidation.updateUI();
    }
  }
})();
