(function () {
  const constants = EPAM.mentoring.events.constants.general;
  const messages = EPAM.mentoring.events.constants.messages;

  const FIRST_INDEX = 0;

  const CHANGED_CUSTOM_CLASS = 'changed';
  const EVENTSELECTOR_MULTIFIELD_SELECTOR = '.eventselector-multifield';
  const CORAL3_MULTIFIELD_ITEM_SELECTOR = '.coral3-Multifield-item';
  const CORAL_FORM_FIELD_SELECTOR = '.coral-Form-field, .custom-coral-Form-field';
  const FOUNDATION_VALIDATION = 'foundation-validation';
  const FOUNDATION_FIELD = 'foundation-field';
  const INITIAL_VALUE = 'initial-value';

  const registry = $(window).adaptTo(constants.FOUNDATION_REGISTRY);

  $(document).on('click', 'button.cq-dialog-submit', function (event) {
    let isInvalid;
    $(document)
      .find('coral-dialog coral-tab')
      .get()
      .forEach((tab) => {
        isInvalid = tab.classList.contains('is-invalid');
      });
    if (isInvalid) {
      event.preventDefault();
      event.stopImmediatePropagation();
      return;
    }
    Array.from($.find('coral-calendar[name$="eventStartDate"]')).every((field) => {
      const $field = $(field);
      if ($field.val().trim() === constants.EMPTY_STRING) {
        const multifieldItemDiv = $field
          .closest('coral-multifield-item-content')
          [FIRST_INDEX].querySelector('div > div');
        errorHighlightMultifieldItem(
          multifieldItemDiv,
          'The start date is required. Please set up this field.'
        );
        errorHighlightDialogTab('General');
        event.preventDefault();
        event.stopImmediatePropagation();
        return;
      } else {
        const $container = $field.closest('.event-datetime-selection');
        const $relatedDateField = $container.find(`coral-calendar[name$="eventEndDate"]`);
        if ($relatedDateField.val().trim() === constants.EMPTY_STRING) {
          const multifieldItemDiv = $relatedDateField
            .closest('coral-multifield-item-content')
            [FIRST_INDEX].querySelector('div > div');
          errorHighlightMultifieldItem(
            multifieldItemDiv,
            'The end date is required. Please set up this field.'
          );
          errorHighlightDialogTab('General');
          event.preventDefault();
          event.stopImmediatePropagation();
          return;
        }
      }
    });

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
  });

  registry.register('foundation.form.submit', {
    selector: 'form.cq-dialog',
    handler: function (formElement) {
      const $formElement = $(formElement);
      const $multifieldChangedItems = $formElement
        .find(EVENTSELECTOR_MULTIFIELD_SELECTOR)
        .find(CORAL3_MULTIFIELD_ITEM_SELECTOR + constants.CLASS_SELECTOR + CHANGED_CUSTOM_CLASS);

      saveEventData($multifieldChangedItems);

      makeAllFieldsNonSavingExceptEventPath($formElement);

      return $.Deferred().resolve();

      // It may be better to forbid the creation of new events here and allow only the option to update existing nodes.
      // This can be achieved by replacing the resource type (`sling:resourceType`) of the `eventPath` field
      // from `granite/ui/components/coral/foundation/form/pathbrowser` to `granite/ui/components/coral/foundation/form/pathfield`
      // and using the `forceSelection` property (set to `true`). The `pathbrowser` widget does not have this property and
      // it's can prevent users from entering new paths, allowing them to select only existing ones
      // (which is exactly what's needed during updates and prevents the creation of new nodes by specifying a new path).
      // This approach would simplify the current logic, making it much clearer and easier to understand.
      async function saveEventData($multifieldChangedItems) {
        const CREATED_STATUS_CODE = 201;
        const CREATED_ACTION = 'created';
        const UPDATED_ACTION = 'updated';

        for (const multifieldChangedItem of $multifieldChangedItems) {
          const $multifieldItem = $(multifieldChangedItem);
          const path = getFieldValue(getEventPath($multifieldItem));

          // May be make an additional request to fetch the actual event data and compare it with the current values in the dialog fields.
          // This can help avoid unnecessary requests to update event data and prevent updating all existing responsive components associated with the same event,
          // if the data has not actually changed (e.g., when changes are reverted to their original state before submission).
          // TODO: Restrict path selection in some way (validate it or limit subsequent processing),
          //  because the current implementation can create a new node (event) anywhere along any path,
          //  or update any existing node (overwriting existing properties and adding new ones).
          try {
            const response = await $.ajax({
              url: path,
              type: 'POST',
              data: prepareRequestDataForSaveEvent($multifieldItem),
            });

            const action = response.status === CREATED_STATUS_CODE ? CREATED_ACTION : UPDATED_ACTION;
            console.log(`The event was successfully ${action} at the following path: '${path}'.`);
          } catch (error) {
            console.error(`Failed to save the event data at the following path: '${path}'.`);
            break;
          }
        }
      }

      function makeAllFieldsNonSavingExceptEventPath($formElement) {
        $formElement
          .find("input[name^='./events/item']")
          .filter((_, input) => !input.name.endsWith('/event'))     // exclude `eventPath` field
          .each((_, input) => (input.name = input.name.slice(2)));  // remove `./` from the beginning of the field name
                                                                    // to prevent saving it to the repository
      }
    },
  });

  $(document).on('foundation-contentloaded', (event) => {
    const $target = $(event.target);

    let $eventSelectorMultifields;
    if (isEventselectorMultifield($target)) {
      $eventSelectorMultifields = $target;
      const $newMultifieldItem = $eventSelectorMultifields.find(CORAL3_MULTIFIELD_ITEM_SELECTOR).last();
      registerRemoveMultifieldItemHandler($newMultifieldItem);
      registerUploadDataHandler($newMultifieldItem);
      registerChangeItemHandler($newMultifieldItem.find(CORAL_FORM_FIELD_SELECTOR));
    } else {
      $eventSelectorMultifields = $target.find(EVENTSELECTOR_MULTIFIELD_SELECTOR);
      const $multifieldItems = $eventSelectorMultifields.find(CORAL3_MULTIFIELD_ITEM_SELECTOR);
      fillMultifieldItemsData($multifieldItems);
      registerRemoveMultifieldItemHandler($multifieldItems);
      registerUploadDataHandler($multifieldItems);
      registerChangeItemHandler($eventSelectorMultifields.find(CORAL_FORM_FIELD_SELECTOR));
    }

    function registerChangeItemHandler($eventSelectorMultifieldFields) {
      $eventSelectorMultifieldFields.each(function () {
        const $multifieldItemField = $(this);
        $multifieldItemField.data(INITIAL_VALUE, $multifieldItemField.val());
        $multifieldItemField.on('change', function (e) {
          const $self = $(e.target);
          const initialValue = $self.data(INITIAL_VALUE);
          const currentValue = $self.val();
          if (initialValue !== currentValue) {
            const $multifieldItem = $(e.target.closest(CORAL3_MULTIFIELD_ITEM_SELECTOR));
            $multifieldItem.addClass(CHANGED_CUSTOM_CLASS);
          }
        });
      });
    }

    function registerRemoveMultifieldItemHandler($multifieldItems) {
      $multifieldItems.each(function () {
        $(this)
          .find('.coral3-Multifield-remove')
          .on('click', (e) => {
            const $targetMultifieldItem = $(e.target).closest(CORAL3_MULTIFIELD_ITEM_SELECTOR);
            const $targetEventPathField = getEventPath($targetMultifieldItem);
            const targetEventPathFieldId = $targetEventPathField.attr('id');
            setFieldValue($targetEventPathField, constants.EMPTY_STRING); // At this point the target item has not yet been deleted and
            // this will affect the corresponding item duplication validation (by the `eventPath`), so the value needs to be reset.
            $eventSelectorMultifields
              .find('input[name$="event"]')
              .not(`[id="${targetEventPathFieldId}"]`)
              .each(function () {
                validateField($(this));
              });
          });
      });
    }

    // TODO: May be making this handler based on the validation register and perform it immediately after the validation logic.
    //  This prevents additional validation checks that are present in the current implementation, which based on the "on change" listener.
    function registerUploadDataHandler($multifieldItems) {
      $multifieldItems.each(function () {
        const $multifieldItem = $(this);
        const $eventPath = getEventPath($multifieldItem);
        $eventPath.on('change', (e) => {
          const $pathField = $(e.target);

          const pathFieldValidation = $pathField.adaptTo(FOUNDATION_VALIDATION);
          if (!pathFieldValidation.checkValidity()) {
            if (pathFieldValidation.message !== messages.EVENT_ALREADY_SELECTED_ERROR_MESSAGE) {
              return;
            }
          }

          const path = $pathField.val();

          uploadAndFillEventData(path, $multifieldItem);
        });
      });
    }
  });

  function fillMultifieldItemsData($multifieldItems) {
    $multifieldItems.each(function () {
      const $multifieldItem = $(this);
      const $eventPath = getEventPath($multifieldItem);
      const path = $eventPath.val();

      uploadAndFillEventData(path, $multifieldItem);
    });
  }

  function uploadAndFillEventData(path, $multifieldItem) {
    $.ajax({
      url: `${path}.json`,
      type: 'GET',
      success: (response) => {
        fillEventSelectorFields($multifieldItem, response);
        $multifieldItem.removeClass(CHANGED_CUSTOM_CLASS);
      },
      error: (response, textStatus, jqXHR) => {
        if (jqXHR === 'Not Found') {
          console.warn(`The event was not found at the following path: '${path}'.`);
        } else {
          console.error(`Failed to fetch event data for the following path: '${path}'.`);
        }
      },
    });
  }

  function isEventselectorMultifield($target) {
    return $target.hasClass('eventselector-multifield');
  }

  function prepareRequestDataForSaveEvent($multifieldItem) {
    return {
      'jcr:primaryType': 'epm:event',
      name: getFieldValue(getEventName($multifieldItem)),
      startDate: formStartDate($multifieldItem),
      'startDate@TypeHint': 'Date',
      endDate: formEndDate($multifieldItem),
      'endDate@TypeHint': 'Date',
    };
  }

  function fillEventSelectorFields($multifieldItem, response) {
    const $eventNameField = getEventName($multifieldItem);
    const $eventStartDateField = getEventStartDate($multifieldItem);
    const $eventEndDateField = getEventEndDate($multifieldItem);
    const $eventStartTimeField = getEventStartTime($multifieldItem);
    const $eventEndTimeField = getEventEndTime($multifieldItem);

    setFieldValue($eventNameField, response.name ?? constants.EMPTY_STRING);
    setDateTimeFieldValue(response.startDate, $eventStartDateField, $eventStartTimeField);
    setDateTimeFieldValue(response.endDate, $eventEndDateField, $eventEndTimeField);

    validateField($eventNameField);
  }

  function getFieldValue($field) {
    const foundationField = $field.adaptTo(FOUNDATION_FIELD);
    return foundationField.getValue();
  }

  function setFieldValue($field, value) {
    const foundationField = $field.adaptTo(FOUNDATION_FIELD);
    foundationField.setValue(value);
  }

  function setDateTimeFieldValue(originalDateTime, $dateField, $timeField) {
    const datetime = new Date(originalDateTime);
    let date = constants.EMPTY_STRING;
    let time = constants.EMPTY_STRING;
    if (isValidDate(datetime)) {
      date = extractDateFromDatetime(datetime);
      time = extractTimeFromDatetime(datetime);
    }
    setFieldValue($dateField, date);
    $timeField.val(time);
  }

  function validateField($field) {
    const fieldFoundationValidation = $field.adaptTo(FOUNDATION_VALIDATION);
    fieldFoundationValidation.checkValidity();
    fieldFoundationValidation.updateUI();
  }

  function getEventPath($multifieldItem) {
    return $multifieldItem.find('input[name$="event"]');
  }

  function getEventName($multifieldItem) {
    return $multifieldItem.find('input[name$="eventName"]');
  }

  function getEventStartDate($multifieldItem) {
    return $multifieldItem.find('coral-calendar[name$="eventStartDate"]');
  }

  function getEventEndDate($multifieldItem) {
    return $multifieldItem.find('coral-calendar[name$="eventEndDate"]');
  }

  function getEventStartTime($multifieldItem) {
    return $multifieldItem.find('coral-clock[name$="eventStartTime"]');
  }

  function getEventEndTime($multifieldItem) {
    return $multifieldItem.find('coral-clock[name$="eventEndTime"]');
  }

  function extractDateFromDatetime(datetime) {
    return datetime.toISOString().split(constants.DATE_TIME_SEPARATOR)[constants.FIRST_INDEX];
  }

  function extractTimeFromDatetime(datetime) {
    return datetime.toISOString().slice(11, 16);
  }

  function formStartDate($multifieldItem) {
    return formDateTime($multifieldItem, getEventStartDate, getEventStartTime);
  }

  function formEndDate($multifieldItem) {
    return formDateTime($multifieldItem, getEventEndDate, getEventEndTime);
  }

  function formDateTime($multifieldItem, getDateField, getTimeField) {
    const datePart = getFieldValue(getDateField($multifieldItem));
    const timePart = getTimeField($multifieldItem).val();
    return `${datePart}${constants.DATE_TIME_SEPARATOR}${timePart}${constants.SECONDS_MILLISECONDS_ZERO_STUB}${constants.ZULU_TIME}`;
  }

  function isValidDate(datetime) {
    return datetime instanceof Date && !isNaN(datetime.getTime());
  }
})();
