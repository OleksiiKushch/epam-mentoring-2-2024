// TODO: Remove or somehow hide the following constant from the global scope.
//  Maybe create a separate client library for this and other constants (for sharing them between client libraries that need them).
const EVENT_ALREADY_SELECTED_ERROR_MESSAGE = 'An event with this path is already selected.';

(function () {
  const EMPTY_STRING = '';
  const CLASS_SELECTOR = '.';
  const CHANGED_CUSTOM_CLASS = 'changed';
  const EVENTSELECTOR_MULTIFIELD_SELECTOR = '.eventselector-multifield';
  const CORAL3_MULTIFIELD_ITEM_SELECTOR = '.coral3-Multifield-item';
  const CORAL_FORM_FIELD_SELECTOR = '.coral-Form-field';
  const FOUNDATION_VALIDATION = 'foundation-validation';
  const FOUNDATION_FIELD = 'foundation-field';
  const INITIAL_VALUE = 'initial-value';

  const registry = $(window).adaptTo('foundation-registry');

  registry.register('foundation.form.submit', {
    selector: 'form.cq-dialog',
    handler: function (formElement) {
      const $formElement = $(formElement);
      const $multifieldChangedItems = $formElement
        .find(EVENTSELECTOR_MULTIFIELD_SELECTOR)
        .find(CORAL3_MULTIFIELD_ITEM_SELECTOR + CLASS_SELECTOR + CHANGED_CUSTOM_CLASS);

      saveEventData($multifieldChangedItems);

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

        for (let i = 0; i < $multifieldChangedItems.length; i++) {
          const $multifieldItem = $($multifieldChangedItems.get(i));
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
    },
  });

  $(document).on('foundation-contentloaded', (event) => {
    const $target = $(event.target);

    let $eventSelectorMultifields;
    if (isEventselectorMultifield($target)) {
      $eventSelectorMultifields = $target;
      const $newMultifieldItem = $eventSelectorMultifields.find(CORAL3_MULTIFIELD_ITEM_SELECTOR).last();
      registerChangeItemHandler($newMultifieldItem.find(CORAL_FORM_FIELD_SELECTOR));
      registerRemoveMultifieldItemHandler($newMultifieldItem);
      registerUploadDataHandler($newMultifieldItem);
    } else {
      $eventSelectorMultifields = $target.find(EVENTSELECTOR_MULTIFIELD_SELECTOR);
      registerChangeItemHandler($eventSelectorMultifields.find(CORAL_FORM_FIELD_SELECTOR));
      const $multifieldItems = $eventSelectorMultifields.find(CORAL3_MULTIFIELD_ITEM_SELECTOR);
      registerRemoveMultifieldItemHandler($multifieldItems);
      registerUploadDataHandler($multifieldItems);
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
            setFieldValue($targetEventPathField, EMPTY_STRING); // At this point the target item has not yet been deleted and
            // this will affect the corresponding item duplication validation (by the `eventPath`), so the value needs to be reset.
            $eventSelectorMultifields
              .find('input[name$="eventPath"]')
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
            if (pathFieldValidation.message !== EVENT_ALREADY_SELECTED_ERROR_MESSAGE) {
              return;
            }
          }

          const path = $pathField.val();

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
        });
      });
    }
  });

  function isEventselectorMultifield($target) {
    return $target.hasClass('eventselector-multifield');
  }

  function prepareRequestDataForSaveEvent($multifieldItem) {
    return {
      'jcr:primaryType': 'epm:event',
      name: getFieldValue(getEventName($multifieldItem)),
      startDate: getFieldValue(getEventStartDate($multifieldItem)),
      'startDate@TypeHint': 'Date',
      endDate: getFieldValue(getEventEndDate($multifieldItem)),
      'endDate@TypeHint': 'Date',
    };
  }

  function fillEventSelectorFields($multifieldItem, response) {
    const $eventNameField = getEventName($multifieldItem);
    const $eventStartDateField = getEventStartDate($multifieldItem);
    const $eventEndDateField = getEventEndDate($multifieldItem);

    setFieldValue($eventNameField, response.name ?? EMPTY_STRING);
    setFieldValue($eventStartDateField, response.startDate);
    setFieldValue($eventEndDateField, response.endDate);

    validateField($eventNameField);
    validateField($eventStartDateField);
    validateField($eventEndDateField);
  }

  function getFieldValue($field) {
    const foundationField = $field.adaptTo(FOUNDATION_FIELD);
    return foundationField.getValue();
  }

  function setFieldValue($field, value) {
    const foundationField = $field.adaptTo(FOUNDATION_FIELD);
    foundationField.setValue(value);
  }

  function validateField($field) {
    const fieldFoundationValidation = $field.adaptTo(FOUNDATION_VALIDATION);
    fieldFoundationValidation.checkValidity();
    fieldFoundationValidation.updateUI();
  }

  function getEventPath($multifieldItem) {
    return $multifieldItem.find('input[name$="eventPath"]');
  }

  function getEventName($multifieldItem) {
    return $multifieldItem.find('input[name$="eventName"]');
  }

  function getEventStartDate($multifieldItem) {
    return $multifieldItem.find('coral-datepicker[name$="eventStartDate"]');
  }

  function getEventEndDate($multifieldItem) {
    return $multifieldItem.find('coral-datepicker[name$="eventEndDate"]');
  }
})();
