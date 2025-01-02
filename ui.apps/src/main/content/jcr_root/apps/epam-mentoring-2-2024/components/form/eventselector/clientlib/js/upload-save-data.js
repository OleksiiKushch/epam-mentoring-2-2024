const EVENT_ALREADY_SELECTED_ERROR_MESSAGE = 'An event with this path is already selected.';

(function () {
  const FIRST_INDEX = 0;

  const registry = $(window).adaptTo('foundation-registry');

  registry.register('foundation.form.submit', {
    selector: 'form.cq-dialog',
    handler: function (formElement) {
      const $formElement = $(formElement);
      const $multifieldChangedItems = $formElement
        .find('.eventselector-multifield')
        .find('.coral3-Multifield-item.changed');

      saveEventData($multifieldChangedItems);

      return $.Deferred().resolve();

      async function saveEventData($multifieldChangedItems) {
        for (let i = 0; i < $multifieldChangedItems.length; i++) {
          const $multifieldItem = $($multifieldChangedItems.get(i));
          const path = getEventPath($multifieldItem).value;

          // Consider making an additional request to fetch the actual event data and compare it with the current values in the dialog fields.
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

            const action = response.status === 201 ? 'created' : 'updated';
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
      const $newMultifieldItem = $eventSelectorMultifields.find('.coral3-Multifield-item').last();
      registerChangeItemHandler($newMultifieldItem.find('.coral-Form-field'));
      registerRemoveMultifieldItemHandler($newMultifieldItem);
      registerUploadDataHandler($newMultifieldItem);
    } else {
      $eventSelectorMultifields = $target.find('.eventselector-multifield');
      registerChangeItemHandler($eventSelectorMultifields.find('.coral-Form-field'));
      const $multifieldItems = $eventSelectorMultifields.find('.coral3-Multifield-item');
      registerRemoveMultifieldItemHandler($multifieldItems);
      registerUploadDataHandler($multifieldItems);
    }

    function registerChangeItemHandler($eventSelectorMultifieldFields) {
      $eventSelectorMultifieldFields.each(function () {
        const $multifieldItemField = $(this);
        $multifieldItemField.data('initial-value', $multifieldItemField.val());
        $multifieldItemField.on('change', function (e) {
          const $self = $(e.target);
          const initialValue = $self.data('initial-value');
          const currentValue = $self.val();
          if (initialValue !== currentValue) {
            const $multifieldItem = $(e.target.closest('.coral3-Multifield-item'));
            $multifieldItem.addClass('changed');
          }
        });
      });
    }

    function registerRemoveMultifieldItemHandler($multifieldItems) {
      $multifieldItems.each(function () {
        // TODO: Improve the following code and trigger revalidation only if the target field was invalid (need to get the target field before it is removed).
        const $multifieldItem = $(this);
        const removeMultifieldItem = $multifieldItem
          .find('.coral3-Multifield-remove')
          .get(FIRST_INDEX);
        // TODO: Check if it is possible to create an on-click handler on this element right away without calling the `get` method.
        $(removeMultifieldItem).on('click', (e) => {
          const target = $(e.target)
            .closest('coral-multifield-item')
            .find('input[name$="eventPath"]')
            .get(FIRST_INDEX);
          target.value = '';
          const targetId = target.id;
          $eventSelectorMultifields
            .find('input[name$="eventPath"]')
            .not(`[id="${targetId}"]`)
            .each(function () {
              manualTriggerChanges($(this));
            });
        });
      });
    }

    // TODO: May be making this handler based on the validation register and perform it immediately after the validation logic.
    //  This prevents additional validation checks that are present in the current implementation, which based on the "on change" listener.
    //  The problem is that the validation register calls for all fields (for each item in the multifield) instead of only the field that was changed.
    //  This happens because all of them share the same validation class, which the selector uses in validation register.
    function registerUploadDataHandler($multifieldItems) {
      $multifieldItems.each(function () {
        const $multifieldItem = $(this);
        const eventPath = getEventPath($multifieldItem);
        $(eventPath).on('change', (e) => {
          const $pathField = $(e.target);

          const pathFieldValidation = $pathField.adaptTo('foundation-validation');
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
              $multifieldItem.removeClass('changed');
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
    return $target.get(FIRST_INDEX).classList.contains('eventselector-multifield');
  }

  function prepareRequestDataForSaveEvent($multifieldItem) {
    return {
      'jcr:primaryType': 'epm:event',
      name: getEventName($multifieldItem).value,
      startDate: getEventStartDate($multifieldItem).value,
      'startDate@TypeHint': 'Date',
      endDate: getEventEndDate($multifieldItem).value,
      'endDate@TypeHint': 'Date',
    };
  }

  function fillEventSelectorFields($multifieldItem, response) {
    const eventNameField = getEventName($multifieldItem);
    eventNameField.value = response.name ?? '';

    const eventStartDateField = getEventStartDate($multifieldItem);
    eventStartDateField.value = response.startDate;

    const eventEndDateField = getEventEndDate($multifieldItem);
    eventEndDateField.value = response.endDate;

    manualTriggerChanges($(eventNameField));
    manualTriggerChanges($(eventStartDateField));
    manualTriggerChanges($(eventEndDateField));
  }

  function getEventPath($multifieldItem) {
    return $multifieldItem.find('input[name$="eventPath"]').get(FIRST_INDEX);
  }

  function getEventName($multifieldItem) {
    return $multifieldItem.find('input[name$="eventName"]').get(FIRST_INDEX);
  }

  function getEventStartDate($multifieldItem) {
    return $multifieldItem.find('coral-datepicker[name$="eventStartDate"]').get(FIRST_INDEX);
  }

  function getEventEndDate($multifieldItem) {
    return $multifieldItem.find('coral-datepicker[name$="eventEndDate"]').get(FIRST_INDEX);
  }
})();

// TODO: Move to separate client lib (like dialog utilities).
function manualTriggerChanges($field) {
  if (!$field.data('manual-trigger')) {
    $field.data('manual-trigger', true);
    $field.trigger('change');
    $field.data('manual-trigger', false);
  }
}
