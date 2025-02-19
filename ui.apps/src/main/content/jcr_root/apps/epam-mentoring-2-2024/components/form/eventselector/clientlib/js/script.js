(function () {
  const constants = EPAM.mentoring.events.constants.general;
  const messages = EPAM.mentoring.events.constants.messages;

  const dateTimeUtils = EPAM.mentoring.events.utils.dateTimeManager;
  const coralFieldsManager = EPAM.mentoring.events.dialog.coralFieldsManager;
  const dialogStackManager = EPAM.mentoring.events.dialog.error.dialogStackManager;
  const errorHighlightManager = EPAM.mentoring.events.dialog.error.highlightManager;

  const INITIAL_VALUE = 'initial-value';
  const EVENTSELECTOR_MULTIFIELD_CUSTOM_CLASS = 'eventselector-multifield';
  const EVENTSELECTOR_MULTIFIELD_SELECTOR = constants.CLASS_SELECTOR + EVENTSELECTOR_MULTIFIELD_CUSTOM_CLASS;
  const CORAL3_MULTIFIELD_ITEM_SELECTOR = '.coral3-Multifield-item';

  const registry = $(window).adaptTo(constants.FOUNDATION_REGISTRY);

  $(document).on(constants.CLICK_EVENT, 'button.cq-dialog-submit', function (event) {
    if (isAnyTabInvalid()) {
      preventAndStop(event);
      return;
    }

    let shouldReturn = false;
    $(document)
      .find('coral-calendar[name$="eventStartDate"]')
      .each(function () {
        const $startDateField = $(this);
        if (isFieldEmpty($startDateField)) {
          handleEmptyDateField($startDateField, true);
          preventAndStop(event);
          shouldReturn = true;
          return false;
        } else {
          const $endDateField = $startDateField
            .closest('.event-datetime-selection')
            .find('coral-calendar[name$="eventEndDate"]');
          if (isFieldEmpty($endDateField)) {
            handleEmptyDateField($endDateField, false);
            preventAndStop(event);
            shouldReturn = true;
            return false;
          }
        }
      });
    if (shouldReturn) {
      return;
    }

    trigerEventDateValidation();
  });

  function isAnyTabInvalid() {
    return $(document).find('coral-dialog coral-tab.is-invalid').length > 0;
  }

  function preventAndStop(event) {
    event.preventDefault();
    event.stopImmediatePropagation();
  }

  function isFieldEmpty($field) {
    return $field.val().trim() === constants.EMPTY_STRING;
  }

  function handleEmptyDateField($field, isStartDate) {
    const multifieldItemDiv = $field
      .closest('coral-multifield-item-content')
      .find('div > div')
      .get(constants.FIRST_INDEX);
    const errorMessage = formEmptyEventDateErrorMessage(isStartDate ? 'start' : 'end');
    dialogStackManager.showErrorDialog(`Empty Date (${isStartDate ? 'Start' : 'End'})`, errorMessage);
    errorHighlightManager.errorHighlightMultifieldItem(multifieldItemDiv, errorMessage);
    errorHighlightManager.errorHighlightDialogTab(constants.GENERAL_DIALOG_TAB);
  }

  function formEmptyEventDateErrorMessage(eventDateType) {
    return `The ${eventDateType} date is required. Please set up this field.`;
  }

  function trigerEventDateValidation() {
    // It triggers validation for the event date field, then the listener performs validation.
    // During this process, the code waits for a response from the listener using a Promise.
    // The response contains information about whether the validated field is valid or not.
    const promises = [];
    $(document)
      .find('coral-calendar[name="eventStartDate"]') // Maybe also processing the `eventEndDate` field.
      .each(function () {
        const element = $(this);
        const changePromise = new Promise((resolve) => {
          element.one(constants.VALIDATION_COMPLETE_PROMISE_PROPERTY, function (event, isValid) {
            resolve(isValid);
          });
          element.trigger(constants.CHANGE_EVENT);
        });
        promises.push(changePromise);
      });
    Promise.all(promises).then((results) => {
      const anyErrors = results.some((result) => !result);
      if (anyErrors) {
        preventAndStop(event);
      }
    });
  }

  registry.register(constants.FOUNDATION_FORM_SUBMIT, {
    selector: 'form.cq-dialog',
    handler: function (formElement) {
      const $formElement = $(formElement);

      saveEventData(findModifiedItems($formElement));

      makeAllFieldsNonSavingExceptEventPath($formElement);

      return $.Deferred().resolve();

      function findModifiedItems($formElement) {
        let result = [];

        $formElement.find(CORAL3_MULTIFIELD_ITEM_SELECTOR).each(function () {
          const $item = $(this);

          for (const $field of getAllFields($item)) {
            const initialValue = $field.data(INITIAL_VALUE);
            const currentValue = $field.val();

            if (initialValue !== currentValue) {
              result.push($item);
              break;
            }
          }
        });

        return result;
      }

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
          const path = coralFieldsManager.getFieldValue(getEventPath($multifieldItem));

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
          .each((_, input) => (input.name = input.name.slice(2)));  // remove `./` (first two characters) from the beginning of the field name
                                                                    // to prevent saving it to the repository
      }
    },
  });

  $(document).on(constants.FOUNDATION_CONTENTLOADED_EVENT, (event) => {
    const $target = $(event.target);

    let $eventSelectorMultifields;
    if (isEventselectorMultifield($target)) {
      $eventSelectorMultifields = $target;
      const $newMultifieldItem = $eventSelectorMultifields.find(CORAL3_MULTIFIELD_ITEM_SELECTOR).last();
      registerRemoveMultifieldItemHandler($newMultifieldItem);
      registerUploadDataHandler($newMultifieldItem);
    } else {
      $eventSelectorMultifields = $target.find(EVENTSELECTOR_MULTIFIELD_SELECTOR);
      const $multifieldItems = $eventSelectorMultifields.find(CORAL3_MULTIFIELD_ITEM_SELECTOR);
      fillMultifieldItemsData($multifieldItems);
      registerRemoveMultifieldItemHandler($multifieldItems);
      registerUploadDataHandler($multifieldItems);
    }

    function registerRemoveMultifieldItemHandler($multifieldItems) {
      $multifieldItems.each(function () {
        $(this)
          .find('.coral3-Multifield-remove')
          .on(constants.CLICK_EVENT, (e) => {
            const $targetMultifieldItem = $(e.target).closest(CORAL3_MULTIFIELD_ITEM_SELECTOR);
            const $targetEventPathField = getEventPath($targetMultifieldItem);
            const targetEventPathFieldId = $targetEventPathField.attr(constants.ID_ATTRIBUTE);
            coralFieldsManager.setFieldValue($targetEventPathField, constants.EMPTY_STRING); // At this point the target item has not yet been deleted and
            // this will affect the corresponding item duplication validation (by the `eventPath`), so the value needs to be reset.
            $eventSelectorMultifields
              .find('input[name$="event"]')
              .not(`[id="${targetEventPathFieldId}"]`)
              .each(function () {
                coralFieldsManager.validateField($(this));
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
        $eventPath.on(constants.CHANGE_EVENT, (e) => {
          const $pathField = $(e.target);

          const pathFieldValidation = $pathField.adaptTo(constants.FOUNDATION_VALIDATION);
          if (!pathFieldValidation.checkValidity()) {
            if (pathFieldValidation.message !== messages.EVENT_ALREADY_SELECTED_ERROR_MESSAGE) {
              return;
            }
          }

          uploadAndFillEventData($pathField, $multifieldItem);
        });
      });
    }

    function fillMultifieldItemsData($multifieldItems) {
      $multifieldItems.each(function () {
        const $multifieldItem = $(this);
        const $eventPath = getEventPath($multifieldItem);

        uploadAndFillEventData($eventPath, $multifieldItem);
      });
    }

    function uploadAndFillEventData($pathField, $multifieldItem) {
      const path = $pathField.val();

      $.ajax({
        url: `${path}.json`,
        type: 'GET',
        success: (response) => {
          fillEventSelectorFields($multifieldItem, response);

          setInitialValueForFields([$pathField]);
        },
        error: (response, textStatus, jqXHR) => {
          if (jqXHR === constants.JQ_XHR_RESPONSE_NOT_FOUND) {
            console.warn(`The event was not found at the following path: '${path}'.`);
          } else {
            console.error(`Failed to fetch event data for the following path: '${path}'.`);
          }
        },
      });
    }
  });

  function isEventselectorMultifield($target) {
    return $target.hasClass(EVENTSELECTOR_MULTIFIELD_CUSTOM_CLASS);
  }

  function prepareRequestDataForSaveEvent($multifieldItem) {
    return {
      [constants.JCR_PRIMARY_TYPE]: constants.EPM_EVENT,
      name: coralFieldsManager.getFieldValue(getEventName($multifieldItem)),
      startDate: formStartDate($multifieldItem),
      ['startDate' + constants.SLING_TYPE_HINT]: constants.DATE_TYPE,
      endDate: formEndDate($multifieldItem),
      ['endDate' + constants.SLING_TYPE_HINT]: constants.DATE_TYPE,
    };
  }

  function formStartDate($multifieldItem) {
    return dateTimeUtils.formDateTime(
      coralFieldsManager.getFieldValue(getEventStartDate($multifieldItem)),
      getEventStartTime($multifieldItem).val()
    );
  }

  function formEndDate($multifieldItem) {
    return dateTimeUtils.formDateTime(
      coralFieldsManager.getFieldValue(getEventEndDate($multifieldItem)),
      getEventEndTime($multifieldItem).val()
    );
  }

  function fillEventSelectorFields($multifieldItem, response) {
    const $eventNameField = getEventName($multifieldItem);
    const $eventStartDateField = getEventStartDate($multifieldItem);
    const $eventEndDateField = getEventEndDate($multifieldItem);
    const $eventStartTimeField = getEventStartTime($multifieldItem);
    const $eventEndTimeField = getEventEndTime($multifieldItem);

    coralFieldsManager.setFieldValue($eventNameField, response.name ?? constants.EMPTY_STRING);
    setDateTimeFieldValue(response.startDate, $eventStartDateField, $eventStartTimeField);
    setDateTimeFieldValue(response.endDate, $eventEndDateField, $eventEndTimeField);

    setInitialValueForFields([
      $eventNameField,
      $eventStartDateField,
      $eventEndDateField,
      $eventStartTimeField,
      $eventEndTimeField,
    ]);

    coralFieldsManager.validateField($eventNameField);

    validateEventDateFields($multifieldItem); // After validation, the component edit dialog tab is not highlighted because
    // the dialog is actually valid, as event date fields are not handled by Coral UI. Initially, our implementation
    // highlights the tab, but then it is overridden by Coral UI (because it processes after our implementation),
    // which removes the highlight because Coral UI considers the dialog valid.

    // Maybe an additional check if an event date field is empty (as during the submission of the component edit dialog).
    // But since this data is mandatory in the repository, it is very unlikely to return something empty.
  }

  function setDateTimeFieldValue(originalDateTime, $dateField, $timeField) {
    const datetime = new Date(originalDateTime);
    let date = constants.EMPTY_STRING;
    let time = constants.EMPTY_STRING;
    if (dateTimeUtils.isValidDate(datetime)) {
      date = dateTimeUtils.extractDateFromDatetime(datetime);
      time = dateTimeUtils.extractTimeFromDatetime(datetime);
    }
    coralFieldsManager.setFieldValue($dateField, date);
    $timeField.val(time);
  }

  function setInitialValueForFields(fields) {
    fields.forEach(($field) => {
      $field.data(INITIAL_VALUE, $field.val());
    });
  }

  function validateEventDateFields($multifieldItem) {
    getEventStartDate($multifieldItem).trigger(constants.CHANGE_EVENT);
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

  function getAllFields($multifieldItem) {
    let result = [];

    result.push(getEventPath($multifieldItem));
    result.push(getEventName($multifieldItem));
    result.push(getEventStartDate($multifieldItem));
    result.push(getEventEndDate($multifieldItem));
    result.push(getEventStartTime($multifieldItem));
    result.push(getEventEndTime($multifieldItem));

    return result;
  }
})();
