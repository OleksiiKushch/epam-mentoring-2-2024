(function () {
  const FIRST_INDEX = 0;
  const EMPTY_STRING = '';

  const FOUNDATION_VALIDATION_VALIDATOR = 'foundation.validation.validator'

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

    const multifieldItemId = $element.closest('coral-multifield-item').get(FIRST_INDEX).id;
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

      // manualTriggerChanges($otherEventPathField);   // TODO: This creates performance issues. Try to fix it.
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

        // Manual trigger validation to remove the backlight error if it was present before.
        // TODO: Or somehow make it valid without triggering anything.
        manualTriggerChanges($relatedDatePicker);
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

  // TODO: Move to separate client lib.
  const dialogStack = [];

  function showErrorDialog(title, message) {
    const dialog = createErrorDialog(title, message);

    const MAX_VISIBLE_DIALOGS = 3;
    const visibleDialogCount = Math.min(dialogStack.length, MAX_VISIBLE_DIALOGS);
    adjustDialogOffsets(dialogStack, visibleDialogCount);

    document.body.appendChild(dialog);
    dialog.show();
  }

  function createErrorDialog(title, message) {
    const dialog = new Coral.Dialog().set({
      id: `validation-error-dialog-${dialogStack.length}`,
      variant: 'error',
      closable: 'on',
      header: {
        innerHTML: title,
      },
      content: {
        innerHTML: `<p>${message}</p>`,
      },
      footer: {
        innerHTML: '<button is="coral-button" variant="primary" coral-close>Close</button>',
      },
    });

    dialog.on('coral-overlay:close', () => {
      dialogStack.shift();
    });

    dialogStack.unshift(dialog);

    return dialog;
  }

  function adjustDialogOffsets(stack, count) {
    const TOP_OFFSET = 8;
    let topOffset = (count - 1) * TOP_OFFSET;
    let leftOffset = count - 1;

    for (let i = 0; i < count; i++) {
      stack[i].style.cssText = `top: ${topOffset}%; left: ${leftOffset}%;`;
      topOffset -= TOP_OFFSET;
      leftOffset--;
    }
  }
})();
