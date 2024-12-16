(function () {
  const registry = $(window).adaptTo('foundation-registry');

  registry.register('foundation.validation.validator', {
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

  registry.register('foundation.validation.validator', {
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

        if (!$relatedDatePicker.data('manual-trigger') && relatedDateValue !== value) {
          $relatedDatePicker.data('manual-trigger', true);
          $relatedDatePicker.trigger('change');
          $relatedDatePicker.data('manual-trigger', false);
        }
      }
    }
  }

  function validateDifferenceBetweenDates(firstDateStr, secondDateStr) {
    const DAY_IN_MILLISECONDS = 1000 * 3600 * 24;
    const ERROR_MESSAGE = 'The difference between the start and end dates must not exceed 3 days.';

    const firstDate = new Date(firstDateStr);
    const secondDate = new Date(secondDateStr);
    const diffInTime = Math.abs(secondDate.getTime() - firstDate.getTime());
    const diffInDays = diffInTime / DAY_IN_MILLISECONDS;

    if (diffInDays > 3) {
      showErrorDialog('Invalid Date Range', ERROR_MESSAGE);
      return ERROR_MESSAGE;
    }
  }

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
